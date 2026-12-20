package com.bankmirror.app.data

enum class AppLanguage(val code: String, val displayName: String) {
    EN("EN", "English"),
    HI("HI", "हिन्दी"),
    KN("KN", "ಕನ್ನಡ");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

enum class CodeStatus {
    NORMAL,
    RECURRING_MANDATE,
    PENALTY,
    ACTION_NEEDED
}

data class LocalizedText(
    val en: String,
    val hi: String,
    val kn: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> en
        AppLanguage.HI -> hi
        AppLanguage.KN -> kn
    }
}

data class BankCodeEntry(
    val code: String,
    val title: LocalizedText,
    val meaning: LocalizedText,
    val nextStep: LocalizedText,
    val status: CodeStatus,
    val isSilentFee: Boolean,
    val feeCategory: String? = null,
    val priority: Int = 10,
    val patterns: List<String>
)

data class SampleSms(
    val chipLabel: String,
    val smsText: String
)

/**
 * Preloaded on-device Indian banking SMS & passbook code dictionary (21 codes).
 * Covers all 19 core required codes plus dormant & cheque bounce fee codes.
 */
object BankCodeCatalog {

    val sampleChips: List<SampleSms> = listOf(
        SampleSms(
            chipLabel = "ACH-DR",
            smsText = "Alert: Rs. 4,850.00 debited from A/c XX4821 on 18-Dec via ACH-DR/BAJAJFIN/9823110045. Call 9876543210 if unauthorized."
        ),
        SampleSms(
            chipLabel = "MAB-CHG",
            smsText = "INR 590.00 debited from A/c 123456789012 towards MAB-CHG Non Maintenance of Monthly Avg Bal incl GST-ON-CHG."
        ),
        SampleSms(
            chipLabel = "ECS-RTN",
            smsText = "Dear Customer, ECS-RTN charge of Rs. 500.00 + GST Rs. 90.00 levied on A/c XX9912 due to insufficient funds for NACH mandate."
        ),
        SampleSms(
            chipLabel = "LIEN-HOLD",
            smsText = "Notice: LIEN-HOLD of Rs. 15,000.00 marked on your Savings A/c XX3041 ref CKYC/cyber-hold. Avl Bal: Rs. 10,240.00."
        )
    )

    val sampleStatementForRadar: String = """
        02-Oct MAB-CHG Non-Maint Min Bal Shortfall Rs. 500.00 Bal Rs. 7,420.00
        02-Oct GST-ON-CHG 18% GST on MAB Charge Rs. 90.00 Bal Rs. 7,330.00
        07-Oct IMPS/P2A Transfer to Ramesh Kumar Rs. 3,000.00 Bal Rs. 4,330.00
        14-Oct SMS-CHG Quarterly Insta Alert Fee Rs. 17.70 Bal Rs. 4,312.30
        19-Oct ECS-RTN NACH Bounce Penalty Rs. 500.00 Bal Rs. 3,812.30
        24-Oct ATW/ATM-CHG Excess Other Bank ATM Usage Rs. 24.78 Bal Rs. 3,787.52
        29-Oct DEBIT-CARD-AMC Annual Debit Card Fee Rs. 295.00 Bal Rs. 3,492.52
    """.trimIndent()

