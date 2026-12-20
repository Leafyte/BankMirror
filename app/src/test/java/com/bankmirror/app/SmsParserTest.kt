package com.bankmirror.app

import com.bankmirror.app.core.SmsParser
import com.bankmirror.app.data.AppLanguage
import com.bankmirror.app.data.BankCodeCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class SmsParserTest {

    @Test
    fun scrubPii_masksAccountsPhonesAndUpiIdsWhileKeepingAmountsAndCodes() {
        val raw = "Alert: Rs. 4,850.00 debited from A/c 123456789012 (XX4821) via ACH-DR to user@okaxis. Call +91-9876543210."
        val scrubbed = SmsParser.scrubPii(raw)

        assertFalse("Account number should be masked", scrubbed.contains("123456789012"))
        assertFalse("Masked account suffix should be masked", scrubbed.contains("XX4821"))
        assertFalse("Phone number should be masked", scrubbed.contains("9876543210"))
        assertFalse("UPI ID should be masked", scrubbed.contains("user@okaxis"))
        assertTrue("Bank code must stay visible", scrubbed.contains("ACH-DR"))
        assertTrue("Rupee amount must stay visible", scrubbed.contains("Rs. 4,850.00"))
    }

    @Test
    fun catalog_containsAllRequiredCodesAndCompleteMultilingualTranslations() {
        val requiredCodes = listOf(
            "ACH-DR", "ACH-CR", "ECS-RTN", "NACH", "MAB-CHG", "AMB-CHG",
            "IMPS/P2A", "IMPS/P2P", "NEFT", "RTGS", "LIEN-HOLD", "CKYC",
            "POS", "ATW/ATM-CHG", "SMS-CHG", "DEBIT-CARD-AMC", "GST-ON-CHG",
            "UPI-REV", "AUTOPAY"
        )
        val availableCodes = BankCodeCatalog.entries.map { it.code }.toSet()

        requiredCodes.forEach { code ->
            assertTrue("Missing required bank code: $code", code in availableCodes)
        }

        BankCodeCatalog.entries.forEach { entry ->
            AppLanguage.entries.forEach { lang ->
                assertTrue("${entry.code} missing title for $lang", entry.title.get(lang).isNotBlank())
                assertTrue("${entry.code} missing meaning for $lang", entry.meaning.get(lang).isNotBlank())
                assertTrue("${entry.code} missing nextStep for $lang", entry.nextStep.get(lang).isNotBlank())
            }
        }
    }

    @Test
    fun decodeSms_allFourSampleChipsDecodeExpectedPrimaryCode() {
        val expectedCodes = listOf("ACH-DR", "MAB-CHG", "ECS-RTN", "LIEN-HOLD")
        BankCodeCatalog.sampleChips.forEachIndexed { idx, sample ->
            val result = SmsParser.decodeSms(sample.smsText)
            assertNotNull("Expected match for ${sample.chipLabel}", result.primaryMatch)
            assertEquals(expectedCodes[idx], result.primaryMatch?.code)
            assertNotNull("Expected amount extraction for ${sample.chipLabel}", result.primaryAmount)
        }
    }

    @Test
    fun scanStatementForSilentFees_totalsOnlyFeesAndIgnoresBalancesAndImps() {
        val report = SmsParser.scanStatementForSilentFees(BankCodeCatalog.sampleStatementForRadar)

        assertEquals(7, report.scannedLines)
        // 6 fee lines (MAB-CHG 500 + GST 90 + SMS 17.70 + ECS-RTN 500 + ATM 24.78 + AMC 295); IMPS skipped
        assertEquals(6, report.findings.size)
        assertEquals(BigDecimal("1427.48"), report.totalDetectedFees)
    }
}
