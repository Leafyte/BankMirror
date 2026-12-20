package com.bankmirror.app.core

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Pure BigDecimal financial math engine for BankMirror.
 * Avoids Double/Float for all rupee, EMI, monthly compounding, and IRR/APR calculations.
 */
object FinanceEngine {

    private val MC = MathContext(16, RoundingMode.HALF_UP)
    private val HUNDRED = BigDecimal("100")
    private val TWELVE = BigDecimal("12")
    private val TWELVE_HUNDRED = BigDecimal("1200")
    private val GST_RATE = BigDecimal("0.18")
    private val ZERO = BigDecimal.ZERO
    private val ONE = BigDecimal.ONE
    private val TWO = BigDecimal("2")

    data class KfsLoanInput(
        val principal: BigDecimal,
        val tenureMonths: Int,
        val claimedRatePercent: BigDecimal,
        val processingFee: BigDecimal,
        val insuranceAddOn: BigDecimal,
        val prepaymentPenaltyPercent: BigDecimal,
        val coolingOffDays: Int,
        val lenderName: String
    )

    data class KfsAuditResult(
        val isValid: Boolean,
        val errorMessage: String? = null,
        val monthlyEmi: BigDecimal = ZERO,
        val totalRepayment: BigDecimal = ZERO,
        val totalInterestPayable: BigDecimal = ZERO,
        val totalUpfrontDeductions: BigDecimal = ZERO,
        val netDisbursedAmount: BigDecimal = ZERO,
        val totalCostOfCredit: BigDecimal = ZERO,
        val claimedRatePercent: BigDecimal = ZERO,
        val trueEffectiveAprPercent: BigDecimal = ZERO,
        val compoundedAnnualYieldPercent: BigDecimal = ZERO,
        val hiddenSpreadPercent: BigDecimal = ZERO,
        val prepaymentPenaltyOnHalfPrincipal: BigDecimal = ZERO
    )

    data class PayoffPoint(
        val month: Int,
        val remainingBalance: BigDecimal,
        val interestThisMonth: BigDecimal,
        val cumulativeInterest: BigDecimal
    )

    data class CreditCardPayoffSimulation(
        val initialBalance: BigDecimal,
        val aprPercent: BigDecimal,
        val slowMonthlyPayment: BigDecimal,
        val aggressiveMonthlyPayment: BigDecimal,
        val horizonMonths: Int,
        val month1InterestBurn: BigDecimal,
        val slowSeries: List<PayoffPoint>,
        val aggressiveSeries: List<PayoffPoint>,
        val slowBalanceAfterHorizon: BigDecimal,
        val aggressiveBalanceAfterHorizon: BigDecimal,
        val slowTotalInterestInHorizon: BigDecimal,
        val aggressiveTotalInterestInHorizon: BigDecimal,
        val slowMonthsToZero: Int?,
        val aggressiveMonthsToZero: Int?,
        val slowDebtGrowing: Boolean,
        val aggressiveDebtGrowing: Boolean
    )

    data class MabPenaltyResult(
        val requiredMab: BigDecimal,
        val achievedMab: BigDecimal,
        val shortfallAmount: BigDecimal,
        val shortfallPercent: BigDecimal,
        val basePenalty: BigDecimal,
        val gstOnPenalty: BigDecimal,
        val totalPenalty: BigDecimal
    )

    data class MadMonthEntry(
        val month: Int,
        val openingBalance: BigDecimal,
        val interestCharged: BigDecimal,
        val paymentMade: BigDecimal,
        val closingBalance: BigDecimal,
        val cumulativeInterest: BigDecimal
    )