    val entries: List<BankCodeEntry> = listOf(
        // 1. ECS-RTN (higher priority than generic NACH/ACH)
        BankCodeEntry(
            code = "ECS-RTN",
            title = LocalizedText(
                en = "ECS / NACH Bounce Penalty",
                hi = "ईसीएस / नैच बाउंस जुर्माना",
                kn = "ECS / NACH ಬೌನ್ಸ್ ದಂಡ"
            ),
            meaning = LocalizedText(
                en = "An auto-debit (EMI, SIP, or bill) failed—usually due to low balance—and your bank charged a bounce penalty (often ₹250–₹500 + 18% GST). The lender may charge a separate bounce fee too.",
                hi = "आपका ऑटो-डेबिट (ईएमआई, एसआईपी या बिल) आमतौर पर कम बैलेंस के कारण फेल हो गया और बैंक ने बाउंस चार्ज (अक्सर ₹250–₹500 + 18% जीएसटी) काटा है। लोन कंपनी भी अलग शुल्क ले सकती है।",
                kn = "ಆಟೋ-ಡೆಬಿಟ್ (EMI, SIP ಅಥವಾ ಬಿಲ್) ಕಡಿಮೆ ಬ್ಯಾಲೆನ್ಸ್ ಕಾರಣದಿಂದ ವಿಫಲವಾಗಿದೆ ಮತ್ತು ಬ್ಯಾಂಕ್ ಬೌನ್ಸ್ ದಂಡ (ಸಾಮಾನ್ಯವಾಗಿ ₹250–₹500 + 18% GST) ವಿಧಿಸಿದೆ. ಸಾಲದಾತರೂ ಪ್ರತ್ಯೇಕ ಶುಲ್ಕ ವಿಧಿಸಬಹುದು."
            ),
            nextStep = LocalizedText(
                en = "Pay the overdue EMI manually today to protect your CIBIL score, keep buffer balance before the debit date, and request a one-time fee waiver if it was your first miss.",
                hi = "अपना सिबिल स्कोर बचाने के लिए आज ही बकाया ईएमआई मैन्युअल रूप से भरें, ऑटो-डेबिट तारीख से पहले पर्याप्त बैलेंस रखें और पहली बार होने पर बैंक से शुल्क माफी का अनुरोध करें।",
                kn = "ನಿಮ್ಮ CIBIL ಸ್ಕೋರ್ ರಕ್ಷಿಸಲು ಬಾಕಿ EMI ಅನ್ನು ಇಂದೇ ಪಾವತಿಸಿ, ಡೆಬಿಟ್ ದಿನಾಂಕದ ಮುನ್ನ ಬ್ಯಾಲೆನ್ಸ್ ಇಡಿ, ಮತ್ತು ಮೊದಲ ಬಾರಿಯಾಗಿದ್ದರೆ ಬ್ಯಾಂಕ್‌ನಲ್ಲಿ ದಂಡ ಮನ್ನಾ ಕೇಳಿ."
            ),
            status = CodeStatus.PENALTY,
            isSilentFee = true,
            feeCategory = "Bounce / Return Fee",
            priority = 1,
            patterns = listOf(
                """\bECS[\s/_-]*RTN\b""",
                """\bNACH[\s/_-]*(?:RTN|BOUNCE|FAIL|CHG)\b""",
                """\bACH[\s/_-]*(?:RTN|BOUNCE|RETURN)\b""",
                """\bECS\s+RETURN\b""",
                """\bMANDATE\s+(?:BOUNCE|RETURN)\b"""
            )
        ),

        // 2. ACH-DR
        BankCodeEntry(
            code = "ACH-DR",
            title = LocalizedText(
                en = "Automated Clearing House Debit",
                hi = "ऑटोमेटेड क्लियरिंग हाउस डेबिट (ऑटो-कटौती)",
                kn = "ಆಟೋಮೇಟೆಡ್ ಕ್ಲಿಯರಿಂಗ್ ಹೌಸ್ ಡೆಬಿಟ್"
            ),
            meaning = LocalizedText(
                en = "Automatic money deduction using an active NACH/ECS mandate you previously approved (such as a loan EMI, mutual fund SIP, insurance premium, or OTT/utility mandate).",
                hi = "यह आपके पहले से मंजूर किए गए NACH/ECS मैंडेट के जरिए ऑटोमैटिक पैसा कटना है—जैसे लोन ईएमआई, म्यूचुअल फंड एसआईपी या बीमा प्रीमियम।",
                kn = "ನೀವು ಈ ಹಿಂದೆ ಅನುಮೋದಿಸಿದ NACH/ECS ಮ್ಯಾಂಡೇಟ್ ಮೂಲಕ ಸ್ವಯಂಚಾಲಿತವಾಗಿ ಹಣ ಕಡಿತವಾಗಿದೆ (ಸಾಲದ EMI, SIP ಅಥವಾ ವಿಮಾ ಕಂತು)."
            ),
            nextStep = LocalizedText(
                en = "Verify the merchant/lender name beside ACH-DR. If you no longer want this deduction, cancel the e-NACH mandate in your bank app or netbanking under 'Standing Instructions / NACH'.",
                hi = "ACH-DR के साथ लिखे कंपनी के नाम की जांच करें। यदि आप यह कटौती रोकना चाहते हैं, तो बैंक ऐप या नेटबैंकिंग के 'Standing Instructions / NACH' में जाकर मैंडेट रद्द करें।",
                kn = "ACH-DR ಪಕ್ಕದಲ್ಲಿರುವ ಸಂಸ್ಥೆಯ ಹೆಸರನ್ನು ಪರಿಶೀಲಿಸಿ. ನಿಮಗೆ ಇದು ಬೇಡವಾದರೆ ಬ್ಯಾಂಕ್ ಆ್ಯಪ್‌ನ 'Standing Instructions / NACH' ವಿಭಾಗದಲ್ಲಿ ಮ್ಯಾಂಡೇಟ್ ರದ್ದುಗೊಳಿಸಿ."
            ),
            status = CodeStatus.RECURRING_MANDATE,
            isSilentFee = false,
            priority = 2,
            patterns = listOf(
                """\bACH[\s/_-]*DR\b""",
                """\bACH\s+DEBIT\b""",
                """\bNACH[\s/_-]*DR\b"""
            )
        ),

        // 3. ACH-CR
        BankCodeEntry(
            code = "ACH-CR",
            title = LocalizedText(
                en = "Automated Clearing House Credit",
                hi = "ऑटोमेटेड क्लियरिंग हाउस क्रेडिट (स्वतः जमा)",
                kn = "ಆಟೋಮೇಟೆಡ್ ಕ್ಲಿಯರಿಂಗ್ ಹೌಸ್ ಕ್ರೆಡಿಟ್"
            ),
            meaning = LocalizedText(
                en = "An automated bulk credit deposited into your account—commonly salary, stock dividends, government DBT subsidies, or mutual fund redemptions.",
                hi = "आपके खाते में ऑटोमैटिक तरीके से पैसा जमा हुआ है—आमतौर पर वेतन, शेयर डिविडेंड, सरकारी सब्सिडी (DBT) या म्यूचुअल फंड रिडेम्पशन।",
                kn = "ನಿಮ್ಮ ಖಾತೆಗೆ ಸ್ವಯಂಚಾಲಿತವಾಗಿ ಹಣ ಜಮೆಯಾಗಿದೆ—ಸಾಮಾನ್ಯವಾಗಿ ಸಂಬಳ, ಡಿವಿಡೆಂಡ್, ಸರ್ಕಾರಿ DBT ಸಹಾಯಧನ ಅಥವಾ ಮ್ಯೂಚುಯಲ್ ಫಂಡ್ ಹಣ."
            ),
            nextStep = LocalizedText(
                en = "No action needed. Check the narration if you want to identify which dividend, refund, or benefit was credited.",
                hi = "किसी कार्रवाई की आवश्यकता नहीं है। विवरण देखकर पुष्टि करें कि यह किस डिविडेंड, रिफंड या योजना का पैसा है।",
                kn = "ಯಾವುದೇ ಕ್ರಮ ಅಗತ್ಯವಿಲ್ಲ. ಯಾವ ಡಿವಿಡೆಂಡ್ ಅಥವಾ ರೀಫಂಡ್ ಜಮೆಯಾಗಿದೆ ಎಂದು ತಿಳಿಯಲು ವಿವರವನ್ನು ನೋಡಿ."
            ),
            status = CodeStatus.NORMAL,
            isSilentFee = false,
            priority = 3,
            patterns = listOf(
                """\bACH[\s/_-]*CR\b""",
                """\bACH\s+CREDIT\b""",
                """\bNACH[\s/_-]*CR\b"""
            )
        ),

        // 4. MAB-CHG
        BankCodeEntry(
            code = "MAB-CHG",
            title = LocalizedText(
                en = "Monthly Average Balance Penalty",
                hi = "मासिक औसत बैलेंस (MAB) जुर्माना",
                kn = "ಮಾಸಿಕ ಸರಾಸರಿ ಬ್ಯಾಲೆನ್ಸ್ (MAB) ದಂಡ"
            ),
            meaning = LocalizedText(
                en = "Your account's average daily balance for the month fell below the bank's required minimum (e.g. ₹10,000 in metro branches), so the bank charged a shortfall fee plus 18% GST.",
                hi = "इस महीने आपके खाते का औसत दैनिक बैलेंस बैंक की न्यूनतम सीमा (जैसे मेट्रो में ₹10,000) से कम रहा, इसलिए बैंक ने कमी का जुर्माना और 18% जीएसटी काटा है।",
                kn = "ಈ ತಿಂಗಳು ನಿಮ್ಮ ಖಾತೆಯ ಸರಾಸರಿ ದೈನಂದಿನ ಬ್ಯಾಲೆನ್ಸ್ ಬ್ಯಾಂಕ್ ನಿಗದಿಪಡಿಸಿದ ಕನಿಷ್ಠ ಮಿತಿಗಿಂತ ಕಡಿಮೆಯಾಗಿದೆ, ಆದ್ದರಿಂದ ದಂಡ ಮತ್ತು 18% GST ಕಡಿತವಾಗಿದೆ."
            ),
            nextStep = LocalizedText(
                en = "RBI rules require banks to notify you before penalizing and prohibit turning your balance negative via MAB fees. Ask for a fee reversal or switch to a zero-balance BSBDA account.",
                hi = "आरबीआई नियमों के अनुसार जुर्माने से पहले सूचना देना जरूरी है और MAB शुल्क से खाता माइनस नहीं हो सकता। शुल्क वापसी मांगें या जीरो-बैलेंस (BSBDA) खाते में बदलें।",
                kn = "RBI ನಿಯಮದಂತೆ ದಂಡ ವಿಧಿಸುವ ಮುನ್ನ ಬ್ಯಾಂಕ್ ಸೂಚನೆ ನೀಡಬೇಕು ಮತ್ತು MAB ದಂಡದಿಂದ ಬ್ಯಾಲೆನ್ಸ್ ಮೈನಸ್ ಆಗಬಾರದು. ದಂಡ ಮರುಪಾವತಿ ಕೇಳಿ ಅಥವಾ ಶೂನ್ಯ-ಬ್ಯಾಲೆನ್ಸ್ BSBDA ಖಾತೆಗೆ ಬದಲಾಯಿಸಿ."
            ),
            status = CodeStatus.PENALTY,
            isSilentFee = true,
            feeCategory = "Minimum Balance Penalty",
            priority = 2,
            patterns = listOf(
                """\bMAB[\s/_-]*(?:CHG|FEE|PEN|SHORTFALL)?\b""",
                """\bNON[\s-]*MAINT(?:ENANCE)?[\s-]*MAB\b""",
                """\bMIN(?:IMUM)?\s+BAL(?:ANCE)?\s+(?:CHG|CHARGE|FEE|PENALTY|SHORTFALL)\b"""
            )
        ),

        // 5. AMB-CHG
        BankCodeEntry(
            code = "AMB-CHG",
            title = LocalizedText(
                en = "Average Monthly / Quarterly Balance Fee",
                hi = "औसत मासिक / त्रैमासिक बैलेंस शुल्क",
                kn = "ಸರಾಸರಿ ಮಾಸಿಕ / ತ್ರೈಮಾಸಿಕ ಬ್ಯಾಲೆನ್ಸ್ ಶುಲ್ಕ"
            ),
            meaning = LocalizedText(
                en = "Penalty for falling short of the Average Monthly Balance (AMB) or Quarterly Average Balance (QAB) requirement on your savings account tier.",
                hi = "बचत खाते के लिए आवश्यक औसत मासिक बैलेंस (AMB) या तिमाही औसत बैलेंस (QAB) न रखने पर लगाया गया जुर्माना।",
                kn = "ನಿಮ್ಮ ಉಳಿತಾಯ ಖಾತೆಯ ಸರಾಸರಿ ಮಾಸಿಕ ಬ್ಯಾಲೆನ್ಸ್ (AMB) ಅಥವಾ ತ್ರೈಮಾಸಿಕ ಬ್ಯಾಲೆನ್ಸ್ (QAB) ಕಡಿಮೆಯಾದ ಕಾರಣ ವಿಧಿಸಿದ ದಂಡ."
            ),
            nextStep = LocalizedText(
                en = "Check your account variant's exact AMB limit. If you keep low balances, request a downgrade to a basic savings account so this silent leak stops permanently.",
                hi = "अपने खाते की सही AMB सीमा जांचें। यदि आप कम बैलेंस रखते हैं, तो इस बार-बार कटने वाले शुल्क से बचने के लिए बेसिक सेविंग्स अकाउंट में डाउनग्रेड कराएं।",
                kn = "ನಿಮ್ಮ ಖಾತೆಯ ನಿಖರ AMB ಮಿತಿಯನ್ನು ಪರಿಶೀಲಿಸಿ. ಕಡಿಮೆ ಬ್ಯಾಲೆನ್ಸ್ ಇಡುವವರಾಗಿದ್ದರೆ, ಈ ಶುಲ್ಕವನ್ನು ತಪ್ಪಿಸಲು ಬೇಸಿಕ್ ಉಳಿತಾಯ ಖಾತೆಗೆ ಬದಲಾಯಿಸಿ."
            ),
            status = CodeStatus.PENALTY,
            isSilentFee = true,
            feeCategory = "Minimum Balance Penalty",
            priority = 2,
            patterns = listOf(
                """\bAMB[\s/_-]*(?:CHG|FEE|PEN|SHORTFALL)?\b""",
                """\bQAB[\s/_-]*(?:CHG|FEE|PEN)\b""",
                """\bAVG\s+(?:MONTHLY|QTR|QUARTERLY)\s+BAL\b"""
            )
        ),

        // 6. LIEN-HOLD
        BankCodeEntry(
            code = "LIEN-HOLD",
            title = LocalizedText(
                en = "Lien / Hold Marked on Balance",
                hi = "खाते की राशि पर लियन / होल्ड",
                kn = "ಖಾತೆಯ ಹಣದ ಮೇಲೆ ಲಿಯನ್ / ಹೋಲ್ಡ್"
            ),
            meaning = LocalizedText(
                en = "A specific rupee amount in your account is frozen—you can still see it in your ledger balance, but you cannot withdraw or spend it until the hold is lifted.",
                hi = "आपके खाते की एक तय राशि फ्रीज कर दी गई है—यह कुल बैलेंस में दिखेगी, लेकिन होल्ड हटने तक आप इसे निकाल या खर्च नहीं कर सकते।",
                kn = "ನಿಮ್ಮ ಖಾತೆಯ ನಿರ್ದಿಷ್ಟ ಹಣವನ್ನು ತಾತ್ಕಾಲಿಕವಾಗಿ ತಡೆಹಿಡಿಯಲಾಗಿದೆ—ಹೋಲ್ಡ್ ತೆಗೆಯುವವರೆಗೆ ಆ ಹಣವನ್ನು ಬಳಸಲು ಅಥವಾ ಹಿಂಪಡೆಯಲು ಸಾಧ್ಯವಿಲ್ಲ."
            ),
            nextStep = LocalizedText(
                en = "Check the lien reason immediately in your bank app or branch—common causes are pending e-KYC/CKYC, loan/FD pledge, unpaid charges, or a cyber-crime disputed credit hold.",
                hi = "बैंक ऐप या शाखा में तुरंत होल्ड का कारण पूछें—आम कारण अधूरी e-KYC/CKYC, लोन/FD गिरवी, बकाया शुल्क या साइबर शिकायत से जुड़ा विवादित लेनदेन हो सकते हैं।",
                kn = "ಬ್ಯಾಂಕ್ ಆ್ಯಪ್ ಅಥವಾ ಶಾಖೆಯಲ್ಲಿ ತಕ್ಷಣ ಹೋಲ್ಡ್ ಕಾರಣವನ್ನು ತಿಳಿಯಿರಿ—KYC ಬಾಕಿ, FD/ಸಾಲದ ಅಡಮಾನ, ಅಥವಾ ಸೈಬರ್ ದೂರು ಸಾಮಾನ್ಯ ಕಾರಣಗಳಾಗಿವೆ."
            ),
            status = CodeStatus.ACTION_NEEDED,
            isSilentFee = false,
            priority = 1,
            patterns = listOf(
                """\bLIEN[\s/_-]*HOLD\b""",
                """\bLIEN\s+(?:MARKED|AMOUNT|SET|CREATED)\b""",
                """\bHOLD\s+(?:FUNDS|AMOUNT|BALANCE)\b""",
                """\bLIEN\b"""
            )
        ),

        // 7. ATW/ATM-CHG
        BankCodeEntry(
            code = "ATW/ATM-CHG",
            title = LocalizedText(
                en = "ATM Cash Withdrawal / Excess Usage Fee",
                hi = "एटीएम निकासी / अतिरिक्त उपयोग शुल्क",
                kn = "ATM ನಗದು ಹಿಂಪಡೆಯುವಿಕೆ / ಹೆಚ್ಚುವರಿ ಬಳಕೆ ಶುಲ್ಕ"
            ),
            meaning = LocalizedText(
                en = "You exceeded your monthly free ATM transactions (usually 3 free at other-bank ATMs in metros or 5 at own-bank ATMs), triggering ~₹21 + 18% GST per extra withdrawal or balance enquiry.",
                hi = "आपने महीने के मुफ्त एटीएम ट्रांजैक्शन (आमतौर पर मेट्रो में अन्य बैंक पर 3 या अपने बैंक पर 5) पार कर लिए हैं, इसलिए प्रति अतिरिक्त निकासी या बैलेंस जांच पर लगभग ₹21 + 18% जीएसटी लगा है।",
                kn = "ನಿಮ್ಮ ತಿಂಗಳ ಉಚಿತ ATM ಮಿತಿ (ಮೆಟ್ರೋದಲ್ಲಿ ಇತರ ಬ್ಯಾಂಕ್ 3 ಅಥವಾ ಸ್ವಂತ ಬ್ಯಾಂಕ್ 5) ಮೀರಿದೆ; ಪ್ರತಿ ಹೆಚ್ಚುವರಿ ಬಳಕೆಗೆ ಸುಮಾರು ₹21 + 18% GST ವಿಧಿಸಲಾಗುತ್ತದೆ."
            ),
            nextStep = LocalizedText(
                en = "Check balances on your bank app instead of an ATM (even failed/non-cash balance checks count toward free limits!). Withdraw slightly larger sums fewer times.",
                hi = "एटीएम की बजाय बैंक ऐप पर बैलेंस जांचें (क्योंकि बैलेंस जांच भी मुफ्त सीमा में गिनी जाती है!) और बार-बार छोटी राशि निकालने की बजाय एक साथ जरूरत की राशि निकालें।",
                kn = "ATM ಬದಲು ಬ್ಯಾಂಕ್ ಆ್ಯಪ್‌ನಲ್ಲಿ ಬ್ಯಾಲೆನ್ಸ್ ನೋಡಿ (ಬ್ಯಾಲೆನ್ಸ್ ಪರಿಶೀಲನೆಯೂ ಉಚಿತ ಮಿತಿಗೆ ಸೇರುತ್ತದೆ!) ಮತ್ತು ಕಡಿಮೆ ಬಾರಿ ಅಗತ್ಯ ಹಣವನ್ನು ಒಟ್ಟಿಗೆ ಹಿಂಪಡೆಯಿರಿ."
            ),
            status = CodeStatus.PENALTY,
            isSilentFee = true,
            feeCategory = "ATM Excess Fee",
            priority = 2,
            patterns = listOf(
                """\bATW[\s/_-]*ATM[\s/_-]*CHG\b""",
                """\bATM[\s/_-]*(?:CHG|FEE|TXN\s*CHG|EXCEED|USAGE)\b""",
                """\bATW[\s/_-]*(?:CHG|FEE)\b""",
                """\bNFS\s+(?:ATM\s+)?(?:CHG|FEE)\b""",
                """\bATW\b"""
            )
        ),

        // 8. SMS-CHG
        BankCodeEntry(
            code = "SMS-CHG",
            title = LocalizedText(
                en = "SMS Alert Service Charge",
                hi = "एसएमएस अलर्ट सेवा शुल्क",
                kn = "SMS ಅಲರ್ಟ್ ಸೇವಾ ಶುಲ್ಕ"
            ),
            meaning = LocalizedText(
                en = "Quarterly or monthly fee (often ₹15–₹25 + GST, or per-SMS actuals) charged by your bank for sending transaction alert SMSes.",
                hi = "लेनदेन के एसएमएस अलर्ट भेजने के लिए बैंक द्वारा लिया जाने वाला तिमाही या मासिक शुल्क (अक्सर ₹15–₹25 + जीएसटी या प्रति एसएमएस)।",
                kn = "ವಹಿವಾಟು SMS ಅಲರ್ಟ್‌ಗಳನ್ನು ಕಳುಹಿಸಲು ಬ್ಯಾಂಕ್ ವಿಧಿಸುವ ತ್ರೈಮಾಸಿಕ ಅಥವಾ ಮಾಸಿಕ ಶುಲ್ಕ (ಸಾಮಾನ್ಯವಾಗಿ ₹15–₹25 + GST)."
            ),
            nextStep = LocalizedText(
                en = "RBI states banks should charge SMS alerts on actual usage basis rather than arbitrary flat fees, and email alerts are free. Keep mandatory security SMS active, but disable paid promotional alerts.",
                hi = "आरबीआई के अनुसार बैंक को मनमाना फ्लैट शुल्क नहीं बल्कि वास्तविक उपयोग पर शुल्क लेना चाहिए, और ईमेल अलर्ट मुफ्त होते हैं। सुरक्षा अलर्ट चालू रखें और अनावश्यक पेड अलर्ट बंद करें।",
                kn = "RBI ನಿಯಮದಂತೆ ಬ್ಯಾಂಕ್‌ಗಳು ಬಳಕೆಯ ಆಧಾರದ ಮೇಲೆ ಮಾತ್ರ ಶುಲ್ಕ ವಿಧಿಸಬೇಕು ಮತ್ತು ಇಮೇಲ್ ಅಲರ್ಟ್ ಉಚಿತವಾಗಿರುತ್ತದೆ. ಸುರಕ್ಷತಾ ಅಲರ್ಟ್ ಇರಲಿ, ಅನಗತ್ಯ ಪಾವತಿ ಅಲರ್ಟ್ ನಿಲ್ಲಿಸಿ."
            ),
            status = CodeStatus.PENALTY,
            isSilentFee = true,
            feeCategory = "SMS Alert Fee",
            priority = 2,
            patterns = listOf(
                """\bSMS[\s/_-]*(?:CHG|ALERT|FEE)\b""",
                """\bINSTA[\s-]*ALERT[\s-]*(?:CHG|FEE)\b""",
                """\bALERTS?\s+CHARGES?\b"""
            )
        ),

        // 9. DEBIT-CARD-AMC
        BankCodeEntry(
            code = "DEBIT-CARD-AMC",
            title = LocalizedText(
                en = "Debit Card Annual Maintenance Charge",
                hi = "डेबिट कार्ड वार्षिक रखरखाव शुल्क (AMC)",
                kn = "ಡೆಬಿಟ್ ಕಾರ್ಡ್ ವಾರ್ಷಿಕ ನಿರ್ವಹಣಾ ಶುಲ್ಕ (AMC)"
            ),
            meaning = LocalizedText(
                en = "Yearly renewal/maintenance fee (₹150 to ₹1,000+ plus 18% GST) automatically deducted for keeping a physical debit card active, even if you only use UPI.",
                hi = "फिजिकल डेबिट कार्ड चालू रखने के लिए हर साल कटने वाला शुल्क (₹150 से ₹1,000+ और 18% जीएसटी), भले ही आप केवल यूपीआई इस्तेमाल करते हों।",
                kn = "ನೀವು ಕೇವಲ UPI ಬಳಸುತ್ತಿದ್ದರೂ, ನಿಮ್ಮ ಡೆಬಿಟ್ ಕಾರ್ಡ್ ಸಕ್ರಿಯವಾಗಿರುವ ಕಾರಣ ಪ್ರತಿ ವರ್ಷ ಕಡಿತವಾಗುವ ಶುಲ್ಕ (₹150 ರಿಂದ ₹1,000+ ಮತ್ತು 18% GST)."
            ),
            nextStep = LocalizedText(
                en = "If you rarely swipe your debit card or were auto-upgraded to a costly Platinum card, request a downgrade to a basic RuPay Classic/virtual card or permanently close unused cards.",
                hi = "यदि आप कार्ड बहुत कम इस्तेमाल करते हैं या महंगे प्लैटिनम कार्ड पर अपग्रेड हो गए हैं, तो बेसिक रूपे क्लासिक/वर्चुअल कार्ड में बदलवाएं या अनुपयोगी कार्ड बंद कराएं।",
                kn = "ನೀವು ಕಾರ್ಡ್ ಕಡಿಮೆ ಬಳಸುತ್ತಿದ್ದರೆ ಅಥವಾ ದುಬಾರಿ ಪ್ಲಾಟಿನಂ ಕಾರ್ಡ್ ಹೊಂದಿದ್ದರೆ, ಬೇಸಿಕ್ RuPay/ವರ್ಚುವಲ್ ಕಾರ್ಡ್‌ಗೆ ಬದಲಾಯಿಸಿ ಅಥವಾ ಬೇಡದ ಕಾರ್ಡ್ ಮುಚ್ಚಿ."
            ),
            status = CodeStatus.PENALTY,
            isSilentFee = true,
            feeCategory = "Debit Card AMC",
            priority = 2,
            patterns = listOf(
                """\bDEBIT[\s/_-]*CARD[\s/_-]*AMC\b""",
                """\bDC[\s/_-]*AMC\b""",
                """\bANNUAL\s+(?:DEBIT\s+)?CARD\s+(?:FEE|CHG|MAINT)\b""",
                """\bCARD\s+AMC\b"""
            )
        ),

        // 10. GST-ON-CHG
        BankCodeEntry(
            code = "GST-ON-CHG",
            title = LocalizedText(
                en = "18% GST on Banking Service Charge",
                hi = "बैंक सेवा शुल्क पर 18% जीएसटी",
                kn = "ಬ್ಯಾಂಕ್ ಸೇವಾ ಶುಲ್ಕದ ಮೇಲೆ 18% GST"
            ),
            meaning = LocalizedText(
                en = "18% Goods & Services Tax added on top of another bank fee or penalty (like MAB shortfall, cheque/ECS bounce, debit card AMC, or SMS alerts). It is a clue that a hidden fee was just deducted.",
                hi = "किसी अन्य बैंक शुल्क या जुर्माने (जैसे MAB, बाउंस चार्ज, कार्ड AMC) के ऊपर लगा 18% जीएसटी। यह बताता है कि आपके खाते से अभी कोई बैंक शुल्क कटा है।",
                kn = "ಬೇರೆ ಬ್ಯಾಂಕ್ ಶುಲ್ಕ ಅಥವಾ ದಂಡದ (MAB, ಬೌನ್ಸ್, ಕಾರ್ಡ್ AMC) ಮೇಲೆ ವಿಧಿಸಿದ 18% GST. ನಿಮ್ಮ ಖಾತೆಯಿಂದ ಯಾವುದೋ ಶುಲ್ಕ ಕಡಿತವಾಗಿದೆ ಎಂಬುದಕ್ಕೆ ಇದು ಸೂಚನೆ."
            ),
            nextStep = LocalizedText(
                en = "Look at the transaction directly above or beside this entry to see which base fee triggered this 18% tax. If the base fee is reversed, the GST must also be refunded.",
                hi = "इसके ठीक ऊपर या साथ वाला लेनदेन देखें कि किस मूल शुल्क पर यह 18% टैक्स लगा है। यदि मूल शुल्क वापस होता है, तो जीएसटी भी वापस मिलना चाहिए।",
                kn = "ಈ GST ಯಾವ ಮೂಲ ಶುಲ್ಕದ ಮೇಲೆ ಬಿದ್ದಿದೆ ಎಂದು ಪಕ್ಕದ ವಹಿವಾಟನ್ನು ನೋಡಿ. ಮೂಲ ದಂಡ ಮರುಪಾವತಿಯಾದರೆ GST ಕೂಡ ವಾಪಸ್ ಬರಬೇಕು."
            ),
            status = CodeStatus.PENALTY,
            isSilentFee = true,
            feeCategory = "GST on Bank Fees",
            priority = 6,
            patterns = listOf(
                """\bGST[\s/_-]*ON[\s/_-]*CHG\b""",
                """\b(?:C|S|I)?GST\s+(?:ON\s+)?(?:CHG|CHARGES?|FEE|MAB|PENALTY)\b""",
                """\bGST\s+RS\.?\s*\d+"""
            )
        ),

        // 11. DORMANT-CHG (bonus for Silent Fee Radar completeness)
        BankCodeEntry(
            code = "DORMANT-CHG",
            title = LocalizedText(
                en = "Dormant / Inoperative Account Notice or Charge",
                hi = "निष्क्रिय (डॉर्मेंट) खाता शुल्क / चेतावनी",
                kn = "ನಿಷ್ಕ್ರಿಯ (ಡಾರ್ಮಂಟ್) ಖಾತೆ ಶುಲ್ಕ / ಸೂಚನೆ"
            ),
            meaning = LocalizedText(
                en = "An account with no customer-initiated transactions for 2+ years becomes inoperative/dormant. Importantly, RBI prohibits banks from charging penal fees merely for non-operation or reactivation!",
                hi = "2 वर्ष से अधिक समय तक कोई लेनदेन न होने पर खाता निष्क्रिय (डॉर्मेंट) हो जाता है। ध्यान दें: आरबीआई नियमों के अनुसार निष्क्रिय खाते या उसे दोबारा चालू करने पर बैंक जुर्माना नहीं लगा सकते!",
                kn = "2 ವರ್ಷಕ್ಕೂ ಹೆಚ್ಚು ಕಾಲ ವಹಿವಾಟು ಇಲ್ಲದ ಖಾತೆ ನಿಷ್ಕ್ರಿಯ (ಡಾರ್ಮಂಟ್) ಆಗುತ್ತದೆ. RBI ನಿಯಮದಂತೆ ನಿಷ್ಕ್ರಿಯತೆಗೆ ಅಥವಾ ಮರು-ಸಕ್ರಿಯಗೊಳಿಸಲು ಬ್ಯಾಂಕ್ ದಂಡ ವಿಧಿಸುವಂತಿಲ್ಲ!"
            ),
            nextStep = LocalizedText(
                en = "If a dormant penalty was deducted, cite RBI's Inoperative Accounts circular and demand a full refund. Submit fresh KYC to reactivate the account for free.",
                hi = "यदि डॉर्मेंट शुल्क काटा गया है, तो आरबीआई के निष्क्रिय खाता नियम का हवाला देकर पूरा रिफंड मांगें और मुफ्त में केवाईसी जमा करके खाता सक्रिय कराएं।",
                kn = "ಡಾರ್ಮಂಟ್ ದಂಡ ಕಡಿತವಾಗಿದ್ದರೆ RBI ನಿಯಮವನ್ನು ಉಲ್ಲೇಖಿಸಿ ಪೂರ್ಣ ಮರುಪಾವತಿ ಕೇಳಿ ಮತ್ತು ಉಚಿತವಾಗಿ KYC ನೀಡಿ ಖಾತೆ ಸಕ್ರಿಯಗೊಳಿಸಿ."
            ),
            status = CodeStatus.ACTION_NEEDED,
            isSilentFee = true,
            feeCategory = "Dormant Account Fee",
            priority = 2,
            patterns = listOf(
                """\bDORMANT[\s/_-]*(?:CHG|FEE|ACCT|ACCOUNT)?\b""",
                """\bINOPERATIVE[\s/_-]*(?:CHG|FEE|ACCT|ACCOUNT)?\b"""
            )
        ),

        // 12. CHQ-RTN (bonus bounce fee)
        BankCodeEntry(
            code = "CHQ-RTN",
            title = LocalizedText(
                en = "Cheque Return / Bounce Charge",
                hi = "चेक बाउंस / रिटर्न शुल्क",
                kn = "ಚೆಕ್ ಬೌನ್ಸ್ / ರಿಟರ್ನ್ ಶುಲ್ಕ"
            ),
            meaning = LocalizedText(
                en = "A cheque issued or deposited bounced due to insufficient funds, signature mismatch, or date error, triggering a return charge of ₹150–₹750 + GST.",
                hi = "कम बैलेंस, हस्ताक्षर न मिलने या तारीख की गलती से चेक बाउंस हो गया है, जिस पर ₹150–₹750 + जीएसटी का शुल्क लगा है।",
                kn = "ಕಡಿಮೆ ಬ್ಯಾಲೆನ್ಸ್, ಸಹಿ ಹೊಂದಿಕೆಯಾಗದಿರುವುದು ಅಥವಾ ದಿನಾಂಕದ ತಪ್ಪಿನಿಂದ ಚೆಕ್ ಬೌನ್ಸ್ ಆಗಿದ್ದು ₹150–₹750 + GST ದಂಡ ವಿಧಿಸಲಾಗಿದೆ."
            ),
            nextStep = LocalizedText(
                en = "Settle the cheque amount immediately to avoid legal notice under Section 138 of the Negotiable Instruments Act, and check the exact return memo reason.",
                hi = "कानूनी नोटिस (धारा 138) से बचने के लिए भुगतान तुरंत निपटाएं और बैंक से चेक रिटर्न मेमो का सही कारण जांचें।",
                kn = "ಕಾನೂನು ನೋಟಿಸ್ (ಸೆಕ್ಷನ್ 138) ತಪ್ಪಿಸಲು ಹಣವನ್ನು ತಕ್ಷಣ ಪಾವತಿಸಿ ಮತ್ತು ಚೆಕ್ ರಿಟರ್ನ್ ಮೆಮೊ ಕಾರಣವನ್ನು ಪರಿಶೀಲಿಸಿ."
            ),
            status = CodeStatus.PENALTY,
            isSilentFee = true,
            feeCategory = "Bounce / Return Fee",
            priority = 2,
            patterns = listOf(
                """\bCHQ[\s/_-]*(?:RTN|RET|BOUNCE)\b""",
                """\bCHEQUE[\s/_-]*(?:RETURN|BOUNCE)\b"""
            )
        ),

        // 13. NACH
        BankCodeEntry(
            code = "NACH",
            title = LocalizedText(
                en = "National Automated Clearing House Mandate",
                hi = "नैच (NACH) ऑटो-भुगतान मैंडेट",
                kn = "NACH ಸ್ವಯಂಚಾಲಿತ ಪಾವತಿ ಮ್ಯಾಂಡೇಟ್"
            ),
            meaning = LocalizedText(
                en = "NPCI's central recurring payment rail used across India for automated loan EMIs, SIPs, insurance renewals, and bulk payouts.",
                hi = "एनपीसीआई (NPCI) की केंद्रीय ऑटो-पेमेंट प्रणाली, जिसका उपयोग लोन ईएमआई, एसआईपी और बीमा किस्तों के नियमित भुगतान के लिए होता है।",
                kn = "ಸಾಲದ EMI, SIP ಮತ್ತು ವಿಮಾ ಪಾವತಿಗಳಿಗಾಗಿ ಭಾರತದಾದ್ಯಂತ ಬಳಸುವ NPCI ಸ್ವಯಂಚಾಲಿತ ಪಾವತಿ ವ್ಯವಸ್ಥೆ."
            ),
            nextStep = LocalizedText(
                en = "Check whether this is a new mandate registration or a scheduled debit. Keep funds ready 1 day before the due date to avoid bounce charges.",
                hi = "जांचें कि यह नया मैंडेट पंजीकरण है या नियमित कटौती। बाउंस जुर्माने से बचने के लिए तय तारीख से एक दिन पहले खाते में पैसे रखें।",
                kn = "ಇದು ಹೊಸ ಮ್ಯಾಂಡೇಟ್ ನೋಂದಣಿಯೇ ಅಥವಾ ನಿಯಮಿತ ಕಡಿತವೇ ಪರಿಶೀಲಿಸಿ. ಬೌನ್ಸ್ ದಂಡ ತಪ್ಪಿಸಲು ಒಂದು ದಿನ ಮುಂಚಿತವಾಗಿ ಬ್ಯಾಲೆನ್ಸ್ ಇಡಿ."
            ),
            status = CodeStatus.RECURRING_MANDATE,
            isSilentFee = false,
            priority = 7,
            patterns = listOf("""\bNACH\b""")
        ),

        // 14. AUTOPAY
        BankCodeEntry(
            code = "AUTOPAY",
            title = LocalizedText(
                en = "UPI / Card AutoPay Mandate",
                hi = "यूपीआई / कार्ड ऑटोपे (AutoPay) मैंडेट",
                kn = "UPI / ಕಾರ್ಡ್ ಆಟೋಪೇ ಮ್ಯಾಂಡೇಟ್"
            ),
            meaning = LocalizedText(
                en = "A recurring subscription or bill mandate (OTT apps, mobile postpaid, SIP, insurance, or digital trial) set to auto-deduct from your UPI or card.",
                hi = "एक नियमित सब्सक्रिप्शन या बिल मैंडेट (ओटीटी, मोबाइल बिल, एसआईपी या फ्री-ट्रायल के बाद) जो आपके यूपीआई या कार्ड से अपने आप पैसे काटता है।",
                kn = "ನಿಮ್ಮ UPI ಅಥವಾ ಕಾರ್ಡ್‌ನಿಂದ ಸ್ವಯಂಚಾಲಿತವಾಗಿ ಹಣ ಕಡಿತಗೊಳಿಸುವ ನಿಯಮಿತ ಚಂದಾದಾರಿಕೆ (OTT, ಬಿಲ್, SIP ಅಥವಾ ಟ್ರಯಲ್)."
            ),
            nextStep = LocalizedText(
                en = "Watch out for forgotten ₹1/₹2 trial mandates that jump to ₹499+ on renewal! Open your UPI app -> AutoPay/Mandates and revoke any subscription you don't use.",
                hi = "₹1/₹2 के ट्रायल मैंडेट से सावधान रहें जो बाद में ₹499+ काटते हैं! अपने यूपीआई ऐप के 'AutoPay / Mandates' में जाकर अनचाहे सब्सक्रिप्शन तुरंत बंद करें।",
                kn = "₹1/₹2 ಟ್ರಯಲ್ ಮ್ಯಾಂಡೇಟ್‌ಗಳು ನಂತರ ₹499+ ಕಡಿತಗೊಳಿಸಬಹುದು! ನಿಮ್ಮ UPI ಆ್ಯಪ್‌ನ 'AutoPay' ವಿಭಾಗದಲ್ಲಿ ಬಳಸದ ಚಂದಾದಾರಿಕೆಗಳನ್ನು ರದ್ದುಗೊಳಿಸಿ."
            ),
            status = CodeStatus.RECURRING_MANDATE,
            isSilentFee = false,
            priority = 3,
            patterns = listOf(
                """\bAUTO[\s-]*PAY\b""",
                """\bUPI[\s-]*MANDATE\b""",
                """\bSI[\s/_-]*DEBIT\b"""
            )
        ),

        // 15. CKYC
        BankCodeEntry(
            code = "CKYC",
            title = LocalizedText(
                en = "Central KYC Registry Update / Notice",
                hi = "सेंट्रल केवाईसी (CKYC) अपडेट / सूचना",
                kn = "ಸೆಂಟ್ರಲ್ KYC (CKYC) ನವೀಕರಣ / ಸೂಚನೆ"
            ),
            meaning = LocalizedText(
                en = "Relates to your 14-digit Central Know Your Customer record shared across Indian banks, mutual funds, and insurers. Periodic Re-KYC is mandatory under RBI norms.",
                hi = "यह आपके 14-अंकों के सेंट्रल केवाईसी रिकॉर्ड से जुड़ा है जिसे बैंक, म्यूचुअल फंड और बीमा कंपनियां उपयोग करती हैं। आरबीआई नियमों के तहत समय-समय पर री-केवाईसी जरूरी है।",
                kn = "ಬ್ಯಾಂಕ್, ಮ್ಯೂಚುಯಲ್ ಫಂಡ್ ಮತ್ತು ವಿಮೆಗಳಿಗೆ ಬಳಸುವ ನಿಮ್ಮ 14-ಅಂಕಿಯ ಸೆಂಟ್ರಲ್ KYC ದಾಖಲೆ. RBI ನಿಯಮದಂತೆ ನಿಯಮಿತ Re-KYC ಕಡ್ಡಾಯ."
            ),
            nextStep = LocalizedText(
                en = "NEVER click random SMS links claiming KYC suspension! If Re-KYC is due, complete it ONLY inside your official bank mobile app, netbanking, or home branch.",
                hi = "केवाईसी बंद होने वाले किसी भी अनजान एसएमएस लिंक पर कभी क्लिक न करें! री-केवाईसी केवल आधिकारिक बैंक ऐप, नेटबैंकिंग या शाखा में ही कराएं।",
                kn = "KYC ಸ್ಥಗಿತಗೊಳಿಸುವ ಅಪರಿಚಿತ SMS ಲಿಂಕ್‌ಗಳನ್ನು ಎಂದಿಗೂ ಕ್ಲಿಕ್ ಮಾಡಬೇಡಿ! ಅಧಿಕೃತ ಬ್ಯಾಂಕ್ ಆ್ಯಪ್ ಅಥವಾ ಶಾಖೆಯಲ್ಲಿ ಮಾತ್ರ Re-KYC ಪೂರ್ಣಗೊಳಿಸಿ."
            ),
            status = CodeStatus.ACTION_NEEDED,
            isSilentFee = false,
            priority = 4,
            patterns = listOf(
                """\bCKYC\b""",
                """\bRE[\s-]*KYC\b""",
                """\bKYC\s+(?:UPDATE|PENDING|DUE|HOLD|SUSPEND)\b"""
            )
        ),

        // 16. UPI-REV
        BankCodeEntry(
            code = "UPI-REV",
            title = LocalizedText(
                en = "UPI Transaction Reversal / Refund",
                hi = "यूपीआई लेनदेन वापसी (रिवर्सल)",
                kn = "UPI ವಹಿವಾಟು ಮರುಪಾವತಿ (ರಿವರ್ಸಲ್)"
            ),
            meaning = LocalizedText(
                en = "Money debited during a failed or timed-out UPI transfer has been automatically reversed back into your bank account.",
                hi = "फेल या टाइम-आउट हुए यूपीआई भुगतान के दौरान कटा हुआ पैसा आपके बैंक खाते में अपने आप वापस आ गया है।",
                kn = "ವಿಫಲವಾದ ಅಥವಾ ಟೈಮ್-ಔಟ್ ಆದ UPI ವಹಿವಾಟಿನಲ್ಲಿ ಕಡಿತವಾದ ಹಣವು ನಿಮ್ಮ ಬ್ಯಾಂಕ್ ಖಾತೆಗೆ ಸ್ವಯಂಚಾಲಿತವಾಗಿ ವಾಪಸ್ ಜಮೆಯಾಗಿದೆ."
            ),
            nextStep = LocalizedText(
                en = "Confirm the refunded amount matches the failed debit. Under RBI TAT rules, failed UPI debits not reversed within T+1 working day earn ₹100/day compensation from the bank.",
                hi = "पुष्टि करें कि वापस आई राशि फेल हुए भुगतान के बराबर है। आरबीआई नियम के अनुसार T+1 कार्यदिवस में रिफंड न आने पर बैंक को ₹100 प्रतिदिन मुआवजा देना होता है।",
                kn = "ವಾಪಸ್ ಬಂದ ಮೊತ್ತವನ್ನು ಪರಿಶೀಲಿಸಿ. RBI ನಿಯಮದಂತೆ T+1 ಕೆಲಸದ ದಿನದೊಳಗೆ ಮರುಪಾವತಿ ಆಗದಿದ್ದರೆ ಬ್ಯಾಂಕ್ ದಿನಕ್ಕೆ ₹100 ಪರಿಹಾರ ನೀಡಬೇಕು."
            ),
            status = CodeStatus.NORMAL,
            isSilentFee = false,
            priority = 3,
            patterns = listOf(
                """\bUPI[\s/_-]*REV(?:ERSAL)?\b""",
                """\bUPI\s+REFUND\b""",
                """\bREV[\s/_-]*UPI\b"""
            )
        ),

        // 17. IMPS/P2A
        BankCodeEntry(
            code = "IMPS/P2A",
            title = LocalizedText(
                en = "IMPS Transfer (Person to Account)",
                hi = "आईएमपीएस ट्रांसफर (खाते में तुरंत भुगतान)",
                kn = "IMPS ವರ್ಗಾವಣೆ (ಖಾತೆಗೆ ತಕ್ಷಣದ ಪಾವತಿ)"
            ),
            meaning = LocalizedText(
                en = "Instant 24x7 interbank transfer sent directly using an account number and IFSC code (Person-to-Account). Note: some banks charge ₹2–₹15 + GST on higher IMPS slabs.",
                hi = "खाता संख्या और IFSC कोड के जरिए 24x7 तुरंत किया गया बैंक ट्रांसफर। ध्यान दें: कुछ बैंक बड़ी IMPS राशि पर ₹2–₹15 + जीएसटी शुल्क लेते हैं।",
                kn = "ಖಾತೆ ಸಂಖ್ಯೆ ಮತ್ತು IFSC ಕೋಡ್ ಬಳಸಿ 24x7 ತಕ್ಷಣ ಮಾಡಿದ ಬ್ಯಾಂಕ್ ವರ್ಗಾವಣೆ. ಕೆಲವು ಬ್ಯಾಂಕ್‌ಗಳು ಹೆಚ್ಚಿನ ಮೊತ್ತಕ್ಕೆ ₹2–₹15 + GST ವಿಧಿಸುತ್ತವೆ."
            ),
            nextStep = LocalizedText(
                en = "Normal transfer if you initiated it. For non-urgent transfers, online NEFT is free across all banks under RBI guidelines.",
                hi = "यदि आपने यह भेजा है तो सामान्य है। गैर-जरूरी ट्रांसफर के लिए ऑनलाइन NEFT सभी बैंकों में मुफ्त है।",
                kn = "ನೀವೇ ಕಳುಹಿಸಿದ್ದರೆ ಇದು ಸಾಮಾನ್ಯ ವಹಿವಾಟು. ತುರ್ತು ಇಲ್ಲದಿದ್ದರೆ ಎಲ್ಲಾ ಬ್ಯಾಂಕ್‌ಗಳಲ್ಲಿ ಆನ್‌ಲೈನ್ NEFT ಉಚಿತವಾಗಿರುತ್ತದೆ."
            ),
            status = CodeStatus.NORMAL,
            isSilentFee = false,
            priority = 4,
            patterns = listOf(
                """\bIMPS[\s/_-]*P2A\b""",
                """\bIMPS/P2A\b"""
            )
        ),

        // 18. IMPS/P2P
        BankCodeEntry(
            code = "IMPS/P2P",
            title = LocalizedText(
                en = "IMPS Transfer (Person to Person / MMID)",
                hi = "आईएमपीएस ट्रांसफर (मोबाइल नंबर / MMID)",
                kn = "IMPS ವರ್ಗಾವಣೆ (ಮೊಬೈಲ್ ಸಂಖ್ಯೆ / MMID)"
            ),
            meaning = LocalizedText(
                en = "Instant 24x7 bank transfer sent using a mobile number and MMID (Mobile Money Identifier) instead of account number + IFSC.",
                hi = "खाता संख्या और IFSC के बजाय मोबाइल नंबर और MMID के माध्यम से किया गया 24x7 तुरंत बैंक ट्रांसफर।",
                kn = "ಖಾತೆ ಸಂಖ್ಯೆ ಮತ್ತು IFSC ಬದಲು ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ಮತ್ತು MMID ಬಳಸಿ ಮಾಡಿದ 24x7 ತಕ್ಷಣದ ಬ್ಯಾಂಕ್ ವರ್ಗಾವಣೆ."
            ),
            nextStep = LocalizedText(
                en = "Verify the recipient and reference number (RRN). Report immediately via your bank's fraud helpline / 1930 if you did not authorize it.",
                hi = "प्राप्तकर्ता और रेफरेंस नंबर (RRN) की जांच करें। यदि आपने यह लेनदेन नहीं किया है तो तुरंत बैंक हेल्पलाइन या 1930 पर शिकायत करें।",
                kn = "ಪಡೆದವರ ವಿವರ ಮತ್ತು RRN ಪರಿಶೀಲಿಸಿ. ನೀವೇ ಮಾಡಿಲ್ಲದಿದ್ದರೆ ತಕ್ಷಣ ಬ್ಯಾಂಕ್ ಅಥವಾ 1930 ಸೈಬರ್ ಸಹಾಯವಾಣಿಗೆ ದೂರು ನೀಡಿ."
            ),
            status = CodeStatus.NORMAL,
            isSilentFee = false,
            priority = 4,
            patterns = listOf(
                """\bIMPS[\s/_-]*P2P\b""",
                """\bIMPS/P2P\b""",
                """\bIMPS\b"""
            )
        ),

        // 19. NEFT
        BankCodeEntry(
            code = "NEFT",
            title = LocalizedText(
                en = "National Electronic Funds Transfer",
                hi = "एनईएफटी (NEFT) इलेक्ट्रॉनिक फंड ट्रांसफर",
                kn = "NEFT ಎಲೆಕ್ಟ್ರಾನಿಕ್ ಹಣ ವರ್ಗಾವಣೆ"
            ),
            meaning = LocalizedText(
                en = "RBI-operated 24x7 bank-to-bank transfer settled in half-hourly batches. Online NEFT from savings accounts has ZERO fees mandated by RBI.",
                hi = "आरबीआई द्वारा संचालित 24x7 बैंक ट्रांसफर जो हर आधे घंटे के बैच में सेटल होता है। बचत खाते से ऑनलाइन NEFT पर कोई शुल्क नहीं लगता।",
                kn = "RBI ನಡೆಸುವ 24x7 ಬ್ಯಾಂಕ್ ವರ್ಗಾವಣೆ, ಪ್ರತಿ ಅರ್ಧ ಗಂಟೆಗೊಮ್ಮೆ ಸೆಟಲ್ ಆಗುತ್ತದೆ. ಉಳಿತಾಯ ಖಾತೆಯಿಂದ ಆನ್‌ಲೈನ್ NEFT ಸಂಪೂರ್ಣ ಉಚಿತ."
            ),
            nextStep = LocalizedText(
                en = "Keep the 16-character UTR number safe if the receiver hasn't seen the credit within 2 hours.",
                hi = "यदि प्राप्तकर्ता को 2 घंटे में पैसा नहीं दिखता है, तो ट्रैकिंग के लिए 16-अंकों का UTR नंबर सुरक्षित रखें।",
                kn = "2 ಗಂಟೆಯೊಳಗೆ ಹಣ ತಲುಪದಿದ್ದರೆ ಟ್ರ್ಯಾಕ್ ಮಾಡಲು 16-ಅಕ್ಷರಗಳ UTR ಸಂಖ್ಯೆಯನ್ನು ಸುರಕ್ಷಿತವಾಗಿಡಿ."
            ),
            status = CodeStatus.NORMAL,
            isSilentFee = false,
            priority = 5,
            patterns = listOf("""\bNEFT\b""")
        ),

        // 20. RTGS
        BankCodeEntry(
            code = "RTGS",
            title = LocalizedText(
                en = "Real-Time Gross Settlement (₹2 Lakh+)",
                hi = "आरटीजीएस (RTGS) हाई-वैल्यू तुरंत ट्रांसफर",
                kn = "RTGS (₹2 ಲಕ್ಷ+ ತಕ್ಷಣದ ವರ್ಗಾವಣೆ)"
            ),
            meaning = LocalizedText(
                en = "Instant, individual settlement transfer for high-value payments of ₹2,00,000 and above, operated 24x7 by RBI with zero online charges.",
                hi = "₹2,00,000 या उससे अधिक की बड़ी रकम का तुरंत सीधा ट्रांसफर। यह आरबीआई द्वारा 24x7 संचालित है और ऑनलाइन करने पर मुफ्त है।",
                kn = "₹2,00,000 ಮತ್ತು ಅದಕ್ಕಿಂತ ಹೆಚ್ಚಿನ ಮೊತ್ತದ ತಕ್ಷಣದ ವರ್ಗಾವಣೆ. RBI ಇದನ್ನು 24x7 ನಡೆಸುತ್ತದೆ ಮತ್ತು ಆನ್‌ಲೈನ್‌ನಲ್ಲಿ ಉಚಿತ."
            ),
            nextStep = LocalizedText(
                en = "Double-check the UTR and beneficiary account for large transfers; RTGS transactions settle immediately and cannot be recalled once credited.",
                hi = "बड़ी राशि के लिए UTR और लाभार्थी खाता जरूर जांचें; RTGS तुरंत सेटल होता है और जमा होने के बाद वापस नहीं बुलाया जा सकता।",
                kn = "ದೊಡ್ಡ ಮೊತ್ತವಾದ್ದರಿಂದ UTR ಮತ್ತು ಖಾತೆ ವಿವರ ಪರಿಶೀಲಿಸಿ; RTGS ತಕ್ಷಣ ಸೆಟಲ್ ಆಗುತ್ತದೆ ಮತ್ತು ಒಮ್ಮೆ ಜಮೆಯಾದರೆ ರದ್ದು ಮಾಡಲಾಗದು."
            ),
            status = CodeStatus.NORMAL,
            isSilentFee = false,
            priority = 5,
            patterns = listOf("""\bRTGS\b""")
        ),

        // 21. POS
        BankCodeEntry(
            code = "POS",
            title = LocalizedText(
                en = "Point of Sale Card Purchase",
                hi = "पॉइंट ऑफ सेल (POS) कार्ड भुगतान",
                kn = "ಪಾಯಿಂಟ್ ಆಫ್ ಸೇಲ್ (POS) ಕಾರ್ಡ್ ಪಾವತಿ"
            ),
            meaning = LocalizedText(
                en = "A debit or credit card purchase made by swiping, dipping, tapping at a shop card machine, or paying at an online checkout.",
                hi = "किसी दुकान की कार्ड मशीन (स्वाइप/टैप) या ऑनलाइन शॉपिंग पर डेबिट या क्रेडिट कार्ड से किया गया भुगतान।",
                kn = "ಅಂಗಡಿಯ ಕಾರ್ಡ್ ಮಷೀನ್ (ಸ್ವೈಪ್/ಟ್ಯಾಪ್) ಅಥವಾ ಆನ್‌ಲೈನ್‌ನಲ್ಲಿ ಡೆಬಿಟ್/ಕ್ರೆಡಿಟ್ ಕಾರ್ಡ್ ಮೂಲಕ ಮಾಡಿದ ಖರೀದಿ."
            ),
            nextStep = LocalizedText(
                en = "Match the merchant name and amount. If unrecognized, temporarily block your card in the bank app within seconds and raise a dispute within 3 days for RBI zero-liability protection.",
                hi = "दुकान के नाम और राशि का मिलान करें। अनजान लेनदेन होने पर बैंक ऐप में कार्ड तुरंत ब्लॉक करें और आरबीआई जीरो-लायबिलिटी सुरक्षा के लिए 3 दिनों के भीतर शिकायत दर्ज करें।",
                kn = "ಅಂಗಡಿಯ ಹೆಸರು ಮತ್ತು ಮೊತ್ತ ಪರಿಶೀಲಿಸಿ. ಗುರುತಿಸದ ವಹಿವಾಟಾಗಿದ್ದರೆ ಆ್ಯಪ್‌ನಲ್ಲಿ ಕಾರ್ಡ್ ಬ್ಲಾಕ್ ಮಾಡಿ ಮತ್ತು RBI ಶೂನ್ಯ-ಹೊಣೆಗಾರಿಕೆ ರಕ್ಷಣೆಗಾಗಿ 3 ದಿನದೊಳಗೆ ದೂರು ನೀಡಿ."
            ),
            status = CodeStatus.NORMAL,
            isSilentFee = false,
            priority = 8,
            patterns = listOf(
                """\bPOS[\s/_-]*(?:PUR|TXN|DEBIT|ECOM)?\b""",
                """\bPOINT\s+OF\s+SALE\b"""
            )
        )
    )
}
