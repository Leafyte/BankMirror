package com.bankmirror.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bankmirror.app.core.FinanceEngine
import com.bankmirror.app.core.KfsPdfParser
import com.bankmirror.app.core.SmsParser
import com.bankmirror.app.data.AppLanguage
import com.bankmirror.app.data.BankCodeCatalog
import com.bankmirror.app.data.LoanCategory
import com.bankmirror.app.data.LoanTypesCatalog
import com.bankmirror.app.data.PreferencesRepository
import com.bankmirror.app.data.SandboxScenarioId
import com.bankmirror.app.data.SandboxScenarios
import com.bankmirror.app.data.ScenarioOutcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.math.RoundingMode

data class TranslatorUiState(
    val selectedSubTab: Int = 0, // 0 = SMS Decoder, 1 = Silent Fee Radar
    val smsInput: String = "",
    val decodeResult: SmsParser.SmsDecodeResult? = null,
    val radarInput: String = "",
    val radarReport: SmsParser.FeeRadarReport? = null,
    val dictionaryQuery: String = "",
    val sharedBannerMessage: String? = null
)

data class RbiChecklistState(
    val regulatedEntityNamed: Boolean = false,
    val coolingOffStated: Boolean = false,
    val grievanceOfficerIncluded: Boolean = false,
    val upfrontFeesItemized: Boolean = false
) {
    val passCount: Int
        get() = listOf(
            regulatedEntityNamed,
            coolingOffStated,
            grievanceOfficerIncluded,
            upfrontFeesItemized
        ).count { it }
}

