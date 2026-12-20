# BankMirror — Offline-First Indian FinTech Companion (Kotlin + Jetpack Compose)

**See what your bank is really charging you, before you pay.**

BankMirror is a 100% on-device, zero-upload native Android app built in **Kotlin**, **Jetpack Compose**, and **Material 3** with a **Neo-Brutalist Minimalist** design system.

> BankMirror translates India's consumer-protection and digital-lending mandates—grounded in Sharma (2026), *"Digital Lending Regulations and Consumer Protection in India"* (IJRSI, DOI: `10.51244/IJRSI.2026.1305000128`) and the **RBI (Digital Lending) Directions, 2025**—into an offline-first Android companion that decodes bank SMS/passbook codes, audits Key Fact Statements (KFS) for true APR, and trains users through a zero-risk banking sandbox.

## Research & Regulatory Foundation

### Primary Research Anchor
- **Sharma, A. (Dr. Ayushi Sharma, Gargi College, University of Delhi) (2026).** *"Digital Lending Regulations and Consumer Protection in India."* **International Journal of Research and Scientific Innovation (IJRSI)**, Vol. 13, Issue 5 (May 2026).  
  **DOI:** `10.51244/IJRSI.2026.1305000128` | [Read on RSIS International (IJRSI)](https://rsisinternational.org/journals/ijrsi/view/digital-lending-regulations-and-consumer-protection-in-india)
  - **Relevance to BankMirror:** Evaluates India's shift toward mandatory digital lending transparency (Key Fact Statements, direct fund flows, data-privacy boundaries, and grievance redressal) and concludes that regulation alone is insufficient while ground-level gaps persist in consumer financial literacy, plain-language comprehension, and everyday protection—the exact last-mile citizen gap BankMirror bridges.

### Supporting Empirical & Policy Literature
- **Singh, V. K., Sinha, K., & Sahdeo, S. N. (2025).** *"Evaluating the Impact of Digital Lending Platforms on Customer Satisfaction in NBFCs in Jharkhand."* **IJLTEMAS**, Vol. XIV, Issue VIII (August 2025), ISSN `2278-2540`, p. 1055. | [View Article (IJLTEMAS)](https://www.ijltemas.in/submission/online/article/view/2819/3080)
  - Documents how opaque charges, invasive data harvesting, and unethical recovery erode borrower trust in digital NBFC lending, directly motivating BankMirror's zero-`READ_SMS` privacy model and upfront fee/APR audit tools.
- **Dvara Research (Future of Finance Initiative).** Stakeholder commentary on India's Digital Lending Working Group framework emphasizing that formal disclosures (like KFS) must be paired with plain-language comprehension and consumer-centric decision aids to prevent debt traps.

### Official Indian Regulatory Backing (Regulation → Feature Map)

| Regulatory Standard / Circular | Issued / Effective | Key Consumer-Protection Mandate | Implemented in BankMirror |
| --- | --- | --- | --- |
| **RBI (Digital Lending) Directions, 2025** (`RBI/2025-26/36`, `DOR.STR.REC.19/21.07.001/2025-26`) | Issued May 8, 2025 (DLA CIMS reporting Jun 2025; multi-lender LSP rules Nov 1, 2025) | Consolidated code superseding 2022 guidelines: mandatory KFS prior to contract execution, RBI Public Directory of Digital Lending Apps (DLAs), multi-lender KFS comparison view, cooling-off/look-up period, strict data-privacy limits, and nodal grievance officer disclosures. | **Audit → KFS Auditor & RBI Digital Lending Checklist** + Zero-`READ_SMS` on-device architecture |
| **RBI Report of the Working Group on Digital Lending** (Chair: Shri Jayant Kumar Dash) | Published Nov 18, 2021 | Foundational policy blueprint introducing standardized KFS, true all-inclusive APR disclosure, direct Regulated Entity-to-borrower fund flows, and borrower data protection. | **Audit → KFS Auditor & Loan Encyclopedia** |
| **RBI Key Facts Statement (KFS) for Loans & Advances** (`RBI/2024-25/18`, `DOR.STR.REC.13/13.03.00/2024-25`) | Issued Apr 15, 2024; effective Oct 1, 2024 | Mandates standardized KFS in a language understood by the borrower for retail & MSME term loans, all-inclusive APR incorporating third-party/insurance charges, 3-working-day validity window, and bans charging undisclosed fees without explicit consent. | **Newton-Raphson True Effective APR Engine** (`FinanceEngine.kt`), on-device KFS PDF parser (`KfsPdfParser.kt`), and `EN \| HI \| KN` language toggle |
| **RBI Master Directions on Credit Information Reporting, 2025** | Effective Jan 2025 | Moved credit bureau reporting (CIBIL, Experian, Equifax, CRIF High Mark) from monthly to **15-day fortnightly cycles** (15th and last day of each month, reported within 7 calendar days), reducing credit-report lag. | **Audit → Credit Card X-Ray** (15-day bureau reporting rule) |
| **RBI Inoperative Accounts / Unclaimed Deposits – Revised Instructions** (`DOR.SOG(LEG).REC/64/09.08.024/2023-24`) | Issued Jan 1, 2024 | Prohibits banks from levying penal charges for minimum-balance non-maintenance on inoperative/dormant accounts and bans reactivation fees. | **Translate → Silent Fee Radar** (`DORMANT-CHG`, `MAB-CHG`, `AMB-CHG`) |
| **CCPA Guidelines for Prevention and Regulation of Dark Patterns, 2023** (Consumer Protection Act, 2019 §18) | Notified Nov 30, 2023 | Outlaws 13 deceptive UI dark patterns, including **Basket Sneaking** (§2(1)(e))—pre-checked or stealth checkout add-ons that inflate total cost without explicit user consent. | **Sandbox → Scenario 04 (Pre-Checked Loan Add-On Dark Pattern)** |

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
