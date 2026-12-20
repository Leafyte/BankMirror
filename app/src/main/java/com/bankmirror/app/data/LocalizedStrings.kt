package com.bankmirror.app.data

/**
 * Instant multilingual UI strings for EN | HI | KN toggle.
 */
object LocalizedStrings {

    fun onDeviceBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "ON-DEVICE"
        AppLanguage.HI -> "ऑन-डिवाइस"
        AppLanguage.KN -> "ಆನ್-ಡಿವೈಸ್"
    }

    fun navHome(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Home"
        AppLanguage.HI -> "होम"
        AppLanguage.KN -> "ಮುಖಪುಟ"
    }

    fun navTranslate(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Translate"
        AppLanguage.HI -> "अनुवाद"
        AppLanguage.KN -> "ಅನುವಾದ"
    }

    fun navAudit(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Audit"
        AppLanguage.HI -> "ऑडिट"
        AppLanguage.KN -> "ಆಡಿಟ್"
    }

    fun navSandbox(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Sandbox"
        AppLanguage.HI -> "अभ्यास"
        AppLanguage.KN -> "ಅಭ್ಯಾಸ"
    }

    fun homeHeroHeadline(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "See what your bank is really charging you, before you pay."
        AppLanguage.HI -> "भुगतान करने से पहले जानें कि आपका बैंक वास्तव में आपसे क्या शुल्क ले रहा है।"
        AppLanguage.KN -> "ನೀವು ಪಾವತಿಸುವ ಮುನ್ನವೇ ನಿಮ್ಮ ಬ್ಯಾಂಕ್ ನಿಜವಾಗಿ ಏನು ಶುಲ್ಕ ವಿಧಿಸುತ್ತಿದೆ ಎಂಬುದನ್ನು ನೋಡಿ."
    }

    fun homeHeroSubcopy(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "100% offline on your phone. Zero SMS permissions. Zero server uploads."
        AppLanguage.HI -> "आपके फोन पर 100% ऑफलाइन। कोई SMS अनुमति नहीं। कोई सर्वर अपलोड नहीं।"
        AppLanguage.KN -> "ನಿಮ್ಮ ಫೋನ್‌ನಲ್ಲಿ 100% ಆಫ್‌ಲೈನ್. SMS ಅನುಮತಿ ಇಲ್ಲ. ಸರ್ವರ್ ಅಪ್‌ಲೋಡ್ ಇಲ್ಲ."
    }

    fun quickPasteTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Paste Bank SMS"
        AppLanguage.HI -> "बैंक SMS पेस्ट करें"
        AppLanguage.KN -> "ಬ್ಯಾಂಕ್ SMS ಪೇಸ್ಟ್ ಮಾಡಿ"
    }

    fun quickPastePlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Paste any cryptic bank SMS (e.g. ACH-DR, MAB-CHG, ECS-RTN)..."
        AppLanguage.HI -> "कोई भी बैंक SMS यहाँ पेस्ट करें (जैसे ACH-DR, MAB-CHG, ECS-RTN)..."
        AppLanguage.KN -> "ಯಾವುದೇ ಬ್ಯಾಂಕ್ SMS ಇಲ್ಲಿ ಪೇಸ್ಟ್ ಮಾಡಿ (ಉದಾ: ACH-DR, MAB-CHG, ECS-RTN)..."
    }

    fun decodeNowButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Decode Now"
        AppLanguage.HI -> "अभी डिकोड करें"
        AppLanguage.KN -> "ಈಗಲೇ ಡಿಕೋಡ್ ಮಾಡಿ"
    }

    fun pillarTranslatorTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "The Translator"
        AppLanguage.HI -> "द ट्रांसलेटर (SMS डिकोडर)"
        AppLanguage.KN -> "ದಿ ಟ್ರಾನ್ಸ್‌ಲೇಟರ್ (SMS ಡಿಕೋಡರ್)"
    }

    fun pillarTranslatorDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Decode cryptic SMS/passbook codes, scrub PII locally, and scan statements for silent fee leaks."
        AppLanguage.HI -> "बैंक SMS/पासबुक कोड को सरल भाषा में समझें और छुपे हुए शुल्कों का पता लगाएं।"
        AppLanguage.KN -> "ಬ್ಯಾಂಕ್ SMS/ಪಾಸ್‌ಬುಕ್ ಕೋಡ್‌ಗಳನ್ನು ಸರಳವಾಗಿ ಅರ್ಥಮಾಡಿಕೊಳ್ಳಿ ಮತ್ತು ಗುಪ್ತ ಶುಲ್ಕಗಳನ್ನು ಪತ್ತೆಹಚ್ಚಿ."
    }

    fun pillarAuditTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Before You Sign"
        AppLanguage.HI -> "हस्ताक्षर से पहले (लोन ऑडिट)"
        AppLanguage.KN -> "ಸಹಿ ಹಾಕುವ ಮುನ್ನ (ಸಾಲದ ಆಡಿಟ್)"
    }

    fun pillarAuditDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Audit KFS loan offers for True Effective APR, explore 6 Indian loan types, and X-Ray credit card traps."
        AppLanguage.HI -> "KFS लोन का असली APR जांचें, 6 भारतीय लोन समझें और क्रेडिट कार्ड के जाल का एक्स-रे करें।"
        AppLanguage.KN -> "KFS ಸಾಲದ ನಿಜವಾದ APR ಪರಿಶೀಲಿಸಿ, 6 ಭಾರತೀಯ ಸಾಲಗಳನ್ನು ಅರಿಯಿರಿ ಮತ್ತು ಕ್ರೆಡಿಟ್ ಕಾರ್ಡ್ ಎಕ್ಸ್-ರೇ ನೋಡಿ."
    }

    fun pillarSandboxTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Practice Bank"
        AppLanguage.HI -> "प्रैक्टिस बैंक (सुरक्षित अभ्यास)"
        AppLanguage.KN -> "ಪ್ರಾಕ್ಟೀಸ್ ಬ್ಯಾಂಕ್ (ಸುರಕ್ಷಿತ ಅಭ್ಯಾಸ)"
    }

    fun pillarSandboxDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Zero-risk interactive sandbox for MAB penalties, MAD traps, fake UPI collects, dark patterns, and KYC scams."
        AppLanguage.HI -> "बिना असली पैसे खोए MAB जुर्माना, MAD जाल, फर्जी UPI कलेक्ट और KYC धोखाधड़ी से बचना सीखें।"
        AppLanguage.KN -> "ನಿಜವಾದ ಹಣ ಕಳೆದುಕೊಳ್ಳದೆ MAB ದಂಡ, MAD ಜಾಲ, ನಕಲಿ UPI ಮತ್ತು KYC ವಂಚನೆಗಳಿಂದ ರಕ್ಷಣೆ ಕಲಿಯಿರಿ."
    }

    fun statusLabel(status: CodeStatus, lang: AppLanguage): String = when (status) {
        CodeStatus.NORMAL -> when (lang) {
            AppLanguage.EN -> "Normal"
            AppLanguage.HI -> "सामान्य"
            AppLanguage.KN -> "ಸಾಮಾನ್ಯ"
        }
        CodeStatus.RECURRING_MANDATE -> when (lang) {
            AppLanguage.EN -> "Recurring Mandate"
            AppLanguage.HI -> "नियमित मैंडेट"
            AppLanguage.KN -> "ನಿಯಮಿತ ಮ್ಯಾಂಡೇಟ್"
        }
        CodeStatus.PENALTY -> when (lang) {
            AppLanguage.EN -> "Penalty"
            AppLanguage.HI -> "जुर्माना / शुल्क"
            AppLanguage.KN -> "ದಂಡ / ಶುಲ್ಕ"
        }
        CodeStatus.ACTION_NEEDED -> when (lang) {
            AppLanguage.EN -> "Action Needed"
            AppLanguage.HI -> "कार्रवाई जरूरी"
            AppLanguage.KN -> "ಕ್ರಮ ಅಗತ್ಯ"
        }
    }

    fun codeDetectedLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "CODE DETECTED"
        AppLanguage.HI -> "पहचाना गया कोड"
        AppLanguage.KN -> "ಪತ್ತೆಯಾದ ಕೋಡ್"
    }

    fun plainMeaningLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "PLAIN-LANGUAGE MEANING"
        AppLanguage.HI -> "सरल भाषा में अर्थ"
        AppLanguage.KN -> "ಸರಳ ಅರ್ಥ"
    }

    fun whatToDoNextLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "WHAT TO DO NEXT"
        AppLanguage.HI -> "आगे क्या करें"
        AppLanguage.KN -> "ಮುಂದೆ ಏನು ಮಾಡಬೇಕು"
    }

    fun translatorTabDecoder(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "SMS Decoder"
        AppLanguage.HI -> "SMS डिकोडर"
        AppLanguage.KN -> "SMS ಡಿಕೋಡರ್"
    }

    fun translatorTabRadar(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Silent Fee Radar"
        AppLanguage.HI -> "छुपा शुल्क रडार"
        AppLanguage.KN -> "ಗುಪ್ತ ಶುಲ್ಕ ರೇಡಾರ್"
    }

    fun auditTabKfs(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "KFS Auditor"
        AppLanguage.HI -> "KFS ऑडिटर"
        AppLanguage.KN -> "KFS ಆಡಿಟರ್"
    }

    fun auditTabLoans(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Loan Guide"
        AppLanguage.HI -> "लोन गाइड"
        AppLanguage.KN -> "ಸಾಲದ ಮಾರ್ಗದರ್ಶಿ"
    }

    fun auditTabCard(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Card X-Ray"
        AppLanguage.HI -> "कार्ड एक्स-रे"
        AppLanguage.KN -> "ಕಾರ್ಡ್ ಎಕ್ಸ್-ರೇ"
    }
}