data class KfsAuditorUiState(
    val principal: String = "100000",
    val tenureMonths: String = "12",
    val claimedRatePercent: String = "16.0",
    val processingFee: String = "5900",
    val insuranceAddOn: String = "4100",
    val prepaymentPenaltyPercent: String = "4.0",
    val coolingOffDays: String = "3",
    val lenderName: String = "QuickFin NBFC Ltd",
    val kfsRawText: String = "",
    val pdfImportStatus: String? = null,
    val isImportingPdf: Boolean = false,
    val checklist: RbiChecklistState = RbiChecklistState(
        regulatedEntityNamed = true,
        coolingOffStated = true,
        grievanceOfficerIncluded = false,
        upfrontFeesItemized = true
    ),
    val auditResult: FinanceEngine.KfsAuditResult = FinanceEngine.auditKfsOffer(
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
)

data class CreditCardSimUiState(
    val balanceRupees: BigDecimal = BigDecimal("100000"),
    val aprPercent: BigDecimal = BigDecimal("42"),
    val slowPaymentRupees: BigDecimal = BigDecimal("4000"),
    val aggressivePaymentRupees: BigDecimal = BigDecimal("12000"),
    val horizonYears: Int = 3,
    val simulation: FinanceEngine.CreditCardPayoffSimulation = FinanceEngine.simulateCreditCardPayoff(
        initialBalance = BigDecimal("100000"),
        aprPercent = BigDecimal("42"),
        slowMonthlyPayment = BigDecimal("4000"),
        aggressiveMonthlyPayment = BigDecimal("12000"),
        horizonMonths = 36
    )
)

data class AuditUiState(
    val selectedSubTab: Int = 0, // 0 = KFS Auditor, 1 = Loan Guide, 2 = Card X-Ray
    val kfs: KfsAuditorUiState = KfsAuditorUiState(),
    val selectedLoanCategory: LoanCategory = LoanCategory.ALL,
    val loanSearchQuery: String = "",
    val cardSim: CreditCardSimUiState = CreditCardSimUiState()
)

data class SandboxUiState(
    val mockBalance: BigDecimal = BigDecimal(SandboxScenarios.INITIAL_MOCK_BALANCE),
    val score: Int = 0,
    val outcomes: Map<SandboxScenarioId, ScenarioOutcome> = SandboxScenarioId.entries.associateWith {
        ScenarioOutcome.UNPLAYED
    },
    val activeScenario: SandboxScenarioId? = SandboxScenarioId.MAB_SHORTFALL,
    // Scenario 1: MAB Shortfall interactive state
    val mabLowBalanceDays: Int = 20,
    val mabPenaltyPreview: FinanceEngine.MabPenaltyResult = FinanceEngine.calculateMabShortfallPenalty(
        requiredMab = BigDecimal("10000"),
        normalBalance = BigDecimal("15000"),
        lowBalance = BigDecimal("5000"),
        daysAtLowBalance = 20
    ),
    // Scenario 2: Credit Card MAD Trap interactive state
    val madPayTotalDueSelected: Boolean = false,
    val madSimulatedMonths: Int = 3,
    val madSchedule: List<FinanceEngine.MadMonthEntry> = FinanceEngine.simulateMadTrapSchedule(
        initialSpend = BigDecimal("20000"),
        aprPercent = BigDecimal("42"),
        months = 3,
        payTotalDue = false
    ),
    // Scenario 4: Pre-checked Loan Add-On interactive state
    val darkPatternInsuranceChecked: Boolean = true,
    // Feedback message for latest attempt
    val latestFeedbackScenario: SandboxScenarioId? = null,
    val latestFeedbackMessage: String? = null
) {
    val passedCount: Int
        get() = outcomes.values.count { it == ScenarioOutcome.PASSED }
}

data class BankMirrorUiState(
    val language: AppLanguage = AppLanguage.EN,
    val homeQuickSmsInput: String = "",
    val translator: TranslatorUiState = TranslatorUiState(),
    val audit: AuditUiState = AuditUiState(),
    val sandbox: SandboxUiState = SandboxUiState(),
    val pendingNavigationRoute: String? = null
)

class BankMirrorViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(BankMirrorUiState())
    val uiState: StateFlow<BankMirrorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { saved ->
                _uiState.update { current ->
                    current.copy(
                        language = saved.language,
                        sandbox = current.sandbox.copy(
                            mockBalance = saved.sandboxBalance,
                            score = saved.sandboxScore,
                            outcomes = saved.scenarioOutcomes
                        )
                    )
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Global Language & Share-Sheet Intent Handling
    // -------------------------------------------------------------------------

    fun setLanguage(code: String) {
        val language = AppLanguage.fromCode(code)
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
        }
    }

    fun consumePendingNavigation() {
        _uiState.update { it.copy(pendingNavigationRoute = null) }
    }

    /**
     * Handles incoming Android Share-Sheet ACTION_SEND text/plain SMS directly on-device.
     */
    fun handleSharedSmsText(sharedText: String) {
        val cleaned = sharedText.trim()
        if (cleaned.isEmpty()) return
        val decoded = SmsParser.decodeSms(cleaned)
        _uiState.update { state ->
            state.copy(
                translator = state.translator.copy(
                    selectedSubTab = 0,
                    smsInput = cleaned,
                    decodeResult = decoded,
                    sharedBannerMessage = "Decoded from Android Share Sheet (100% on-device)"
                ),
                pendingNavigationRoute = "translate"
            )
        }
    }

    // -------------------------------------------------------------------------
    // Home Screen Actions
    // -------------------------------------------------------------------------

    fun onHomeQuickSmsChange(text: String) {
        _uiState.update { it.copy(homeQuickSmsInput = text) }
    }

    fun decodeFromHomeAndNavigate() {
        val input = _uiState.value.homeQuickSmsInput.trim()
        val effectiveInput = input.ifEmpty { BankCodeCatalog.sampleChips.first().smsText }
        val decoded = SmsParser.decodeSms(effectiveInput)
        _uiState.update { state ->
            state.copy(
                homeQuickSmsInput = "",
                translator = state.translator.copy(
                    selectedSubTab = 0,
                    smsInput = effectiveInput,
                    decodeResult = decoded,
                    sharedBannerMessage = null
                ),
                pendingNavigationRoute = "translate"
            )
        }
    }

    // -------------------------------------------------------------------------
    // Translator Screen Actions
    // -------------------------------------------------------------------------

    fun selectTranslatorSubTab(index: Int) {
        _uiState.update { it.copy(translator = it.translator.copy(selectedSubTab = index)) }
    }

    fun onSmsInputChange(text: String) {
        _uiState.update { state ->
            state.copy(
                translator = state.translator.copy(
                    smsInput = text,
                    sharedBannerMessage = null
                )
            )
        }
    }

    fun decodeCurrentSms() {
        val text = _uiState.value.translator.smsInput
        val result = SmsParser.decodeSms(text)
        _uiState.update { state ->
            state.copy(
                translator = state.translator.copy(decodeResult = result)
            )
        }
    }

    fun selectSampleSms(smsText: String) {
        val result = SmsParser.decodeSms(smsText)
        _uiState.update { state ->
            state.copy(
                translator = state.translator.copy(
                    smsInput = smsText,
                    decodeResult = result,
                    sharedBannerMessage = null
                )
            )
        }
    }

    fun clearSmsDecoder() {
        _uiState.update { state ->
            state.copy(
                translator = state.translator.copy(
                    smsInput = "",
                    decodeResult = null,
                    sharedBannerMessage = null
                )
            )
        }
    }

    fun onRadarInputChange(text: String) {
        _uiState.update { state ->
            state.copy(translator = state.translator.copy(radarInput = text))
        }
    }

    fun scanSilentFees() {
        val input = _uiState.value.translator.radarInput
        val report = SmsParser.scanStatementForSilentFees(input)
        _uiState.update { state ->
            state.copy(translator = state.translator.copy(radarReport = report))
        }
    }

    fun loadSampleRadarStatement() {
        val sample = BankCodeCatalog.sampleStatementForRadar
        val report = SmsParser.scanStatementForSilentFees(sample)
        _uiState.update { state ->
            state.copy(
                translator = state.translator.copy(
                    radarInput = sample,
                    radarReport = report
                )
            )
        }
    }

    fun onDictionaryQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(translator = state.translator.copy(dictionaryQuery = query))
        }
    }

    // -------------------------------------------------------------------------
    // Audit Screen Actions (KFS Auditor, Loan Encyclopedia, Credit Card X-Ray)
    // -------------------------------------------------------------------------

    fun selectAuditSubTab(index: Int) {
        _uiState.update { it.copy(audit = it.audit.copy(selectedSubTab = index)) }
    }

    fun updateKfsFields(
        principal: String = _uiState.value.audit.kfs.principal,
        tenureMonths: String = _uiState.value.audit.kfs.tenureMonths,
        claimedRatePercent: String = _uiState.value.audit.kfs.claimedRatePercent,
        processingFee: String = _uiState.value.audit.kfs.processingFee,
        insuranceAddOn: String = _uiState.value.audit.kfs.insuranceAddOn,
        prepaymentPenaltyPercent: String = _uiState.value.audit.kfs.prepaymentPenaltyPercent,
        coolingOffDays: String = _uiState.value.audit.kfs.coolingOffDays,
        lenderName: String = _uiState.value.audit.kfs.lenderName
    ) {
        val principalBd = parsePositiveOrZero(principal)
        val tenureInt = tenureMonths.filter { it.isDigit() }.toIntOrNull() ?: 0
        val rateBd = parsePositiveOrZero(claimedRatePercent)
        val procBd = parsePositiveOrZero(processingFee)
        val insBd = parsePositiveOrZero(insuranceAddOn)
        val prepayBd = parsePositiveOrZero(prepaymentPenaltyPercent)
        val coolingInt = coolingOffDays.filter { it.isDigit() }.toIntOrNull() ?: 0

        val result = FinanceEngine.auditKfsOffer(
            FinanceEngine.KfsLoanInput(
                principal = principalBd,
                tenureMonths = tenureInt,
                claimedRatePercent = rateBd,
                processingFee = procBd,
                insuranceAddOn = insBd,
                prepaymentPenaltyPercent = prepayBd,
                coolingOffDays = coolingInt,
                lenderName = lenderName
            )
        )

        _uiState.update { state ->
            val currentCheck = state.audit.kfs.checklist
            state.copy(
                audit = state.audit.copy(
                    kfs = state.audit.kfs.copy(
                        principal = principal,
                        tenureMonths = tenureMonths,
                        claimedRatePercent = claimedRatePercent,
                        processingFee = processingFee,
                        insuranceAddOn = insuranceAddOn,
                        prepaymentPenaltyPercent = prepaymentPenaltyPercent,
                        coolingOffDays = coolingOffDays,
                        lenderName = lenderName,
                        checklist = currentCheck.copy(
                            regulatedEntityNamed = lenderName.trim().length >= 3,
                            coolingOffStated = coolingInt >= 1,
                            upfrontFeesItemized = procBd > BigDecimal.ZERO || insBd > BigDecimal.ZERO || currentCheck.upfrontFeesItemized
                        ),
                        auditResult = result
                    )
                )
            )
        }
    }

    fun loadSampleKfsOffer() {
        val sample = LoanTypesCatalog.sampleKfsOffer
        _uiState.update { state ->
            state.copy(
                audit = state.audit.copy(
                    kfs = state.audit.kfs.copy(
                        kfsRawText = sample.sampleDocumentText,
                        pdfImportStatus = "Sample KFS loaded — inspect the hidden APR spread below.",
                        checklist = RbiChecklistState(
                            regulatedEntityNamed = true,
                            coolingOffStated = true,
                            grievanceOfficerIncluded = true,
                            upfrontFeesItemized = true
                        )
                    )
                )
            )
        }
        updateKfsFields(
            principal = sample.principal,
            tenureMonths = sample.tenureMonths,
            claimedRatePercent = sample.claimedRatePercent,
            processingFee = sample.processingFee,
            insuranceAddOn = sample.insuranceAddOn,
            prepaymentPenaltyPercent = sample.prepaymentPenaltyPercent,
            coolingOffDays = sample.coolingOffDays,
            lenderName = sample.lenderName
        )
    }

    fun onKfsRawTextChange(text: String) {
        _uiState.update { state ->
            state.copy(audit = state.audit.copy(kfs = state.audit.kfs.copy(kfsRawText = text)))
        }
    }

    fun parsePastedKfsText() {
        val raw = _uiState.value.audit.kfs.kfsRawText
        applyParsedKfsText(raw, sourceLabel = "Pasted KFS text")
    }

    fun importKfsPdf(uri: Uri) {
        _uiState.update { state ->
            state.copy(
                audit = state.audit.copy(
                    kfs = state.audit.kfs.copy(
                        isImportingPdf = true,
                        pdfImportStatus = "Reading PDF locally on-device..."
                    )
                )
            )
        }
        viewModelScope.launch {
            val extraction = withContext(Dispatchers.IO) {
                KfsPdfParser.extractTextFromPdfUri(getApplication<Application>(), uri)
            }
            extraction.onSuccess { extractedText ->
                _uiState.update { state ->
                    state.copy(
                        audit = state.audit.copy(
                            kfs = state.audit.kfs.copy(
                                isImportingPdf = false,
                                kfsRawText = extractedText
                            )
                        )
                    )
                }
                applyParsedKfsText(extractedText, sourceLabel = "On-device PDF")
            }.onFailure { err ->
                _uiState.update { state ->
                    state.copy(
                        audit = state.audit.copy(
                            kfs = state.audit.kfs.copy(
                                isImportingPdf = false,
                                pdfImportStatus = "Could not extract PDF text (${err.message ?: "use paste box below"})."
                            )
                        )
                    )
                }
            }
        }
    }

    private fun applyParsedKfsText(raw: String, sourceLabel: String) {
        val parsed = KfsPdfParser.parseKfsText(raw)
        val current = _uiState.value.audit.kfs
        _uiState.update { state ->
            state.copy(
                audit = state.audit.copy(
                    kfs = state.audit.kfs.copy(
                        pdfImportStatus = if (parsed.matchedFieldCount > 0) {
                            "$sourceLabel parsed: auto-filled ${parsed.matchedFieldCount} KFS field(s) locally."
                        } else {
                            "$sourceLabel scanned: no standard labels matched — review or type values manually."
                        },
                        checklist = RbiChecklistState(
                            regulatedEntityNamed = parsed.hasRegulatedEntityMention || current.lenderName.isNotBlank(),
                            coolingOffStated = parsed.hasCoolingOffMention || (current.coolingOffDays.toIntOrNull() ?: 0) >= 1,
                            grievanceOfficerIncluded = parsed.hasGrievanceOfficerMention,
                            upfrontFeesItemized = parsed.hasItemizedFeesMention
                        )
                    )
                )
            )
        }
        updateKfsFields(
            principal = parsed.principal ?: current.principal,
            tenureMonths = parsed.tenureMonths ?: current.tenureMonths,
            claimedRatePercent = parsed.claimedRatePercent ?: current.claimedRatePercent,
            processingFee = parsed.processingFee ?: current.processingFee,
            insuranceAddOn = parsed.insuranceAddOn ?: current.insuranceAddOn,
            prepaymentPenaltyPercent = parsed.prepaymentPenaltyPercent ?: current.prepaymentPenaltyPercent,
            coolingOffDays = parsed.coolingOffDays ?: current.coolingOffDays,
            lenderName = parsed.lenderName ?: current.lenderName
        )
    }

    fun toggleRbiChecklistFlag(flagIndex: Int) {
        _uiState.update { state ->
            val c = state.audit.kfs.checklist
            val updated = when (flagIndex) {
                0 -> c.copy(regulatedEntityNamed = !c.regulatedEntityNamed)
                1 -> c.copy(coolingOffStated = !c.coolingOffStated)
                2 -> c.copy(grievanceOfficerIncluded = !c.grievanceOfficerIncluded)
                3 -> c.copy(upfrontFeesItemized = !c.upfrontFeesItemized)
                else -> c
            }
            state.copy(audit = state.audit.copy(kfs = state.audit.kfs.copy(checklist = updated)))
        }
    }

    fun selectLoanCategory(category: LoanCategory) {
        _uiState.update { state ->
            state.copy(audit = state.audit.copy(selectedLoanCategory = category))
        }
    }

    fun onLoanSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(audit = state.audit.copy(loanSearchQuery = query))
        }
    }

    fun updateCreditCardSim(
        balanceRupees: BigDecimal = _uiState.value.audit.cardSim.balanceRupees,
        aprPercent: BigDecimal = _uiState.value.audit.cardSim.aprPercent,
        slowPaymentRupees: BigDecimal = _uiState.value.audit.cardSim.slowPaymentRupees,
        aggressivePaymentRupees: BigDecimal = _uiState.value.audit.cardSim.aggressivePaymentRupees,
        horizonYears: Int = _uiState.value.audit.cardSim.horizonYears
    ) {
        val clampedBalance = balanceRupees.max(BigDecimal("10000")).min(BigDecimal("300000"))
            .setScale(0, RoundingMode.HALF_UP)
        val clampedApr = aprPercent.max(BigDecimal("18")).min(BigDecimal("48"))
            .setScale(0, RoundingMode.HALF_UP)
        val clampedSlow = slowPaymentRupees.max(BigDecimal("500")).min(BigDecimal("50000"))
            .setScale(0, RoundingMode.HALF_UP)
        val clampedAgg = aggressivePaymentRupees.max(BigDecimal("1000")).min(BigDecimal("80000"))
            .setScale(0, RoundingMode.HALF_UP)
        val clampedYears = horizonYears.coerceIn(1, 5)

        val sim = FinanceEngine.simulateCreditCardPayoff(
            initialBalance = clampedBalance,
            aprPercent = clampedApr,
            slowMonthlyPayment = clampedSlow,
            aggressiveMonthlyPayment = clampedAgg,
            horizonMonths = clampedYears * 12
        )

        _uiState.update { state ->
            state.copy(
                audit = state.audit.copy(
                    cardSim = CreditCardSimUiState(
                        balanceRupees = clampedBalance,
                        aprPercent = clampedApr,
                        slowPaymentRupees = clampedSlow,
                        aggressivePaymentRupees = clampedAgg,
                        horizonYears = clampedYears,
                        simulation = sim
                    )
                )
            )
        }
    }

    // -------------------------------------------------------------------------
    // Practice Bank Sandbox Actions (5 Interactive Scenarios)
    // -------------------------------------------------------------------------

    fun selectSandboxScenario(id: SandboxScenarioId) {
        _uiState.update { state ->
            state.copy(
                sandbox = state.sandbox.copy(
                    activeScenario = id,
                    latestFeedbackScenario = null,
                    latestFeedbackMessage = null
                )
            )
        }
    }

    fun updateMabLowBalanceDays(days: Int) {
        val safeDays = days.coerceIn(1, 28)
        val preview = FinanceEngine.calculateMabShortfallPenalty(
            requiredMab = BigDecimal("10000"),
            normalBalance = BigDecimal("15000"),
            lowBalance = BigDecimal("5000"),
            daysAtLowBalance = safeDays
        )
        _uiState.update { state ->
            state.copy(
                sandbox = state.sandbox.copy(
                    mabLowBalanceDays = safeDays,
                    mabPenaltyPreview = preview
                )
            )
        }
    }

    fun submitMabScenarioChoice(remediatedBalance: Boolean) {
        val penalty = _uiState.value.sandbox.mabPenaltyPreview
        val meta = SandboxScenarios.all.first { it.id == SandboxScenarioId.MAB_SHORTFALL }
        if (remediatedBalance) {
            recordSandboxOutcome(
                id = SandboxScenarioId.MAB_SHORTFALL,
                passed = true,
                balanceDelta = BigDecimal.ZERO,
                feedback = "${meta.passLesson} You avoided ${FinanceEngine.formatInr(penalty.totalPenalty, includePaise = true)} in MAB shortfall charges."
            )
        } else {
            val deduction = if (penalty.totalPenalty > BigDecimal.ZERO) penalty.totalPenalty else BigDecimal("354.00")
            recordSandboxOutcome(
                id = SandboxScenarioId.MAB_SHORTFALL,
                passed = false,
                balanceDelta = deduction.negate(),
                feedback = "${meta.failLesson} Charged ${FinanceEngine.formatInr(deduction, includePaise = true)} (Base ${FinanceEngine.formatInr(penalty.basePenalty, includePaise = true)} + 18% GST ${FinanceEngine.formatInr(penalty.gstOnPenalty, includePaise = true)})."
            )
        }
    }

    fun toggleMadPaymentMode(payTotalDue: Boolean) {
        val months = _uiState.value.sandbox.madSimulatedMonths
        val schedule = FinanceEngine.simulateMadTrapSchedule(
            initialSpend = BigDecimal("20000"),
            aprPercent = BigDecimal("42"),
            months = months,
            payTotalDue = payTotalDue
        )
        _uiState.update { state ->
            state.copy(
                sandbox = state.sandbox.copy(
                    madPayTotalDueSelected = payTotalDue,
                    madSchedule = schedule
                )
            )
        }
    }

    fun stepMadSimulationMonth() {
        val current = _uiState.value.sandbox
        val nextMonths = (current.madSimulatedMonths + 1).coerceAtMost(12)
        val schedule = FinanceEngine.simulateMadTrapSchedule(
            initialSpend = BigDecimal("20000"),
            aprPercent = BigDecimal("42"),
            months = nextMonths,
            payTotalDue = current.madPayTotalDueSelected
        )
        _uiState.update { state ->
            state.copy(
                sandbox = state.sandbox.copy(
                    madSimulatedMonths = nextMonths,
                    madSchedule = schedule
                )
            )
        }
    }

    fun resetMadSimulationMonths() {
        val payTotal = _uiState.value.sandbox.madPayTotalDueSelected
        val schedule = FinanceEngine.simulateMadTrapSchedule(
            initialSpend = BigDecimal("20000"),
            aprPercent = BigDecimal("42"),
            months = 1,
            payTotalDue = payTotal
        )
        _uiState.update { state ->
            state.copy(
                sandbox = state.sandbox.copy(
                    madSimulatedMonths = 1,
                    madSchedule = schedule
                )
            )
        }
    }

    fun submitMadScenarioChoice() {
        val current = _uiState.value.sandbox
        val meta = SandboxScenarios.all.first { it.id == SandboxScenarioId.CC_MAD_TRAP }
        val interestBurned = current.madSchedule.lastOrNull()?.cumulativeInterest ?: BigDecimal("1950.00")
        if (current.madPayTotalDueSelected) {
            recordSandboxOutcome(
                id = SandboxScenarioId.CC_MAD_TRAP,
                passed = true,
                balanceDelta = BigDecimal.ZERO,
                feedback = meta.passLesson
            )
        } else {
            val penaltyLoss = interestBurned.max(BigDecimal("665.00"))
            recordSandboxOutcome(
                id = SandboxScenarioId.CC_MAD_TRAP,
                passed = false,
                balanceDelta = penaltyLoss.negate(),
                feedback = "${meta.failLesson} Interest burned in ${current.madSimulatedMonths} months: ${FinanceEngine.formatInr(penaltyLoss, includePaise = true)}."
            )
        }
    }

    fun submitUpiCollectChoice(rejectedAndReported: Boolean) {
        val meta = SandboxScenarios.all.first { it.id == SandboxScenarioId.FAKE_UPI_COLLECT }
        if (rejectedAndReported) {
            recordSandboxOutcome(
                id = SandboxScenarioId.FAKE_UPI_COLLECT,
                passed = true,
                balanceDelta = BigDecimal.ZERO,
                feedback = meta.passLesson
            )
        } else {
            recordSandboxOutcome(
                id = SandboxScenarioId.FAKE_UPI_COLLECT,
                passed = false,
                balanceDelta = BigDecimal("-5000.00"),
                feedback = meta.failLesson
            )
        }
    }

    fun toggleDarkPatternInsurance(checked: Boolean) {
        _uiState.update { state ->
            state.copy(sandbox = state.sandbox.copy(darkPatternInsuranceChecked = checked))
        }
    }

    fun submitDarkPatternCheckout() {
        val meta = SandboxScenarios.all.first { it.id == SandboxScenarioId.PRECHECKED_ADDON }
        val stillChecked = _uiState.value.sandbox.darkPatternInsuranceChecked
        if (!stillChecked) {
            recordSandboxOutcome(
                id = SandboxScenarioId.PRECHECKED_ADDON,
                passed = true,
                balanceDelta = BigDecimal.ZERO,
                feedback = meta.passLesson
            )
        } else {
            recordSandboxOutcome(
                id = SandboxScenarioId.PRECHECKED_ADDON,
                passed = false,
                balanceDelta = BigDecimal("-4200.00"),
                feedback = meta.failLesson
            )
        }
    }

    fun submitKycPhishingChoice(verifiedInOfficialApp: Boolean) {
        val meta = SandboxScenarios.all.first { it.id == SandboxScenarioId.FAKE_KYC_SMS }
        if (verifiedInOfficialApp) {
            recordSandboxOutcome(
                id = SandboxScenarioId.FAKE_KYC_SMS,
                passed = true,
                balanceDelta = BigDecimal.ZERO,
                feedback = meta.passLesson
            )
        } else {
            recordSandboxOutcome(
                id = SandboxScenarioId.FAKE_KYC_SMS,
                passed = false,
                balanceDelta = BigDecimal("-7500.00"),
                feedback = meta.failLesson
            )
        }
    }

    private fun recordSandboxOutcome(
        id: SandboxScenarioId,
        passed: Boolean,
        balanceDelta: BigDecimal,
        feedback: String
    ) {
        val current = _uiState.value.sandbox
        val previousOutcome = current.outcomes[id] ?: ScenarioOutcome.UNPLAYED
        val newOutcome = if (passed) ScenarioOutcome.PASSED else ScenarioOutcome.FAILED
        val updatedOutcomes = current.outcomes.toMutableMap().apply {
            this[id] = newOutcome
        }
        val newScore = updatedOutcomes.values.count { it == ScenarioOutcome.PASSED } * SandboxScenarios.POINTS_PER_PASS

        // Apply mock balance deduction on failure (only deduct if transitioning into FAILED so re-taps don't drain infinitely)
        val newBalance = when {
            !passed && previousOutcome != ScenarioOutcome.FAILED ->
                current.mockBalance.add(balanceDelta).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP)
            else -> current.mockBalance
        }

        _uiState.update { state ->
            state.copy(
                sandbox = state.sandbox.copy(
                    mockBalance = newBalance,
                    score = newScore,
                    outcomes = updatedOutcomes,
                    latestFeedbackScenario = id,
                    latestFeedbackMessage = feedback
                )
            )
        }

        viewModelScope.launch {
            prefsRepo.saveSandboxProgress(
                balance = newBalance,
                score = newScore,
                outcomes = updatedOutcomes
            )
        }
    }

    fun resetSandboxProgress() {
        val defaultBalance = BigDecimal(SandboxScenarios.INITIAL_MOCK_BALANCE)
        val resetOutcomes = SandboxScenarioId.entries.associateWith { ScenarioOutcome.UNPLAYED }
        _uiState.update { state ->
            state.copy(
                sandbox = state.sandbox.copy(
                    mockBalance = defaultBalance,
                    score = 0,
                    outcomes = resetOutcomes,
                    darkPatternInsuranceChecked = true,
                    madPayTotalDueSelected = false,
                    madSimulatedMonths = 3,
                    madSchedule = FinanceEngine.simulateMadTrapSchedule(
                        initialSpend = BigDecimal("20000"),
                        aprPercent = BigDecimal("42"),
                        months = 3,
                        payTotalDue = false
                    ),
                    mabLowBalanceDays = 20,
                    mabPenaltyPreview = FinanceEngine.calculateMabShortfallPenalty(
                        requiredMab = BigDecimal("10000"),
                        normalBalance = BigDecimal("15000"),
                        lowBalance = BigDecimal("5000"),
                        daysAtLowBalance = 20
                    ),
                    latestFeedbackScenario = null,
                    latestFeedbackMessage = null
                )
            )
        }
        viewModelScope.launch {
            prefsRepo.resetSandbox()
        }
    }

    private fun parsePositiveOrZero(raw: String): BigDecimal {
        val cleaned = raw.replace(",", "").trim()
        return cleaned.toBigDecimalOrNull()?.max(BigDecimal.ZERO) ?: BigDecimal.ZERO
    }
}
