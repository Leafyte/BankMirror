package com.bankmirror.app.core

import com.bankmirror.app.data.BankCodeCatalog
import com.bankmirror.app.data.BankCodeEntry
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Pure on-device Indian bank SMS decoder, PII scrubber, and Silent Fee Radar scanner.
 */
object SmsParser {

    data class SmsDecodeResult(
        val rawInput: String,
        val scrubbedText: String,
        val primaryMatch: BankCodeEntry?,
        val additionalMatches: List<BankCodeEntry>,
        val detectedAmounts: List<BigDecimal>,
        val primaryAmount: BigDecimal?
    )

    data class SilentFeeFinding(
        val lineNumber: Int,
        val scrubbedLine: String,
        val matchedCode: BankCodeEntry?,
        val categoryLabel: String,
        val amount: BigDecimal
    )

    data class FeeRadarReport(
        val scannedLines: Int,
        val findings: List<SilentFeeFinding>,
        val totalDetectedFees: BigDecimal,
        val categoryTotals: Map<String, BigDecimal>
    )

    private data class CompiledEntry(
        val entry: BankCodeEntry,
        val regexes: List<Regex>
    )

    private val compiledCatalog: List<CompiledEntry> by lazy {
        BankCodeCatalog.entries
            .sortedBy { it.priority }
            .map { entry ->
                CompiledEntry(
                    entry = entry,
                    regexes = entry.patterns.map { Regex(it, RegexOption.IGNORE_CASE) }
                )
            }
    }

    // PII Scrubber patterns
    private val labeledAccountRegex = Regex(
        """(?i)\b(A/?c|Acct|Account|Card)\s*(?:no\.?|number|ending|#|:)?\s*([xX*]*\d{3,18})\b"""
    )
    private val maskedSuffixRegex = Regex("""(?i)\b[xX*]{2,6}\d{3,6}\b""")
    private val upiOrEmailRegex = Regex("""\b[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\b""")
    private val indianPhoneRegex = Regex("""(?<!\d)(?:\+91[\s-]?|91[\s-])?[6-9]\d{9}(?!\d)""")
    private val longNumberRegex = Regex("""(?<!\d)\d{9,18}(?!\d)""")

    // Currency extraction patterns (Indian & standard comma formats)
    private val balancePrefixRegex = Regex("""(?i)\b(?:avl\.?\s*bal|avbl\.?\s*bal|bal|balance|clg\.?\s*bal)\s*[:=-]?\s*(?:rs\.?|inr|₹)?\s*([\d,]+(?:\.\d{1,2})?)""")
    private val rupeeAmountRegex = Regex("""(?i)(?:₹|rs\.?|inr)\s*([\d,]+(?:\.\d{1,2})?)(?:/-)?""")
    private val debitAmountFallbackRegex = Regex("""(?i)\b([\d,]+(?:\.\d{1,2})?)\s*(?:dr|debited)\b""")

    // Extra silent fee keyword rules when a bank uses prose instead of shorthand code
    private val silentFeeFallbackRules: List<Pair<String, Regex>> = listOf(
        "Minimum Balance Penalty" to Regex("""(?i)\b(min(?:imum)?\s+bal(?:ance)?|non[\s-]*maint|shortfall\s+ch(?:g|arge)|mab\s+fee|amb\s+fee)\b"""),
        "SMS Alert Fee" to Regex("""(?i)\b(sms\s+alert|insta\s+alert|sms\s+charge|alert\s+fee)\b"""),
        "Dormant Account Fee" to Regex("""(?i)\b(dormant|inoperative)\s+(?:a/?c|acct|account)?\s*(?:chg|charge|fee|pen)\b"""),
        "Bounce / Return Fee" to Regex("""(?i)\b(bounce\s+(?:chg|charge|fee)|ecs\s+return|nach\s+return|chq\s+return|cheque\s+return|insufficient\s+fund.*(?:chg|fee))\b"""),
        "ATM Excess Fee" to Regex("""(?i)\b(atm\s+(?:excess|extra|usage|chg|charge|fee)|other\s+bank\s+atm\s+fee)\b"""),
        "Debit Card AMC" to Regex("""(?i)\b(debit\s+card\s+(?:amc|annual|maint)|card\s+annual\s+fee)\b"""),
        "GST on Bank Fees" to Regex("""(?i)\b(gst\s+on\s+(?:chg|charge|fee|mab)|18%\s+gst)\b""")
    )

    /**
     * Masks account numbers, masked suffixes (XX1234), phone numbers, UPI/emails, and long IDs
     * locally before rendering on screen.
     */
    fun scrubPii(rawText: String): String {
        if (rawText.isBlank()) return ""
        var cleaned = rawText
        cleaned = labeledAccountRegex.replace(cleaned) { match ->
            "${match.groupValues[1]} [MASKED-ACCT]"
        }
        cleaned = maskedSuffixRegex.replace(cleaned, "[MASKED-ACCT]")
        cleaned = upiOrEmailRegex.replace(cleaned, "[MASKED-ID]")
        cleaned = indianPhoneRegex.replace(cleaned, "[MASKED-PHONE]")
        cleaned = longNumberRegex.replace(cleaned, "[MASKED-NUM]")
        return cleaned
    }