    /**
     * Standard reducing-balance EMI formula using BigDecimal with RoundingMode.HALF_UP.
     */
    fun calculateMonthlyEmi(
        principal: BigDecimal,
        annualRatePercent: BigDecimal,
        tenureMonths: Int
    ): BigDecimal {
        if (principal <= ZERO || tenureMonths <= 0) {
            return ZERO.setScale(2, RoundingMode.HALF_UP)
        }
        if (annualRatePercent <= ZERO) {
            return principal.divide(BigDecimal(tenureMonths), 2, RoundingMode.HALF_UP)
        }

        val monthlyRate = annualRatePercent.divide(TWELVE_HUNDRED, MC)
        val onePlusR = ONE.add(monthlyRate, MC)
        val factor = onePlusR.pow(tenureMonths, MC)
        val numerator = principal.multiply(monthlyRate, MC).multiply(factor, MC)
        val denominator = factor.subtract(ONE, MC)
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP)
    }

    /**
     * Solves for the monthly IRR `r` where:
     *   PV(r) = EMI * (1 - (1 + r)^(-n)) / r = netDisbursed
     * using safeguarded Newton-Raphson in BigDecimal.
     *
     * Returns the monthly IRR as a decimal fraction (e.g. 0.015 for 1.5%/month).
     */
    fun solveMonthlyIrr(
        netDisbursed: BigDecimal,
        monthlyEmi: BigDecimal,
        tenureMonths: Int,
        initialAnnualRateHintPercent: BigDecimal = BigDecimal("18")
    ): BigDecimal? {
        if (netDisbursed <= ZERO || monthlyEmi <= ZERO || tenureMonths <= 0) {
            return null
        }

        val totalPaid = monthlyEmi.multiply(BigDecimal(tenureMonths), MC)
        if (totalPaid <= netDisbursed) {
            return ZERO
        }

        val n = BigDecimal(tenureMonths)
        val epsilon = BigDecimal("0.0000000001")
        val tolerance = BigDecimal("0.00000001")

        var low = BigDecimal("0.000000001")
        var high = BigDecimal("5.0") // Up to 6000% nominal APR upper bound

        // Ensure upper bound produces f(high) < 0
        while (annuityPv(monthlyEmi, high, tenureMonths).compareTo(netDisbursed) > 0 && high < BigDecimal("100")) {
            high = high.multiply(TWO, MC)
        }

        var r = initialAnnualRateHintPercent.divide(TWELVE_HUNDRED, MC)
        if (r <= low || r >= high) {
            r = BigDecimal("0.015")
        }

        for (iteration in 0 until 100) {
            val onePlusR = ONE.add(r, MC)
            val powN = onePlusR.pow(tenureMonths, MC)
            val invPowN = ONE.divide(powN, MC)
            val invPowNPlus1 = invPowN.divide(onePlusR, MC)

            val oneMinusU = ONE.subtract(invPowN, MC)
            val pv = monthlyEmi.multiply(oneMinusU, MC).divide(r, MC)
            val f = pv.subtract(netDisbursed, MC)

            if (f.abs() <= tolerance) {
                return r
            }

            // Strictly decreasing function in r > 0: f(r) > 0 means r is too low
            if (f > ZERO) {
                low = r
            } else {
                high = r
            }

            // Derivative f'(r) = EMI * [n * r * (1+r)^(-(n+1)) - (1 - (1+r)^(-n))] / r^2
            val derivNum = n.multiply(r, MC).multiply(invPowNPlus1, MC).subtract(oneMinusU, MC)
            val rSquared = r.multiply(r, MC)
            val fPrime = monthlyEmi.multiply(derivNum, MC).divide(rSquared, MC)

            val nextR = if (fPrime.abs() > BigDecimal("1E-18")) {
                val newtonStep = r.subtract(f.divide(fPrime, MC), MC)
                if (newtonStep > low && newtonStep < high) {
                    newtonStep
                } else {
                    low.add(high, MC).divide(TWO, MC)
                }
            } else {
                low.add(high, MC).divide(TWO, MC)
            }

            if (nextR.subtract(r, MC).abs() <= epsilon) {
                return nextR
            }
            r = nextR
        }

        return r
    }

    private fun annuityPv(emi: BigDecimal, r: BigDecimal, n: Int): BigDecimal {
        val powN = ONE.add(r, MC).pow(n, MC)
        val invPowN = ONE.divide(powN, MC)
        return emi.multiply(ONE.subtract(invPowN, MC), MC).divide(r, MC)
    }

    /**
     * Full KFS / Loan Audit calculating EMI, upfront deductions, net disbursement,
     * True Effective APR (RBI KFS annualized IRR method: monthlyIRR * 12 * 100),
     * compounded annual yield, and hidden spread over claimed rate.
     */
    fun auditKfsOffer(input: KfsLoanInput): KfsAuditResult {
        if (input.principal <= ZERO) {
            return KfsAuditResult(isValid = false, errorMessage = "Enter a valid principal amount greater than ₹0.")
        }
        if (input.tenureMonths <= 0 || input.tenureMonths > 360) {
            return KfsAuditResult(isValid = false, errorMessage = "Tenure must be between 1 and 360 months.")
        }
        if (input.claimedRatePercent < ZERO || input.claimedRatePercent > BigDecimal("100")) {
            return KfsAuditResult(isValid = false, errorMessage = "Claimed interest rate must be between 0% and 100%.")
        }
        if (input.processingFee < ZERO || input.insuranceAddOn < ZERO) {
            return KfsAuditResult(isValid = false, errorMessage = "Fees cannot be negative.")
        }

        val upfrontDeductions = input.processingFee.add(input.insuranceAddOn, MC)
            .setScale(2, RoundingMode.HALF_UP)
        val netDisbursed = input.principal.subtract(upfrontDeductions, MC)
            .setScale(2, RoundingMode.HALF_UP)

        if (netDisbursed <= ZERO) {
            return KfsAuditResult(
                isValid = false,
                errorMessage = "Upfront deductions exceed or equal the principal loan amount."
            )
        }

        val emi = calculateMonthlyEmi(input.principal, input.claimedRatePercent, input.tenureMonths)
        val totalRepayment = emi.multiply(BigDecimal(input.tenureMonths), MC)
            .setScale(2, RoundingMode.HALF_UP)
        val totalInterest = totalRepayment.subtract(input.principal, MC)
            .max(ZERO)
            .setScale(2, RoundingMode.HALF_UP)
        val totalCostOfCredit = totalInterest.add(upfrontDeductions, MC)
            .setScale(2, RoundingMode.HALF_UP)

        val monthlyIrr = solveMonthlyIrr(
            netDisbursed = netDisbursed,
            monthlyEmi = emi,
            tenureMonths = input.tenureMonths,
            initialAnnualRateHintPercent = input.claimedRatePercent.max(BigDecimal("12"))
        ) ?: return KfsAuditResult(
            isValid = false,
            errorMessage = "Could not solve effective APR for these inputs."
        )

        val trueEffectiveApr = monthlyIrr.multiply(TWELVE, MC).multiply(HUNDRED, MC)
            .setScale(2, RoundingMode.HALF_UP)
        val compoundedYield = ONE.add(monthlyIrr, MC).pow(12, MC)
            .subtract(ONE, MC)
            .multiply(HUNDRED, MC)
            .setScale(2, RoundingMode.HALF_UP)
        val claimedScaled = input.claimedRatePercent.setScale(2, RoundingMode.HALF_UP)
        val hiddenSpread = trueEffectiveApr.subtract(claimedScaled, MC)
            .setScale(2, RoundingMode.HALF_UP)

        val halfPrincipal = input.principal.divide(TWO, MC)
        val prepaymentSample = halfPrincipal
            .multiply(input.prepaymentPenaltyPercent.max(ZERO), MC)
            .divide(HUNDRED, 2, RoundingMode.HALF_UP)

        return KfsAuditResult(
            isValid = true,
            monthlyEmi = emi,
            totalRepayment = totalRepayment,
            totalInterestPayable = totalInterest,
            totalUpfrontDeductions = upfrontDeductions,
            netDisbursedAmount = netDisbursed,
            totalCostOfCredit = totalCostOfCredit,
            claimedRatePercent = claimedScaled,
            trueEffectiveAprPercent = trueEffectiveApr,
            compoundedAnnualYieldPercent = compoundedYield,
            hiddenSpreadPercent = hiddenSpread,
            prepaymentPenaltyOnHalfPrincipal = prepaymentSample
        )
    }

    /**
     * Simulates Credit Card Payoff comparing Slow vs Aggressive fixed monthly payments.
     * Uses monthly compounding (APR / 12) with BigDecimal, no new spends, excluding GST on interest.
     */
    fun simulateCreditCardPayoff(
        initialBalance: BigDecimal,
        aprPercent: BigDecimal,
        slowMonthlyPayment: BigDecimal,
        aggressiveMonthlyPayment: BigDecimal,
        horizonMonths: Int
    ): CreditCardPayoffSimulation {
        val safeBalance = initialBalance.max(ZERO).setScale(2, RoundingMode.HALF_UP)
        val safeApr = aprPercent.max(ZERO)
        val safeHorizon = horizonMonths.coerceIn(1, 120)
        val monthlyRate = safeApr.divide(TWELVE_HUNDRED, MC)

        val month1Interest = safeBalance.multiply(monthlyRate, MC)
            .setScale(2, RoundingMode.HALF_UP)

        val slowResult = runPayoffTrajectory(safeBalance, monthlyRate, slowMonthlyPayment.max(ZERO), safeHorizon)
        val aggResult = runPayoffTrajectory(safeBalance, monthlyRate, aggressiveMonthlyPayment.max(ZERO), safeHorizon)

        return CreditCardPayoffSimulation(
            initialBalance = safeBalance,
            aprPercent = safeApr.setScale(2, RoundingMode.HALF_UP),
            slowMonthlyPayment = slowMonthlyPayment.max(ZERO).setScale(2, RoundingMode.HALF_UP),
            aggressiveMonthlyPayment = aggressiveMonthlyPayment.max(ZERO).setScale(2, RoundingMode.HALF_UP),
            horizonMonths = safeHorizon,
            month1InterestBurn = month1Interest,
            slowSeries = slowResult.points,
            aggressiveSeries = aggResult.points,
            slowBalanceAfterHorizon = slowResult.points.last().remainingBalance,
            aggressiveBalanceAfterHorizon = aggResult.points.last().remainingBalance,
            slowTotalInterestInHorizon = slowResult.points.last().cumulativeInterest,
            aggressiveTotalInterestInHorizon = aggResult.points.last().cumulativeInterest,
            slowMonthsToZero = slowResult.monthsToZero,
            aggressiveMonthsToZero = aggResult.monthsToZero,
            slowDebtGrowing = slowMonthlyPayment <= month1Interest && safeBalance > ZERO,
            aggressiveDebtGrowing = aggressiveMonthlyPayment <= month1Interest && safeBalance > ZERO
        )
    }

    private data class TrajectoryOutput(
        val points: List<PayoffPoint>,
        val monthsToZero: Int?
    )

    private fun runPayoffTrajectory(
        initialBalance: BigDecimal,
        monthlyRate: BigDecimal,
        monthlyPayment: BigDecimal,
        horizonMonths: Int
    ): TrajectoryOutput {
        val points = mutableListOf(
            PayoffPoint(
                month = 0,
                remainingBalance = initialBalance,
                interestThisMonth = ZERO.setScale(2, RoundingMode.HALF_UP),
                cumulativeInterest = ZERO.setScale(2, RoundingMode.HALF_UP)
            )
        )

        var balance = initialBalance
        var cumulativeInterest = ZERO.setScale(2, RoundingMode.HALF_UP)
        var monthsToZero: Int? = if (initialBalance <= ZERO) 0 else null

        // Run up to max(horizonMonths, 360) so we can report accurate estimated months to zero even beyond horizon
        val maxSimMonths = maxOf(horizonMonths, 360)
        val month1Interest = initialBalance.multiply(monthlyRate, MC).setScale(2, RoundingMode.HALF_UP)
        val canEverFinish = monthlyPayment > month1Interest || initialBalance <= ZERO

        for (m in 1..maxSimMonths) {
            if (balance <= ZERO) {
                if (m <= horizonMonths) {
                    points.add(
                        PayoffPoint(
                            month = m,
                            remainingBalance = ZERO.setScale(2, RoundingMode.HALF_UP),
                            interestThisMonth = ZERO.setScale(2, RoundingMode.HALF_UP),
                            cumulativeInterest = cumulativeInterest
                        )
                    )
                } else {
                    break
                }
                continue
            }

            val interest = balance.multiply(monthlyRate, MC).setScale(2, RoundingMode.HALF_UP)
            val totalDue = balance.add(interest, MC)
            val actualPayment = monthlyPayment.min(totalDue)
            balance = totalDue.subtract(actualPayment, MC).max(ZERO).setScale(2, RoundingMode.HALF_UP)
            cumulativeInterest = cumulativeInterest.add(interest, MC).setScale(2, RoundingMode.HALF_UP)

            if (balance <= ZERO && monthsToZero == null) {
                monthsToZero = m
            }

            if (m <= horizonMonths) {
                points.add(
                    PayoffPoint(
                        month = m,
                        remainingBalance = balance,
                        interestThisMonth = interest,
                        cumulativeInterest = cumulativeInterest
                    )
                )
            } else if (!canEverFinish) {
                break
            }
        }

        return TrajectoryOutput(points = points, monthsToZero = monthsToZero)
    }

    /**
     * Computes Monthly Average Balance (MAB) shortfall penalty + 18% GST for Practice Bank Sandbox.
     * Uses common Indian bank slab logic: 6% of shortfall (min ₹150, max ₹600) + 18% GST.
     */
    fun calculateMabShortfallPenalty(
        requiredMab: BigDecimal,
        normalBalance: BigDecimal,
        lowBalance: BigDecimal,
        daysAtLowBalance: Int,
        totalDaysInMonth: Int = 30
    ): MabPenaltyResult {
        val safeLowDays = daysAtLowBalance.coerceIn(0, totalDaysInMonth)
        val normalDays = totalDaysInMonth - safeLowDays

        val weightedSum = normalBalance.multiply(BigDecimal(normalDays), MC)
            .add(lowBalance.multiply(BigDecimal(safeLowDays), MC), MC)
        val achievedMab = weightedSum.divide(BigDecimal(totalDaysInMonth), 2, RoundingMode.HALF_UP)
        val shortfall = requiredMab.subtract(achievedMab, MC).max(ZERO).setScale(2, RoundingMode.HALF_UP)

        if (shortfall <= ZERO) {
            return MabPenaltyResult(
                requiredMab = requiredMab.setScale(2, RoundingMode.HALF_UP),
                achievedMab = achievedMab,
                shortfallAmount = ZERO.setScale(2, RoundingMode.HALF_UP),
                shortfallPercent = ZERO.setScale(2, RoundingMode.HALF_UP),
                basePenalty = ZERO.setScale(2, RoundingMode.HALF_UP),
                gstOnPenalty = ZERO.setScale(2, RoundingMode.HALF_UP),
                totalPenalty = ZERO.setScale(2, RoundingMode.HALF_UP)
            )
        }

        val shortfallPercent = shortfall.multiply(HUNDRED, MC)
            .divide(requiredMab.max(ONE), 2, RoundingMode.HALF_UP)

        val rawSixPercent = shortfall.multiply(BigDecimal("0.06"), MC).setScale(2, RoundingMode.HALF_UP)
        val basePenalty = rawSixPercent.max(BigDecimal("150.00")).min(BigDecimal("600.00"))
        val gst = basePenalty.multiply(GST_RATE, MC).setScale(2, RoundingMode.HALF_UP)
        val totalPenalty = basePenalty.add(gst, MC).setScale(2, RoundingMode.HALF_UP)

        return MabPenaltyResult(
            requiredMab = requiredMab.setScale(2, RoundingMode.HALF_UP),
            achievedMab = achievedMab,
            shortfallAmount = shortfall,
            shortfallPercent = shortfallPercent,
            basePenalty = basePenalty,
            gstOnPenalty = gst,
            totalPenalty = totalPenalty
        )
    }

    /**
     * Generates month-by-month Credit Card MAD Trap schedule for Sandbox Scenario 2.
     */
    fun simulateMadTrapSchedule(
        initialSpend: BigDecimal,
        aprPercent: BigDecimal,
        months: Int,
        payTotalDue: Boolean,
        madPercent: BigDecimal = BigDecimal("5"),
        minMadFloor: BigDecimal = BigDecimal("200")
    ): List<MadMonthEntry> {
        val entries = mutableListOf<MadMonthEntry>()
        var balance = initialSpend.max(ZERO).setScale(2, RoundingMode.HALF_UP)
        var cumulativeInterest = ZERO.setScale(2, RoundingMode.HALF_UP)
        val monthlyRate = aprPercent.divide(TWELVE_HUNDRED, MC)

        for (m in 1..months.coerceIn(1, 24)) {
            if (balance <= ZERO) {
                entries.add(
                    MadMonthEntry(
                        month = m,
                        openingBalance = ZERO.setScale(2, RoundingMode.HALF_UP),
                        interestCharged = ZERO.setScale(2, RoundingMode.HALF_UP),
                        paymentMade = ZERO.setScale(2, RoundingMode.HALF_UP),
                        closingBalance = ZERO.setScale(2, RoundingMode.HALF_UP),
                        cumulativeInterest = cumulativeInterest
                    )
                )
                continue
            }

            if (payTotalDue) {
                entries.add(
                    MadMonthEntry(
                        month = m,
                        openingBalance = balance,
                        interestCharged = ZERO.setScale(2, RoundingMode.HALF_UP),
                        paymentMade = balance,
                        closingBalance = ZERO.setScale(2, RoundingMode.HALF_UP),
                        cumulativeInterest = cumulativeInterest
                    )
                )
                balance = ZERO.setScale(2, RoundingMode.HALF_UP)
            } else {
                // Month 1 payment happens on due date (no interest on initial spend until unpaid balance rolls over)
                val interest = if (m == 1) {
                    ZERO.setScale(2, RoundingMode.HALF_UP)
                } else {
                    balance.multiply(monthlyRate, MC).setScale(2, RoundingMode.HALF_UP)
                }
                val totalWithInterest = balance.add(interest, MC)
                val calculatedMad = totalWithInterest.multiply(madPercent, MC)
                    .divide(HUNDRED, 2, RoundingMode.HALF_UP)
                    .max(minMadFloor)
                    .min(totalWithInterest)
                val closing = totalWithInterest.subtract(calculatedMad, MC)
                    .max(ZERO)
                    .setScale(2, RoundingMode.HALF_UP)
                cumulativeInterest = cumulativeInterest.add(interest, MC).setScale(2, RoundingMode.HALF_UP)

                entries.add(
                    MadMonthEntry(
                        month = m,
                        openingBalance = balance,
                        interestCharged = interest,
                        paymentMade = calculatedMad,
                        closingBalance = closing,
                        cumulativeInterest = cumulativeInterest
                    )
                )
                balance = closing
            }
        }
        return entries
    }

    /**
     * Formats BigDecimal into Indian Rupee grouping format (e.g. ₹1,25,000 or ₹12,34,567.50).
     */
    fun formatInr(amount: BigDecimal, includePaise: Boolean = false): String {
        val negative = amount < ZERO
        val absValue = amount.abs().setScale(if (includePaise) 2 else 0, RoundingMode.HALF_UP)
        val plain = absValue.toPlainString()
        val parts = plain.split(".")
        val intPart = parts[0]
        val fracPart = if (includePaise && parts.size > 1) ".${parts[1]}" else ""

        val grouped = if (intPart.length <= 3) {
            intPart
        } else {
            val lastThree = intPart.takeLast(3)
            val rest = intPart.dropLast(3)
            val sb = StringBuilder()
            var i = rest.length
            while (i > 0) {
                val start = maxOf(0, i - 2)
                if (sb.isNotEmpty()) sb.insert(0, ",")
                sb.insert(0, rest.substring(start, i))
                i -= 2
            }
            "$sb,$lastThree"
        }

        val prefix = if (negative) "-₹" else "₹"
        return "$prefix$grouped$fracPart"
    }

    fun formatPercent(value: BigDecimal, decimals: Int = 2): String {
        return "${value.setScale(decimals, RoundingMode.HALF_UP).toPlainString()}%"
    }
}
