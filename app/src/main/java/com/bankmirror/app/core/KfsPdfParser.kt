package com.bankmirror.app.core

import android.content.Context
import android.net.Uri
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper

/**
 * On-device KFS (Key Fact Statement) PDF text extractor & regex field parser.
 * Never uploads PDFs or text off the device.
 */
object KfsPdfParser {

    data class ParsedKfsFields(
        val principal: String? = null,
        val tenureMonths: String? = null,
        val claimedRatePercent: String? = null,
        val processingFee: String? = null,
        val insuranceAddOn: String? = null,
        val prepaymentPenaltyPercent: String? = null,
        val coolingOffDays: String? = null,
        val lenderName: String? = null,
        val hasRegulatedEntityMention: Boolean = false,
        val hasCoolingOffMention: Boolean = false,
        val hasGrievanceOfficerMention: Boolean = false,
        val hasItemizedFeesMention: Boolean = false,
        val matchedFieldCount: Int = 0
    )

    private val principalRegex = Regex(
        """(?i)(?:loan\s+amount|sanctioned\s+amount|principal(?:\s+amount)?)\s*[:=-]?\s*(?:rs\.?|inr|₹)?\s*([\d,]+(?:\.\d{1,2})?)"""
    )
    private val tenureMonthsRegex = Regex(
        """(?i)(?:tenure|repayment\s+period|loan\s+term)\s*[:=-]?\s*(\d{1,3})\s*(?:months?|mos?|emis?)\b"""
    )
    private val tenureYearsRegex = Regex(
        """(?i)(?:tenure|repayment\s+period|loan\s+term)\s*[:=-]?\s*(\d{1,2})\s*(?:years?|yrs?)\b"""
    )
    private val rateRegex = Regex(
        """(?i)(?:interest\s+rate|rate\s+of\s+interest|roi|claimed\s+rate)\s*[:=-]?\s*(\d{1,2}(?:\.\d{1,2})?)\s*%"""
    )
    private val processingFeeRegex = Regex(
        """(?i)(?:processing\s+fee|origination\s+fee|upfront\s+fee)\s*[:=-]?\s*(?:rs\.?|inr|₹)?\s*([\d,]+(?:\.\d{1,2})?)"""
    )
    private val insuranceRegex = Regex(
        """(?i)(?:credit\s+shield(?:\s+(?:insurance|plan|cover))?|insurance(?:\s+charges?|\s+premium)?|add[\s-]*on\s+charges?|protection\s+plan)\s*[:=-]?\s*(?:rs\.?|inr|₹)?\s*([\d,]+(?:\.\d{1,2})?)"""
    )
    private val prepaymentRegex = Regex(
        """(?i)(?:prepayment|foreclosure)(?:\s+penalty|\s+charges?)?\s*[:=-]?\s*(\d{1,2}(?:\.\d{1,2})?)\s*%"""
    )
    private val coolingOffRegex = Regex(
        """(?i)(?:cooling[\s-]*off|look[\s-]*up)(?:\s+period)?\s*[:=-]?\s*(\d{1,2})\s*days?"""
    )
    private val lenderRegex = Regex(
        """(?i)(?:regulated\s+entity|lender\s+name|name\s+of\s+(?:re|lender|bank|nbfc))\s*[:=-]\s*([^\n\r]{3,70})"""
    )

    private val grievanceCheckRegex = Regex(
        """(?i)\b(grievance\s+(?:redressal\s+)?officer|nodal\s+officer|ombudsman|gro@|grievance)\b"""
    )
    private val regulatedEntityCheckRegex = Regex(
        """(?i)\b(regulated\s+entity|rbi\s+registered|nbfc|bank\s+ltd|finance\s+ltd|finserv)\b"""
    )
    private val coolingOffCheckRegex = Regex(
        """(?i)\b(cooling[\s-]*off|look[\s-]*up\s+period)\b"""
    )
    private val itemizedFeesCheckRegex = Regex(
        """(?i)\b(processing\s+fee|upfront\s+charges?|fee\s+breakup|itemized|deductions)\b"""
    )

    /**
     * Pure Kotlin heuristic parser for KFS text (from PDF or pasted text).
     */
    fun parseKfsText(rawText: String): ParsedKfsFields {
        if (rawText.isBlank()) return ParsedKfsFields()

        val principal = principalRegex.find(rawText)?.groupValues?.get(1)?.replace(",", "")
        val tenureMonths = tenureMonthsRegex.find(rawText)?.groupValues?.get(1)
            ?: tenureYearsRegex.find(rawText)?.groupValues?.get(1)?.toIntOrNull()?.times(12)?.toString()
        val rate = rateRegex.find(rawText)?.groupValues?.get(1)
        val processingFee = processingFeeRegex.find(rawText)?.groupValues?.get(1)?.replace(",", "")
        val insurance = insuranceRegex.find(rawText)?.groupValues?.get(1)?.replace(",", "")
        val prepayment = prepaymentRegex.find(rawText)?.groupValues?.get(1)
        val coolingOff = coolingOffRegex.find(rawText)?.groupValues?.get(1)
        val lender = lenderRegex.find(rawText)?.groupValues?.get(1)?.trim()?.trimEnd('.', ',', ';')

        val fieldsFound = listOfNotNull(
            principal, tenureMonths, rate, processingFee, insurance, prepayment, coolingOff, lender
        ).size

        return ParsedKfsFields(
            principal = principal,
            tenureMonths = tenureMonths,
            claimedRatePercent = rate,
            processingFee = processingFee,
            insuranceAddOn = insurance,
            prepaymentPenaltyPercent = prepayment,
            coolingOffDays = coolingOff,
            lenderName = lender,
            hasRegulatedEntityMention = !lender.isNullOrBlank() || regulatedEntityCheckRegex.containsMatchIn(rawText),
            hasCoolingOffMention = !coolingOff.isNullOrBlank() || coolingOffCheckRegex.containsMatchIn(rawText),
            hasGrievanceOfficerMention = grievanceCheckRegex.containsMatchIn(rawText),
            hasItemizedFeesMention = !processingFee.isNullOrBlank() || itemizedFeesCheckRegex.containsMatchIn(rawText),
            matchedFieldCount = fieldsFound
        )
    }

    /**
     * Extracts plain text from a user-selected KFS PDF document completely on-device via PDFBox-Android.
     */
    fun extractTextFromPdfUri(context: Context, uri: Uri): Result<String> {
        return runCatching {
            PDFBoxResourceLoader.init(context.applicationContext)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                PDDocument.load(stream).use { document ->
                    val stripper = PDFTextStripper()
                    stripper.getText(document).trim()
                }
            } ?: error("Unable to open the selected PDF file.")
        }
    }
}
