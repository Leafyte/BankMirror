package com.bankmirror.app

import com.bankmirror.app.core.FinanceEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class FinanceEngineTest {

    @Test
    fun calculateMonthlyEmi_standardLoan_isExact() {
        val emi = FinanceEngine.calculateMonthlyEmi(
            principal = BigDecimal("100000"),
            annualRatePercent = BigDecimal("16.0"),
            tenureMonths = 12
        )
        assertEquals(BigDecimal("9073.09"), emi)
    }

    @Test
    fun calculateMonthlyEmi_zeroPercentRate_splitsPrincipalEvenly() {
        val emi = FinanceEngine.calculateMonthlyEmi(
            principal = BigDecimal("120000"),
            annualRatePercent = BigDecimal.ZERO,
            tenureMonths = 12
        )
        assertEquals(BigDecimal("10000.00"), emi)
    }

    @Test
    fun auditKfsOffer_zeroFees_trueAprMatchesClaimedRateWithZeroSpread() {
        val result = FinanceEngine.auditKfsOffer(
            FinanceEngine.KfsLoanInput(
                principal = BigDecimal("200000"),
                tenureMonths = 24,
                claimedRatePercent = BigDecimal("12.0"),
                processingFee = BigDecimal.ZERO,
                insuranceAddOn = BigDecimal.ZERO,
                prepaymentPenaltyPercent = BigDecimal.ZERO,
                coolingOffDays = 3,
                lenderName = "Test Bank"
            )
        )
        assertTrue(result.isValid)
        assertEquals(BigDecimal("200000.00"), result.netDisbursedAmount)
        assertEquals(BigDecimal("12.00"), result.trueEffectiveAprPercent)
        assertEquals(BigDecimal("0.00"), result.hiddenSpreadPercent)
    }

    @Test
    fun auditKfsOffer_withUpfrontFees_revealsTrueEffectiveAprAndHiddenSpread() {
        val result = FinanceEngine.auditKfsOffer(
            FinanceEngine.KfsLoanInput(
                principal = BigDecimal("100000"),
                tenureMonths = 12,
                claimedRatePercent = BigDecimal("16.0"),
                processingFee = BigDecimal("5900"),
                insuranceAddOn = BigDecimal("4100"),
                prepaymentPenaltyPercent = BigDecimal("4.0"),
                coolingOffDays = 3,
                lenderName = "QuickFin NBFC Ltd"
            )
        )
        assertTrue(result.isValid)
        assertEquals(BigDecimal("10000.00"), result.totalUpfrontDeductions)
        assertEquals(BigDecimal("90000.00"), result.netDisbursedAmount)
        // True Effective APR for ₹90,000 net disbursed vs 12 x ₹9,073.09 is ~36.84%
        assertTrue(
            "Expected True Effective APR > 35%, got ${result.trueEffectiveAprPercent}",
            result.trueEffectiveAprPercent > BigDecimal("35.00")
        )
        assertTrue(
            "Expected Hidden Spread > 19%, got ${result.hiddenSpreadPercent}",
            result.hiddenSpreadPercent > BigDecimal("19.00")
        )
    }

    @Test
    fun auditKfsOffer_zeroPercentNoCostEmiWithFee_exposesHiddenApr() {
        val result = FinanceEngine.auditKfsOffer(
            FinanceEngine.KfsLoanInput(
                principal = BigDecimal("60000"),
                tenureMonths = 6,
                claimedRatePercent = BigDecimal.ZERO,
                processingFee = BigDecimal("3000"),
                insuranceAddOn = BigDecimal.ZERO,
                prepaymentPenaltyPercent = BigDecimal.ZERO,
                coolingOffDays = 3,
                lenderName = "NoCost Fin"
            )
        )
        assertTrue(result.isValid)
        assertTrue(
            "Expected positive APR on 0% loan with processing fee, got ${result.trueEffectiveAprPercent}",
            result.trueEffectiveAprPercent > BigDecimal("15.00")
        )
    }

    @Test
    fun simulateCreditCardPayoff_detectsGrowingDebtAndComparesTrajectories() {
        val sim = FinanceEngine.simulateCreditCardPayoff(
            initialBalance = BigDecimal("100000"),
            aprPercent = BigDecimal("42"),
            slowMonthlyPayment = BigDecimal("3000"), // Below ₹3,500 month-1 interest
            aggressiveMonthlyPayment = BigDecimal("15000"),
            horizonMonths = 36
        )
        assertEquals(BigDecimal("3500.00"), sim.month1InterestBurn)
        assertTrue(sim.slowDebtGrowing)
        assertNull(sim.slowMonthsToZero)
        assertFalse(sim.aggressiveDebtGrowing)
        assertNotNull(sim.aggressiveMonthsToZero)
        assertTrue(sim.aggressiveMonthsToZero!! <= 10)
        assertEquals(BigDecimal("0.00"), sim.aggressiveBalanceAfterHorizon)
        assertTrue(sim.slowBalanceAfterHorizon > BigDecimal("100000"))
    }

    @Test
    fun calculateMabShortfallPenalty_computesBaseAnd18PercentGst() {
        val res = FinanceEngine.calculateMabShortfallPenalty(
            requiredMab = BigDecimal("10000"),
            normalBalance = BigDecimal("15000"),
            lowBalance = BigDecimal("5000"),
            daysAtLowBalance = 20,
            totalDaysInMonth = 30
        )
        // Weighted avg = (15000*10 + 5000*20) / 30 = 250000 / 30 = 8333.33
        assertEquals(BigDecimal("8333.33"), res.achievedMab)
        assertEquals(BigDecimal("1666.67"), res.shortfallAmount)
        // 6% of 1666.67 = 100.00 -> floored to ₹150.00 base + ₹27.00 GST = ₹177.00
        assertEquals(BigDecimal("150.00"), res.basePenalty)
        assertEquals(BigDecimal("27.00"), res.gstOnPenalty)
        assertEquals(BigDecimal("177.00"), res.totalPenalty)
    }

    @Test
    fun simulateMadTrapSchedule_totalDueBurnsZeroInterestWhileMadCompounds() {
        val totalDue = FinanceEngine.simulateMadTrapSchedule(
            initialSpend = BigDecimal("20000"),
            aprPercent = BigDecimal("42"),
            months = 4,
            payTotalDue = true
        )
        assertEquals(BigDecimal("0.00"), totalDue.last().cumulativeInterest)
        assertEquals(BigDecimal("0.00"), totalDue.last().closingBalance)

        val madOnly = FinanceEngine.simulateMadTrapSchedule(
            initialSpend = BigDecimal("20000"),
            aprPercent = BigDecimal("42"),
            months = 4,
            payTotalDue = false
        )
        assertTrue(madOnly.last().cumulativeInterest > BigDecimal("1500.00"))
        assertTrue(madOnly.last().closingBalance > BigDecimal("15000.00"))
    }

    @Test
    fun formatInr_usesIndianGroupingCorrectly() {
        assertEquals("₹500", FinanceEngine.formatInr(BigDecimal("500")))
        assertEquals("₹25,000", FinanceEngine.formatInr(BigDecimal("25000")))
        assertEquals("₹1,00,000", FinanceEngine.formatInr(BigDecimal("100000")))
        assertEquals("₹12,34,567.50", FinanceEngine.formatInr(BigDecimal("1234567.50"), includePaise = true))
        assertEquals("-₹590", FinanceEngine.formatInr(BigDecimal("-590")))
    }
}