    /**
     * Extracts rupee amounts from SMS/statement text while filtering out closing/available balances
     * when a transaction amount is also present.
     */
    fun extractTransactionAmounts(text: String): List<BigDecimal> {
        if (text.isBlank()) return emptyList()

        // Strip "Bal Rs. X,XXX" snippets so closing balance isn't mistaken for a fee/debit amount
        val withoutBalance = balancePrefixRegex.replace(text, " ")

        val matches = rupeeAmountRegex.findAll(withoutBalance)
            .mapNotNull { parseAmountOrNull(it.groupValues[1]) }
            .toList()

        if (matches.isNotEmpty()) return matches

        val debitFallback = debitAmountFallbackRegex.findAll(withoutBalance)
            .mapNotNull { parseAmountOrNull(it.groupValues[1]) }
            .toList()
        if (debitFallback.isNotEmpty()) return debitFallback

        // Final fallback if text only contains a balance amount
        return rupeeAmountRegex.findAll(text)
            .mapNotNull { parseAmountOrNull(it.groupValues[1]) }
            .toList()
    }

    private fun parseAmountOrNull(rawNumber: String): BigDecimal? {
        val normalized = rawNumber.replace(",", "").trim()
        return normalized.toBigDecimalOrNull()?.setScale(2, RoundingMode.HALF_UP)
    }

    /**
     * Decodes a single bank SMS or passbook entry against BankCodeCatalog.
     */
    fun decodeSms(rawText: String): SmsDecodeResult {
        val trimmed = rawText.trim()
        val scrubbed = scrubPii(trimmed)
        if (trimmed.isEmpty()) {
            return SmsDecodeResult(
                rawInput = rawText,
                scrubbedText = "",
                primaryMatch = null,
                additionalMatches = emptyList(),
                detectedAmounts = emptyList(),
                primaryAmount = null
            )
        }

        val matchedEntries = mutableListOf<BankCodeEntry>()
        for (item in compiledCatalog) {
            if (item.regexes.any { it.containsMatchIn(trimmed) }) {
                // Avoid duplicate generic NACH when ECS-RTN or ACH-DR already explains the exact event
                if (item.entry.code == "NACH" && matchedEntries.any { it.code == "ECS-RTN" || it.code == "ACH-DR" }) {
                    continue
                }
                // Avoid duplicate IMPS/P2P when IMPS/P2A matched specifically
                if (item.entry.code == "IMPS/P2P" && matchedEntries.any { it.code == "IMPS/P2A" }) {
                    continue
                }
                matchedEntries.add(item.entry)
            }
        }

        val amounts = extractTransactionAmounts(trimmed)
        return SmsDecodeResult(
            rawInput = trimmed,
            scrubbedText = scrubbed,
            primaryMatch = matchedEntries.firstOrNull(),
            additionalMatches = matchedEntries.drop(1),
            detectedAmounts = amounts,
            primaryAmount = amounts.firstOrNull()
        )
    }

    /**
     * Scans multi-line bank statement or SMS paste for hidden / penalty charges and totals ₹ leaks.
     */
    fun scanStatementForSilentFees(multilineStatement: String): FeeRadarReport {
        val lines = multilineStatement
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val findings = mutableListOf<SilentFeeFinding>()
        val categoryTotals = linkedMapOf<String, BigDecimal>()
        var grandTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)

        lines.forEachIndexed { idx, line ->
            val decoded = decodeSms(line)
            val silentMatch = buildList {
                decoded.primaryMatch?.let { add(it) }
                addAll(decoded.additionalMatches)
            }.firstOrNull { it.isSilentFee }

            val fallbackCategory = if (silentMatch == null) {
                silentFeeFallbackRules.firstOrNull { (_, regex) -> regex.containsMatchIn(line) }?.first
            } else {
                null
            }

            if (silentMatch != null || fallbackCategory != null) {
                val category = silentMatch?.feeCategory ?: fallbackCategory ?: "Bank Charge"
                val lineAmount = when {
                    line.contains("+") && decoded.detectedAmounts.size > 1 ->
                        decoded.detectedAmounts.fold(BigDecimal.ZERO, BigDecimal::add)
                            .setScale(2, RoundingMode.HALF_UP)
                    else -> decoded.primaryAmount ?: BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                }

                findings.add(
                    SilentFeeFinding(
                        lineNumber = idx + 1,
                        scrubbedLine = decoded.scrubbedText,
                        matchedCode = silentMatch,
                        categoryLabel = category,
                        amount = lineAmount
                    )
                )

                grandTotal = grandTotal.add(lineAmount).setScale(2, RoundingMode.HALF_UP)
                val existing = categoryTotals[category] ?: BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                categoryTotals[category] = existing.add(lineAmount).setScale(2, RoundingMode.HALF_UP)
            }
        }

        return FeeRadarReport(
            scannedLines = lines.size,
            findings = findings,
            totalDetectedFees = grandTotal,
            categoryTotals = categoryTotals
        )
    }
}
