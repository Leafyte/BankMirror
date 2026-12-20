package com.bankmirror.app.data

enum class LoanRiskLevel(val label: String) {
    HIGH("HIGH RISK"),
    MEDIUM("MODERATE RISK"),
    LOW("LOWER RISK")
}

enum class LoanCategory(val label: String) {
    ALL("All"),
    UNSECURED("Unsecured"),
    SECURED("Secured"),
    ASSET_BACKED("Asset-Backed")
}

data class LoanTypeInfo(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: LoanCategory,
    val riskLevel: LoanRiskLevel,
    val typicalRisk: String,
    val typicalRateBand: String,
    val whatYouPledge: String,
    val hiddenChargesToWatch: List<String>,
    val keyMechanics: String,
    val oneQuestionToAskBank: String
)

data class CreditCardXRayTopic(
    val id: String,
    val title: String,
    val tag: String,
    val isTrapAlert: Boolean,
    val plainSummary: String,
    val realExample: String,
    val smartRule: String
)

data class SampleKfsOffer(
    val principal: String,
    val tenureMonths: String,
    val claimedRatePercent: String,
    val processingFee: String,
    val insuranceAddOn: String,
    val prepaymentPenaltyPercent: String,
    val coolingOffDays: String,
    val lenderName: String,
    val sampleDocumentText: String
)

/**
 * Static offline catalogs for Loan Types Encyclopedia, Credit Card X-Ray, and sample KFS offer.
 */
object LoanTypesCatalog {

    val sampleKfsOffer = SampleKfsOffer(
        principal = "100000",
        tenureMonths = "12",
        claimedRatePercent = "16.0",
        processingFee = "5900",
        insuranceAddOn = "4100",
        prepaymentPenaltyPercent = "4.0",
        coolingOffDays = "3",
        lenderName = "QuickFin NBFC Ltd (RBI Registered RE)",
        sampleDocumentText = """
            KEY FACT STATEMENT (KFS) - DIGITAL PERSONAL LOAN
            Regulated Entity: QuickFin NBFC Ltd (RBI Registered RE)
            Loan Amount: Rs. 1,00,000
            Tenure: 12 months
            Interest Rate: 16.0% p.a. (reducing)
            Processing Fee: Rs. 5,900 (incl. GST, deducted upfront)
            Credit Shield Insurance: Rs. 4,100 (optional add-on, deducted upfront)
            Net Disbursed Amount: Rs. 90,000
            Prepayment Penalty: 4.0% on principal prepaid
            Cooling-off Period: 3 days from disbursement
            Grievance Redressal Officer: Priya Nair, gro@quickfin-example.in, Tel: 1800-000-1234
        """.trimIndent()
    )

