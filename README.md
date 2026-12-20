# BankMirror — Offline-First Indian FinTech Companion (Kotlin + Jetpack Compose)

**See what your bank is really charging you, before you pay.**

BankMirror is a 100% on-device, zero-upload native Android app built in **Kotlin**, **Jetpack Compose**, and **Material 3** with a **Neo-Brutalist Minimalist** design system.

## Privacy Architecture
- **Zero Dangerous Permissions:** No `READ_SMS`, no `RECEIVE_SMS`, and no `INTERNET` permission in `AndroidManifest.xml`.
- **Android Share-Sheet Support:** Share any bank SMS (`ACTION_SEND`, `text/plain`) directly into BankMirror in one tap.
- **On-Device PII Scrubbing:** Account numbers, card suffixes, mobile numbers, and UPI/email IDs are automatically masked locally before display.
- **Offline PDF & Math Processing:** KFS PDF parsing (`pdfbox-android`) and all `BigDecimal` financial calculations run entirely on the phone.

## Core Pillars
1. **The Translator (`Translate`)**
   - **SMS / Passbook Decoder:** Regex matcher + PII scrubber against a preloaded 21-code Indian banking dictionary (`ACH-DR`, `ACH-CR`, `ECS-RTN`, `NACH`, `MAB-CHG`, `AMB-CHG`, `IMPS/P2A`, `IMPS/P2P`, `NEFT`, `RTGS`, `LIEN-HOLD`, `CKYC`, `POS`, `ATW/ATM-CHG`, `SMS-CHG`, `DEBIT-CARD-AMC`, `GST-ON-CHG`, `UPI-REV`, `AUTOPAY`, `DORMANT-CHG`, `CHQ-RTN`) with instant **EN | HI | KN** translations.
   - **Silent Fee Radar:** Multi-line statement scanner that flags hidden/penalty charges and summarizes total `₹` leaked.
2. **Before You Sign (`Audit`)**
   - **KFS / Loan Auditor:** `BigDecimal` EMI, upfront deductions, Net Disbursed amount, **Newton-Raphson IRR True Effective APR**, hidden spread detector, on-device KFS PDF import + text paste auto-fill, and interactive **RBI Digital Lending Checklist**.
   - **Loan Encyclopedia:** Filterable guide covering Personal/Instant Digital, Home, Education, Auto/Two-Wheeler, Gold, and Loan Against FD/Mutual Funds.
   - **Credit Card X-Ray:** 6 plain-language trap explainers + interactive **Compose `Canvas` Credit Card Payoff Simulator** comparing Slow vs. Aggressive monthly payments.
3. **Practice Bank (`Sandbox`)**
   - Persisted mock savings balance (`₹25,000`) and score tracker via `DataStore<Preferences>`.
   - 5 interactive zero-risk scenarios: MAB Shortfall Trap, Credit Card MAD Trap, Fake UPI Collect Request, Pre-Checked Loan Add-On (Dark Pattern), and Fake KYC Suspension SMS.

## Project Structure
```text
app/src/main/java/com/bankmirror/app/
├── MainActivity.kt
├── theme/BrutalTheme.kt
├── data/
│   ├── BankCodeCatalog.kt
│   ├── LoanTypesCatalog.kt
│   ├── SandboxScenarios.kt
│   ├── LocalizedStrings.kt
│   └── PreferencesRepository.kt
├── core/
│   ├── FinanceEngine.kt
│   ├── SmsParser.kt
│   └── KfsPdfParser.kt
├── viewmodel/BankMirrorViewModel.kt
└── ui/
    ├── components/BrutalComponents.kt
    ├── HomeScreen.kt
    ├── TranslatorScreen.kt
    ├── AuditScreen.kt
    └── SandboxScreen.kt
```

## Build & Test
Open this directory in **Android Studio (Ladybug / Meerkat+)** with JDK 17+ and Android SDK 35, or run:
```bash
./gradlew testDebugUnitTest assembleDebug
```
