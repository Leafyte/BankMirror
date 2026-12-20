package com.bankmirror.app

import com.bankmirror.app.core.KfsPdfParser
import com.bankmirror.app.data.LoanTypesCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KfsPdfParserTest {

    @Test
    fun parseKfsText_extractsAllFieldsAndRbiChecklistFlags() {
        val parsed = KfsPdfParser.parseKfsText(LoanTypesCatalog.sampleKfsOffer.sampleDocumentText)

        assertEquals("100000", parsed.principal)
        assertEquals("12", parsed.tenureMonths)
        assertEquals("16.0", parsed.claimedRatePercent)
        assertEquals("5900", parsed.processingFee)
        assertEquals("4100", parsed.insuranceAddOn)
        assertEquals("4.0", parsed.prepaymentPenaltyPercent)
        assertEquals("3", parsed.coolingOffDays)
        assertEquals("QuickFin NBFC Ltd (RBI Registered RE)", parsed.lenderName)

        assertTrue(parsed.hasRegulatedEntityMention)
        assertTrue(parsed.hasCoolingOffMention)
        assertTrue(parsed.hasGrievanceOfficerMention)
        assertTrue(parsed.hasItemizedFeesMention)
        assertEquals(8, parsed.matchedFieldCount)
    }
}