    val loanTypes: List<LoanTypeInfo> = listOf(
        LoanTypeInfo(
            id = "personal_digital",
            name = "Personal / Instant Digital Loan",
            subtitle = "Unsecured cash loan via bank or fintech app",
            category = LoanCategory.UNSECURED,
            riskLevel = LoanRiskLevel.HIGH,
            typicalRisk = "High APR (14%–36%+) & heavy upfront deductions that inflate effective APR far above the advertised headline rate.",
            typicalRateBand = "11% – 36%+ APR",
            whatYouPledge = "Nothing physically (unsecured), backed by your salary/income, e-NACH auto-debit mandate, and CIBIL credit score.",
            hiddenChargesToWatch = listOf(
                "Upfront processing fee (2%–8% + 18% GST) deducted from disbursement",
                "Pre-checked Credit Shield insurance / wellness bundles deducted upfront",
                "Foreclosure / prepayment penalty of 2%–5% + GST and lock-in period",
                "Steep penal charges (2%–3% per month) + ₹500 NACH bounce fees"
            ),
            keyMechanics = "Always check the RBI-mandated Key Fact Statement (KFS) for the Net Disbursed Amount and True APR—never trust a flat monthly rate like '1.5% per month' (which is ~32% reducing APR!).",
            oneQuestionToAskBank = "What is the exact Net Disbursed Amount in my bank account, the True APR in the KFS, and can I remove the bundled insurance?"
        ),
        LoanTypeInfo(
            id = "home_loan",
            name = "Home Loan",
            subtitle = "Floating vs. fixed, repo-linked reset, prepayment rules",
            category = LoanCategory.SECURED,
            riskLevel = LoanRiskLevel.LOW,
            typicalRisk = "Long tenure (15–30 yrs) means small interest rate hikes silently extend your loan by years if the bank increases tenure instead of EMI.",
            typicalRateBand = "8.35% – 10.50% p.a.",
            whatYouPledge = "Original property title deed (equitable mortgage) pledged to the bank until final NOC and lien cancellation.",
            hiddenChargesToWatch = listOf(
                "Legal, technical valuation, CERSAI, and MODT stamp duty charges",
                "Conversion / rate-reset fee (₹2,500–₹10,000 + GST) when switching to a lower repo spread",
                "Bundled home loan protection insurance added into the loan principal (charging 20-year interest on insurance!)",
                "Prepayment penalty on FIXED-rate or dual-rate home loans"
            ),
            keyMechanics = "RBI mandates ZERO prepayment/foreclosure penalty on floating-rate home loans taken by individuals for non-business purposes. Repo-linked (EBLR) loans must reset at least once every 3 months—verify rate cuts pass through just as fast as rate hikes.",
            oneQuestionToAskBank = "Is this an EBLR repo-linked floating loan with zero prepayment penalty, and how quickly will my rate drop when RBI cuts the repo rate?"
        ),
        LoanTypeInfo(
            id = "education_loan",
            name = "Education Loan",
            subtitle = "Moratorium simple interest trap & co-applicant risk",
            category = LoanCategory.UNSECURED,
            riskLevel = LoanRiskLevel.MEDIUM,
            typicalRisk = "Moratorium is NOT an interest-free holiday—simple interest accumulates every single day during study + grace period and capitalizes into a bigger loan at EMI start.",
            typicalRateBand = "8.50% – 14.50% p.a.",
            whatYouPledge = "Parent/guardian as co-applicant (whose CIBIL and income are legally liable); loans above ₹7.5 Lakh typically require property or FD collateral.",
            hiddenChargesToWatch = listOf(
                "Unpaid moratorium interest getting added to principal (compounding later)",
                "Forex conversion markup & wire fees for overseas university disbursements",
                "Mandatory life insurance bundled into disbursement",
                "Higher spread on NBFC education loans vs public sector banks"
            ),
            keyMechanics = "Paying even just the monthly simple interest during the study moratorium prevents principal ballooning and often earns a 0.5%–1% interest concession from Indian banks.",
            oneQuestionToAskBank = "How much simple interest will accrue during my moratorium period, and do I get a rate discount if my family pays interest while I study?"
        ),
        LoanTypeInfo(
            id = "auto_twowheeler",
            name = "Auto / Two-Wheeler Loan",
            subtitle = "Hypothecation removal & dealer insurance bundling",
            category = LoanCategory.SECURED,
            riskLevel = LoanRiskLevel.MEDIUM,
            typicalRisk = "Dealers often quote misleading 'flat interest rates' (e.g. 9% flat ≈ 16.5% reducing APR) and pad loans with overpriced dealer insurance and accessories.",
            typicalRateBand = "8.8% – 13% (Car) | 12% – 24% (2W)",
            whatYouPledge = "Vehicle hypothecation endorsed on your RC (Registration Certificate); lender can repossess the vehicle on sustained default.",
            hiddenChargesToWatch = listOf(
                "Flat-rate quotes disguising nearly double the true reducing APR",
                "High two-wheeler documentation, stamp, and processing charges",
                "Prepayment / foreclosure charges (often 3%–5% + GST, since auto loans are fixed-rate)",
                "Forgetting to file Form 35 + Bank NOC at RTO after final EMI (leaves bank hypothecation stuck on RC!)"
            ),
            keyMechanics = "You are legally free to buy motor insurance outside the dealership. After your last EMI, collect Form 35 and NOC within 30 days (RBI requires timely release of hypothecation docs) and update Parivahan/RTO.",
            oneQuestionToAskBank = "Is the quoted interest rate flat or reducing balance, what is the exact foreclosure penalty, and will you issue Form 35 & NOC promptly after closure?"
        ),
        LoanTypeInfo(
            id = "gold_loan",
            name = "Gold Loan",
            subtitle = "Bullet vs. EMI, LTV/purity, and auction notice timeline",
            category = LoanCategory.ASSET_BACKED,
            riskLevel = LoanRiskLevel.MEDIUM,
            typicalRisk = "Bullet-repayment schemes feel easy monthly but explode at maturity; missed interest payments or sharp gold price drops can trigger auction of family ornaments.",
            typicalRateBand = "8.75% – 22% p.a.",
            whatYouPledge = "Physical gold jewellery (18K–22K; RBI caps Loan-to-Value at 75% of gold's pure metal value—making charges and stones are excluded).",
            hiddenChargesToWatch = listOf(
                "Gold valuation / appraiser assaying fee and safe-custody charges",
                "Step-up interest slabs (e.g. 12% jumps to 24% if you miss quarterly interest servicing)",
                "Renewal charges if you roll over a 6-month or 12-month bullet loan",
                "Auction handling expenses deducted from surplus if jewellery is auctioned"
            ),
            keyMechanics = "Banks are typically much cheaper than NBFC gold lenders (9%–11% vs 16%–24%). Before auctioning pledged gold, RBI mandates fair-practice prior written notice, transparent public auction, and refunding any surplus amount back to you.",
            oneQuestionToAskBank = "Does the interest rate jump into a higher slab if I miss one monthly interest payment, and what exact notice period applies before any auction?"
        ),
        LoanTypeInfo(
            id = "loan_against_fd_mf",
            name = "Loan Against FD / Mutual Funds",
            subtitle = "Lien mechanics & lower spread over deposit yield",
            category = LoanCategory.ASSET_BACKED,
            riskLevel = LoanRiskLevel.LOW,
            typicalRisk = "Lowest-cost borrowing option, though mutual fund pledges carry margin-call risk if equity markets drop sharply (forcing top-up or unit sale).",
            typicalRateBand = "FD Rate + 1%–2% | MF: 9%–11.5%",
            whatYouPledge = "Digital lien marked on your Fixed Deposit (up to 75%–90% LTV) or Mutual Fund units via CAMS/KFintech (50% LTV equity, 75%–80% debt). You keep earning FD interest or MF returns!",
            hiddenChargesToWatch = listOf(
                "Overdraft (OD) annual renewal fee if the credit line stays open beyond 12 months",
                "CAMS / KFintech lien-creation & revocation fee on mutual fund pledges",
                "Premature FD liquidation if interest isn't serviced on time",
                "Margin shortfall calls during stock market crashes on Equity MF loans"
            ),
            keyMechanics = "Taking an Overdraft against FD means you pay interest ONLY on the rupee amount actually withdrawn and for the exact days used—with zero prepayment penalty and zero CIBIL score damage when serviced properly.",
            oneQuestionToAskBank = "Is interest charged only on the daily utilized overdraft balance, and is there zero penalty if I repay early and remove the lien?"
        )
    )

