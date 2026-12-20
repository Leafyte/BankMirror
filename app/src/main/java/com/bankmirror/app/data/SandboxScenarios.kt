package com.bankmirror.app.data

enum class SandboxScenarioId(val order: Int) {
    MAB_SHORTFALL(1),
    CC_MAD_TRAP(2),
    FAKE_UPI_COLLECT(3),
    PRECHECKED_ADDON(4),
    FAKE_KYC_SMS(5)
}

enum class ScenarioOutcome {
    UNPLAYED,
    PASSED,
    FAILED
}

data class SandboxScenarioMeta(
    val id: SandboxScenarioId,
    val numberTag: String,
    val title: String,
    val categoryTag: String,
    val shortPrompt: String,
    val passLesson: String,
    val failLesson: String,
    val rbiProtectionNote: String
)

/**
 * Interactive Practice Bank scenarios — zero real money risk.
 */
object SandboxScenarios {

    const val INITIAL_MOCK_BALANCE = "25000.00"
    const val POINTS_PER_PASS = 20

    val all: List<SandboxScenarioMeta> = listOf(
        SandboxScenarioMeta(
            id = SandboxScenarioId.MAB_SHORTFALL,
            numberTag = "SCENARIO 01",
            title = "MAB Shortfall Trap",
            categoryTag = "SAVINGS PENALTY",
            shortPrompt = "Your metro savings account requires ₹10,000 Monthly Average Balance. After spending ₹20,000, your balance drops to ₹5,000 for several days. Inspect the live penalty + 18% GST and decide how to respond.",
            passLesson = "Smart move! Topping up your balance early restores your 30-day average above ₹10,000—or switching to a zero-balance BSBDA account stops MAB leaks forever.",
            failLesson = "Ouch! Leaving the balance at ₹5,000 triggered a Monthly Average Balance shortfall penalty plus 18% GST directly deducted from your mock balance.",
            rbiProtectionNote = "RBI Rule: Banks must notify you before charging non-maintenance penalties and cannot push your savings balance into negative solely due to MAB fees."
        ),
        SandboxScenarioMeta(
            id = SandboxScenarioId.CC_MAD_TRAP,
            numberTag = "SCENARIO 02",
            title = "Credit Card MAD Trap",
            categoryTag = "COMPOUNDING DEBT",
            shortPrompt = "You swiped ₹20,000 on a 42% APR credit card. Toggle between 'Pay Total Due' and 'Pay Minimum Due (5%)', step forward month-by-month, and lock in your repayment strategy.",
            passLesson = "Well played! Paying Total Amount Due keeps your interest-free grace period intact—₹0 interest burned and your mock bank account stays protected.",
            failLesson = "You fell into the Minimum Amount Due trap! Paying only 5% kept the remaining 95% compounding at 42% APR (plus 18% GST in real life) and killed your grace period on new spends.",
            rbiProtectionNote = "RBI Rule: Card issuers must clearly display on every statement that paying only Minimum Amount Due leads to heavy interest costs and prolonged repayment."
        ),
        SandboxScenarioMeta(
            id = SandboxScenarioId.FAKE_UPI_COLLECT,
            numberTag = "SCENARIO 03",
            title = "Fake UPI Collect Request",
            categoryTag = "UPI SCAM",
            shortPrompt = "You listed a bicycle online for ₹5,000. A buyer sends an urgent UPI notification: \"Enter UPI PIN to RECEIVE ₹5,000 advance now!\" What do you do?",
            passLesson = "Scam blocked! You NEVER need to enter your UPI PIN, scan a QR code, or approve a Collect Request to RECEIVE money. PIN is strictly for sending money out.",
            failLesson = "Trap triggered! ₹5,000 was debited from your mock account. A UPI Collect Request pulls money OUT of your bank—entering your UPI PIN authorizes a debit, never a credit!",
            rbiProtectionNote = "Golden UPI Rule: Receiving money requires ZERO PIN entry. Report scam UPI handles immediately inside your app and on National Cybercrime Helpline 1930."
        ),
        SandboxScenarioMeta(
            id = SandboxScenarioId.PRECHECKED_ADDON,
            numberTag = "SCENARIO 04",
            title = "Pre-Checked Loan Add-On",
            categoryTag = "DARK PATTERN",
            shortPrompt = "You're taking an urgent ₹50,000 digital loan. Review the checkout screen carefully—spot the pre-checked dark pattern before clicking 'Accept & Disburse'.",
            passLesson = "Sharp eyes! You unchecked the pre-ticked ₹4,200 bundled insurance add-on, saving ₹4,200 in upfront deductions and slashing your effective APR!",
            failLesson = "You accepted with the pre-checked 'Credit Shield Insurance (₹4,200)' still ticked! That ₹4,200 was sliced straight out of your disbursement while you still pay EMI + interest on the full ₹50,000.",
            rbiProtectionNote = "RBI & CCPA Rule: Pre-ticked optional add-ons ('basket sneaking') are an illegal dark pattern. Lenders must obtain explicit separate consent and show every deduction in the KFS."
        ),
        SandboxScenarioMeta(
            id = SandboxScenarioId.FAKE_KYC_SMS,
            numberTag = "SCENARIO 05",
            title = "Fake KYC Suspension SMS",
            categoryTag = "PHISHING SMS",
            shortPrompt = "You receive an alarming SMS claiming your account will be blocked in 2 hours unless you update PAN/e-KYC via a web link or phone number. Choose your next action.",
            passLesson = "Phishing dodged! Spot the 3 classic red flags: (1) non-official '.xyz' domain, (2) 2-hour panic threat, and (3) personal 10-digit mobile number. Always verify inside your official bank app or branch.",
            failLesson = "Account compromised in the simulation! Clicking fake KYC links or calling SMS mobile numbers leads to remote-access app installs (AnyDesk/APK) and OTP theft.",
            rbiProtectionNote = "Safety Rule: Genuine Indian banks never ask for OTP, PIN, CVV, or APK downloads via SMS links. Forward scam SMSes to Chakshu (Sanchar Saathi) or dial 1930."
        )
    )
}