    val creditCardXRayTopics: List<CreditCardXRayTopic> = listOf(
        CreditCardXRayTopic(
            id = "billing_vs_due",
            title = "Billing Cycle vs. Payment Due Date",
            tag = "TIMING BASICS",
            isTrapAlert = false,
            plainSummary = "Your billing cycle is a ~30-day spend window (e.g. 1st to 30th). Your Payment Due Date arrives ~15–20 days after statement generation—giving you up to 45–50 days of interest-free credit ONLY if you pay 100% of the Total Amount Due.",
            realExample = "Swipe ₹10,000 on Day 2 of your cycle -> up to 48 days interest-free. Swipe on Day 29 -> ~19 days interest-free. Both are due on the SAME due date.",
            smartRule = "Set AutoPay to 'Total Amount Due' (never Minimum Due) and keep a calendar reminder 3 days before due date."
        ),
        CreditCardXRayTopic(
            id = "interest_free_loss",
            title = "Interest-Free Period Loss (The ₹100 Trap)",
            tag = "SILENT TRAP",
            isTrapAlert = true,
            plainSummary = "Leaving even ₹100 unpaid past the due date cancels your entire interest-free grace period! Banks charge 36%–48% APR not just on the ₹100, but retroactively from transaction dates AND from Day 1 on every brand-new purchase you swipe next month.",
            realExample = "Bill is ₹20,000 -> You pay ₹19,900 -> Next month you swipe ₹15,000 for groceries. Interest starts ticking on that ₹15,000 from the exact day you swiped it!",
            smartRule = "If you ever miss paying 100%, STOP swiping that card completely until you clear the entire statement balance to ₹0 and reset the grace period."
        ),
        CreditCardXRayTopic(
            id = "mad_trap",
            title = "Minimum Amount Due (MAD) Trap",
            tag = "DEBT SPIRAL",
            isTrapAlert = true,
            plainSummary = "Paying only the Minimum Amount Due (~5% of bill) merely avoids a late fee—it does NOT stop 3%–4% monthly interest (36%–48% APR) + 18% GST on interest from compounding on the remaining 95%.",
            realExample = "On a ₹50,000 bill at 42% APR, paying only 5% MAD each month can stretch repayment beyond 5+ years and cost more in interest than the original purchase!",
            smartRule = "Treat 'Minimum Due' as a red emergency brake—never a payment plan. Use the simulator below to see the exact debt curve."
        ),
        CreditCardXRayTopic(
            id = "nocost_emi",
            title = "No-Cost EMI Real Cost",
            tag = "HIDDEN COST",
            isTrapAlert = true,
            plainSummary = "Under RBI guidelines, true zero-interest EMIs are prohibited on credit cards. Merchants instead give an upfront discount equal to the bank's interest, while your bank STILL charges a processing fee (₹199–₹999 + GST) AND 18% GST every month on the interest component of each EMI!",
            realExample = "A ₹60,000 'No-Cost EMI' for 6 months at 16% p.a. still costs ~₹300 processing fee + ~₹500+ in non-discounted 18% GST on monthly interest, plus you lose cashback/reward points.",
            smartRule = "Always compare 'No-Cost EMI + Processing Fee + 18% GST on interest' against paying full price with instant bank discount."
        ),
        CreditCardXRayTopic(
            id = "forex_markup",
            title = "Forex Markup + 18% GST + DCC Trap",
            tag = "OVERSEAS FEE",
            isTrapAlert = true,
            plainSummary = "Paying in foreign currency (abroad or on international websites/SaaS apps) adds a 3.5% Forex Markup + 18% GST on that markup (~4.13% total). Choosing 'Pay in INR' abroad (Dynamic Currency Conversion) is even worse: 5%–8% worse exchange rate plus DCC markup!",
            realExample = "A $100 software subscription (~₹8,500) on a standard 3.5% markup card quietly costs ~₹351 extra in forex markup + GST.",
            smartRule = "Always select the LOCAL foreign currency at overseas POS machines/websites, and use a 0% forex markup card for international spends."
        ),
        CreditCardXRayTopic(
            id = "bureau_15day",
            title = "15-Day Credit Bureau Reporting Cycle",
            tag = "RBI RULE",
            isTrapAlert = false,
            plainSummary = "Since Jan 2025, RBI mandates banks and NBFCs report your credit card balance, utilization, and payment status to CIBIL, Experian, Equifax, and CRIF every 15 days (fortnightly) instead of once a month.",
            realExample = "High card utilization (>30% of your limit) or an overdue EMI shows up on your credit report within two weeks—and equally, paying down high balances improves your utilization faster.",
            smartRule = "Keep total credit utilization under 30% of your credit limit even mid-cycle if you plan to apply for a home or education loan soon."
        )
    )
}
