package com.bankmirror.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bankmirror.app.core.FinanceEngine
import com.bankmirror.app.data.AppLanguage
import com.bankmirror.app.data.CreditCardXRayTopic
import com.bankmirror.app.data.LoanCategory
import com.bankmirror.app.data.LoanRiskLevel
import com.bankmirror.app.data.LoanTypeInfo
import com.bankmirror.app.data.LoanTypesCatalog
import com.bankmirror.app.data.LocalizedStrings
import com.bankmirror.app.theme.BrutalColors
import com.bankmirror.app.theme.BrutalDimens
import com.bankmirror.app.theme.BrutalTextStyles
import com.bankmirror.app.ui.components.BrutalBadge
import com.bankmirror.app.ui.components.BrutalButton
import com.bankmirror.app.ui.components.BrutalCard
import com.bankmirror.app.ui.components.BrutalChip
import com.bankmirror.app.ui.components.BrutalMetricBox
import com.bankmirror.app.ui.components.BrutalSectionHeader
import com.bankmirror.app.ui.components.BrutalSegmentedTabs
import com.bankmirror.app.ui.components.BrutalTextField
import com.bankmirror.app.viewmodel.AuditUiState
import com.bankmirror.app.viewmodel.CreditCardSimUiState
import com.bankmirror.app.viewmodel.KfsAuditorUiState
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToInt

@Composable
fun AuditScreen(
    state: AuditUiState,
    language: AppLanguage,
    onSelectSubTab: (Int) -> Unit,
    onUpdateKfsFields: (
        principal: String,
        tenureMonths: String,
        claimedRatePercent: String,
        processingFee: String,
        insuranceAddOn: String,
        prepaymentPenaltyPercent: String,
        coolingOffDays: String,
        lenderName: String
    ) -> Unit,
    onLoadSampleKfs: () -> Unit,
    onKfsRawTextChange: (String) -> Unit,
    onParsePastedKfs: () -> Unit,
    onImportKfsPdf: (Uri) -> Unit,
    onToggleRbiFlag: (Int) -> Unit,
    onSelectLoanCategory: (LoanCategory) -> Unit,
    onLoanSearchQueryChange: (String) -> Unit,
    onUpdateCreditCardSim: (
        balanceRupees: BigDecimal,
        aprPercent: BigDecimal,
        slowPaymentRupees: BigDecimal,
        aggressivePaymentRupees: BigDecimal,
        horizonYears: Int
    ) -> Unit
) {
    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) onImportKfsPdf(uri)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BrutalColors.Canvas),
        contentPadding = PaddingValues(BrutalDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(BrutalDimens.SectionSpacing)
    ) {
        item {
            BrutalSectionHeader(
                kicker = "PILLAR 02 // BEFORE YOU SIGN",
                title = LocalizedStrings.pillarAuditTitle(language)
            )
        }

        item {
            BrutalSegmentedTabs(
                tabs = listOf(
                    LocalizedStrings.auditTabKfs(language),
                    LocalizedStrings.auditTabLoans(language),
                    LocalizedStrings.auditTabCard(language)
                ),
                selectedIndex = state.selectedSubTab,
                onSelect = onSelectSubTab
            )
        }

        when (state.selectedSubTab) {
            0 -> {
                item {
                    KfsQuickActionsCard(
                        kfs = state.kfs,
                        onLoadSample = onLoadSampleKfs,
                        onPickPdf = { pdfPicker.launch(arrayOf("application/pdf")) },
                        onRawTextChange = onKfsRawTextChange,
                        onParseRawText = onParsePastedKfs
                    )
                }
                item {
                    KfsVerdictCard(kfs = state.kfs)
                }
                item {
                    KfsInputFormCard(
                        kfs = state.kfs,
                        onUpdate = onUpdateKfsFields
                    )
                }
                item {
                    RbiDigitalLendingChecklistCard(
                        kfs = state.kfs,
                        onToggleFlag = onToggleRbiFlag
                    )
                }
            }

            1 -> {
                item {
                    LoanEncyclopediaFilterCard(
                        selectedCategory = state.selectedLoanCategory,
                        searchQuery = state.loanSearchQuery,
                        onSelectCategory = onSelectLoanCategory,
                        onSearchQueryChange = onLoanSearchQueryChange
                    )
                }

                val filteredLoans = LoanTypesCatalog.loanTypes.filter { loan ->
                    val categoryOk = state.selectedLoanCategory == LoanCategory.ALL ||
                        loan.category == state.selectedLoanCategory
                    val q = state.loanSearchQuery.trim()
                    val queryOk = q.isEmpty() ||
                        loan.name.contains(q, ignoreCase = true) ||
                        loan.subtitle.contains(q, ignoreCase = true) ||
                        loan.keyMechanics.contains(q, ignoreCase = true) ||
                        loan.whatYouPledge.contains(q, ignoreCase = true)
                    categoryOk && queryOk
                }

                items(filteredLoans, key = { it.id }) { loan ->
                    LoanEncyclopediaCard(loan = loan)
                }
            }

            else -> {
                item {
                    CreditCardPayoffSimulatorCard(
                        simState = state.cardSim,
                        onUpdate = onUpdateCreditCardSim
                    )
                }
                item {
                    Text(
                        text = "CREDIT CARD X-RAY — 6 RULES BANKS DON'T HIGHLIGHT",
                        style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Ink)
                    )
                }
                items(LoanTypesCatalog.creditCardXRayTopics, key = { it.id }) { topic ->
                    CreditCardXRayCard(topic = topic)
                }
            }
        }
    }
}

// =============================================================================
// SUB-TAB 0: KFS / LOAN AUDITOR
// =============================================================================

@Composable
private fun KfsQuickActionsCard(
    kfs: KfsAuditorUiState,
    onLoadSample: () -> Unit,
    onPickPdf: () -> Unit,
    onRawTextChange: (String) -> Unit,
    onParseRawText: () -> Unit
) {
    var showPasteBox by remember { mutableStateOf(false) }

    BrutalCard {
        Text(
            text = "KFS / LOAN OFFER IMPORT (100% ON-DEVICE)",
            style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Primary)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Load a sample digital loan offer, import a Key Fact Statement PDF locally, or paste KFS text to auto-fill and calculate the True Effective APR.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalButton(
                text = "Load Sample KFS",
                onClick = onLoadSample,
                modifier = Modifier.weight(1f),
                containerColor = BrutalColors.Primary,
                icon = Icons.Filled.Description,
                compact = true
            )
            BrutalButton(
                text = if (kfs.isImportingPdf) "Reading..." else "Import KFS PDF",
                onClick = onPickPdf,
                modifier = Modifier.weight(1f),
                containerColor = BrutalColors.Ink,
                contentColor = Color.White,
                icon = Icons.Filled.PictureAsPdf,
                enabled = !kfs.isImportingPdf,
                compact = true
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        BrutalChip(
            text = if (showPasteBox) "Hide KFS Text Paste Box" else "Paste KFS Text Manually",
            onClick = { showPasteBox = !showPasteBox },
            selected = showPasteBox
        )

        if (showPasteBox) {
            Spacer(modifier = Modifier.height(8.dp))
            BrutalTextField(
                value = kfs.kfsRawText,
                onValueChange = onRawTextChange,
                placeholder = "Paste Key Fact Statement text (Loan Amount, Tenure, Interest Rate, Processing Fee, Cooling-off Period)...",
                singleLine = false,
                minLines = 4,
                maxLines = 8,
                monospace = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            BrutalButton(
                text = "Auto-Fill From Pasted Text",
                onClick = onParseRawText,
                containerColor = BrutalColors.Safe,
                compact = true
            )
        }

        if (!kfs.pdfImportStatus.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = kfs.pdfImportStatus,
                style = BrutalTextStyles.MonoSmall.copy(color = BrutalColors.Primary)
            )
        }
    }
}

@Composable
private fun KfsVerdictCard(kfs: KfsAuditorUiState) {
    val result = kfs.auditResult
    if (!result.isValid) {
        BrutalCard(backgroundColor = BrutalColors.TrapBg) {
            Text(
                text = "CHECK LOAN INPUTS",
                style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Trap)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = result.errorMessage ?: "Enter valid principal, tenure, and fees to audit.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        return
    }

    val spread = result.hiddenSpreadPercent
    val (spreadColor, spreadBg, verdictLabel) = when {
        spread > BigDecimal("4.00") -> Triple(BrutalColors.Trap, BrutalColors.TrapBg, "HIGH HIDDEN FEE SPREAD")
        spread > BigDecimal("1.00") -> Triple(BrutalColors.Warning, BrutalColors.WarningBg, "MODERATE FEE SPREAD")
        else -> Triple(BrutalColors.Safe, BrutalColors.SafeBg, "CLEAN / LOW SPREAD")
    }

    BrutalCard(backgroundColor = BrutalColors.Surface) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TRUE EFFECTIVE APR AUDIT",
                style = BrutalTextStyles.Kicker
            )
            BrutalBadge(
                text = verdictLabel,
                accentColor = spreadColor,
                backgroundColor = spreadBg
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Claimed Rate vs True Effective APR vs Hidden Spread
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalMetricBox(
                label = "CLAIMED RATE",
                value = FinanceEngine.formatPercent(result.claimedRatePercent),
                modifier = Modifier.weight(1f),
                backgroundColor = BrutalColors.Canvas
            )
            BrutalMetricBox(
                label = "TRUE EFFECTIVE APR",
                value = FinanceEngine.formatPercent(result.trueEffectiveAprPercent),
                modifier = Modifier.weight(1.1f),
                valueColor = spreadColor,
                backgroundColor = spreadBg
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(spreadBg)
                .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HIDDEN APR SPREAD (NEWTON-RAPHSON IRR)",
                    style = BrutalTextStyles.Kicker.copy(color = spreadColor)
                )
                Text(
                    text = "Compounded Annual Yield: ${FinanceEngine.formatPercent(result.compoundedAnnualYieldPercent)}",
                    style = BrutalTextStyles.MonoSmall.copy(color = BrutalColors.Ink)
                )
            }
            Text(
                text = "+${FinanceEngine.formatPercent(spread.max(BigDecimal.ZERO))}",
                style = BrutalTextStyles.MonoHero.copy(color = spreadColor)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2x2 Rupee Metrics Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalMetricBox(
                label = "MONTHLY EMI",
                value = FinanceEngine.formatInr(result.monthlyEmi, includePaise = true),
                modifier = Modifier.weight(1f)
            )
            BrutalMetricBox(
                label = "NET DISBURSED",
                value = FinanceEngine.formatInr(result.netDisbursedAmount),
                modifier = Modifier.weight(1f),
                valueColor = BrutalColors.Primary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalMetricBox(
                label = "UPFRONT DEDUCTIONS",
                value = FinanceEngine.formatInr(result.totalUpfrontDeductions),
                modifier = Modifier.weight(1f),
                valueColor = if (result.totalUpfrontDeductions > BigDecimal.ZERO) BrutalColors.Trap else BrutalColors.Safe
            )
            BrutalMetricBox(
                label = "TOTAL INTEREST",
                value = FinanceEngine.formatInr(result.totalInterestPayable),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        BrutalMetricBox(
            label = "TOTAL COST OF CREDIT (INTEREST + UPFRONT FEES)",
            value = FinanceEngine.formatInr(result.totalCostOfCredit),
            subtitle = "Total repaid over ${kfs.tenureMonths} mos: ${FinanceEngine.formatInr(result.totalRepayment)}",
            backgroundColor = BrutalColors.Canvas
        )

        if (result.prepaymentPenaltyOnHalfPrincipal > BigDecimal.ZERO) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Prepayment Alert: Closing half the principal early would cost ~${FinanceEngine.formatInr(result.prepaymentPenaltyOnHalfPrincipal)} (+ 18% GST). Note: RBI bans foreclosure penalty on individual floating-rate home loans.",
                style = MaterialTheme.typography.bodySmall.copy(color = BrutalColors.Warning, fontWeight = FontWeight.SemiBold)
            )
        }
    }
}

@Composable
private fun KfsInputFormCard(
    kfs: KfsAuditorUiState,
    onUpdate: (String, String, String, String, String, String, String, String) -> Unit
) {
    BrutalCard {
        Text(
            text = "LOAN TERMS (EDIT LIVE)",
            style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Ink)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalTextField(
                value = kfs.principal,
                onValueChange = {
                    onUpdate(it, kfs.tenureMonths, kfs.claimedRatePercent, kfs.processingFee, kfs.insuranceAddOn, kfs.prepaymentPenaltyPercent, kfs.coolingOffDays, kfs.lenderName)
                },
                label = "Principal (₹)",
                prefix = "₹",
                monospace = true,
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1.2f)
            )
            BrutalTextField(
                value = kfs.tenureMonths,
                onValueChange = {
                    onUpdate(kfs.principal, it, kfs.claimedRatePercent, kfs.processingFee, kfs.insuranceAddOn, kfs.prepaymentPenaltyPercent, kfs.coolingOffDays, kfs.lenderName)
                },
                label = "Tenure",
                suffix = "mos",
                monospace = true,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(0.8f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalTextField(
                value = kfs.claimedRatePercent,
                onValueChange = {
                    onUpdate(kfs.principal, kfs.tenureMonths, it, kfs.processingFee, kfs.insuranceAddOn, kfs.prepaymentPenaltyPercent, kfs.coolingOffDays, kfs.lenderName)
                },
                label = "Claimed Rate (%)",
                suffix = "%",
                monospace = true,
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
            BrutalTextField(
                value = kfs.prepaymentPenaltyPercent,
                onValueChange = {
                    onUpdate(kfs.principal, kfs.tenureMonths, kfs.claimedRatePercent, kfs.processingFee, kfs.insuranceAddOn, it, kfs.coolingOffDays, kfs.lenderName)
                },
                label = "Prepayment Penalty",
                suffix = "%",
                monospace = true,
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalTextField(
                value = kfs.processingFee,
                onValueChange = {
                    onUpdate(kfs.principal, kfs.tenureMonths, kfs.claimedRatePercent, it, kfs.insuranceAddOn, kfs.prepaymentPenaltyPercent, kfs.coolingOffDays, kfs.lenderName)
                },
                label = "Processing Fee (₹)",
                prefix = "₹",
                monospace = true,
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
            BrutalTextField(
                value = kfs.insuranceAddOn,
                onValueChange = {
                    onUpdate(kfs.principal, kfs.tenureMonths, kfs.claimedRatePercent, kfs.processingFee, it, kfs.prepaymentPenaltyPercent, kfs.coolingOffDays, kfs.lenderName)
                },
                label = "Insurance / Add-on",
                prefix = "₹",
                monospace = true,
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalTextField(
                value = kfs.coolingOffDays,
                onValueChange = {
                    onUpdate(kfs.principal, kfs.tenureMonths, kfs.claimedRatePercent, kfs.processingFee, kfs.insuranceAddOn, kfs.prepaymentPenaltyPercent, it, kfs.lenderName)
                },
                label = "Cooling-Off",
                suffix = "days",
                monospace = true,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(0.75f)
            )
            BrutalTextField(
                value = kfs.lenderName,
                onValueChange = {
                    onUpdate(kfs.principal, kfs.tenureMonths, kfs.claimedRatePercent, kfs.processingFee, kfs.insuranceAddOn, kfs.prepaymentPenaltyPercent, kfs.coolingOffDays, it)
                },
                label = "Regulated Entity / Lender Name",
                placeholder = "e.g. HDFC Bank / NBFC Name",
                modifier = Modifier.weight(1.25f)
            )
        }
    }
}

@Composable
private fun RbiDigitalLendingChecklistCard(
    kfs: KfsAuditorUiState,
    onToggleFlag: (Int) -> Unit
) {
    val checklist = kfs.checklist
    val allPassed = checklist.passCount == 4

    BrutalCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "RBI DIGITAL LENDING CHECKLIST",
                    style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Ink)
                )
                Text(
                    text = "Tap any row to verify/toggle against your KFS",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            BrutalBadge(
                text = "${checklist.passCount}/4 PASS",
                accentColor = if (allPassed) BrutalColors.Safe else BrutalColors.Warning,
                backgroundColor = if (allPassed) BrutalColors.SafeBg else BrutalColors.WarningBg
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val items = listOf(
            Triple(
                "Regulated Entity (Bank / NBFC) Named",
                "Apps cannot lend on their own—the actual RBI-registered bank/NBFC must be clearly disclosed.",
                checklist.regulatedEntityNamed
            ),
            Triple(
                "Cooling-Off / Look-Up Period Stated",
                "RBI requires a board-approved exit window (min 1–3 days) to cancel the loan by repaying principal + proportionate APR without penalty.",
                checklist.coolingOffStated
            ),
            Triple(
                "Grievance Redressal Officer Included",
                "KFS must name the Nodal Grievance Officer, phone/email, and RBI CMS Ombudsman escalation path.",
                checklist.grievanceOfficerIncluded
            ),
            Triple(
                "Upfront Fees Clearly Itemized",
                "Every rupee of processing fee, stamp duty, and optional insurance must be broken down before disbursal.",
                checklist.upfrontFeesItemized
            )
        )

        items.forEachIndexed { idx, (title, subtitle, passed) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(if (passed) BrutalColors.SafeBg else BrutalColors.WarningBg)
                    .border(BrutalDimens.ThinBorderWidth, BrutalColors.Ink)
                    .clickable { onToggleFlag(idx) }
                    .padding(10.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (passed) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                    contentDescription = null,
                    tint = if (passed) BrutalColors.Safe else BrutalColors.Warning,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        BrutalBadge(
                            text = if (passed) "PASS" else "WARN",
                            accentColor = if (passed) BrutalColors.Safe else BrutalColors.Warning,
                            backgroundColor = BrutalColors.Surface
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = BrutalColors.Ink)
                    )
                }
            }
        }
    }
}

// =============================================================================
// SUB-TAB 1: LOAN TYPES ENCYCLOPEDIA
// =============================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LoanEncyclopediaFilterCard(
    selectedCategory: LoanCategory,
    searchQuery: String,
    onSelectCategory: (LoanCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit
) {
    BrutalCard(shadowOffset = BrutalDimens.SmallShadowOffset) {
        Text(
            text = "INDIAN LOAN ENCYCLOPEDIA (6 CORE TYPES)",
            style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Ink)
        )
        Spacer(modifier = Modifier.height(8.dp))
        BrutalTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = "Search Home, Gold, Moratorium, Hypothecation, FD lien...",
            singleLine = true
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LoanCategory.entries.forEach { category ->
                BrutalChip(
                    text = category.label,
                    onClick = { onSelectCategory(category) },
                    selected = category == selectedCategory,
                    selectedColor = BrutalColors.Primary
                )
            }
        }
    }
}

@Composable
private fun LoanEncyclopediaCard(loan: LoanTypeInfo) {
    val (riskColor, riskBg) = when (loan.riskLevel) {
        LoanRiskLevel.HIGH -> BrutalColors.Trap to BrutalColors.TrapBg
        LoanRiskLevel.MEDIUM -> BrutalColors.Warning to BrutalColors.WarningBg
        LoanRiskLevel.LOW -> BrutalColors.Safe to BrutalColors.SafeBg
    }

    BrutalCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = loan.name, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = loan.subtitle,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            BrutalBadge(
                text = loan.riskLevel.label,
                accentColor = riskColor,
                backgroundColor = riskBg
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Typical Rate Band: ${loan.typicalRateBand}",
            style = BrutalTextStyles.MonoCode.copy(color = BrutalColors.Primary)
        )

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(thickness = 1.5.dp, color = BrutalColors.Ink)
        Spacer(modifier = Modifier.height(10.dp))

        Text(text = "TYPICAL RISK", style = BrutalTextStyles.Kicker.copy(color = riskColor))
        Spacer(modifier = Modifier.height(3.dp))
        Text(text = loan.typicalRisk, style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "WHAT YOU PLEDGE", style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Ink))
        Spacer(modifier = Modifier.height(3.dp))
        Text(text = loan.whatYouPledge, style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(10.dp))
        Text(text = "HIDDEN CHARGES TO WATCH", style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Trap))
        Spacer(modifier = Modifier.height(4.dp))
        loan.hiddenChargesToWatch.forEach { charge ->
            Text(
                text = "• $charge",
                style = MaterialTheme.typography.bodySmall.copy(color = BrutalColors.Ink),
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = loan.keyMechanics,
            style = MaterialTheme.typography.bodySmall.copy(color = BrutalColors.MutedInk)
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrutalColors.PrimaryBg)
                .border(BrutalDimens.ThinBorderWidth, BrutalColors.Ink)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.QuestionAnswer,
                contentDescription = null,
                tint = BrutalColors.Primary,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = "ONE QUESTION TO ASK THE BANK",
                    style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Primary)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "\"${loan.oneQuestionToAskBank}\"",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

// =============================================================================
// SUB-TAB 2: CREDIT CARD X-RAY & INTERACTIVE PAYOFF SIMULATOR
// =============================================================================

@Composable
private fun CreditCardPayoffSimulatorCard(
    simState: CreditCardSimUiState,
    onUpdate: (BigDecimal, BigDecimal, BigDecimal, BigDecimal, Int) -> Unit
) {
    val sim = simState.simulation

    BrutalCard {
        Text(
            text = "INTERACTIVE CREDIT CARD PAYOFF SIMULATOR",
            style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Primary)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Compare paying slowly vs. aggressively on a revolving credit card balance.",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Native Compose Canvas Line Chart
        PayoffCurveCanvas(simulation = sim)

        if (sim.slowDebtGrowing) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrutalColors.TrapBg)
                    .border(BrutalDimens.ThinBorderWidth, BrutalColors.Ink)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = BrutalColors.Trap,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Debt Spiral Alert: Slow payment (${FinanceEngine.formatInr(sim.slowMonthlyPayment)}) doesn't cover Month-1 interest (${FinanceEngine.formatInr(sim.month1InterestBurn)}) — your balance grows every month!",
                    style = MaterialTheme.typography.bodySmall.copy(color = BrutalColors.Trap, fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Key Metrics: Month-1 Interest Burn, Slow Balance After Horizon, Estimated Months to Zero
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalMetricBox(
                label = "MONTH-1 INTEREST BURN",
                value = FinanceEngine.formatInr(sim.month1InterestBurn),
                modifier = Modifier.weight(1f),
                valueColor = BrutalColors.Trap,
                backgroundColor = BrutalColors.TrapBg
            )
            BrutalMetricBox(
                label = "SLOW BAL @ YR ${simState.horizonYears}",
                value = FinanceEngine.formatInr(sim.slowBalanceAfterHorizon),
                modifier = Modifier.weight(1f),
                valueColor = if (sim.slowBalanceAfterHorizon > BigDecimal.ZERO) BrutalColors.Trap else BrutalColors.Safe
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalMetricBox(
                label = "SLOW MONTHS TO ZERO",
                value = formatMonthsToZero(sim.slowMonthsToZero, sim.slowDebtGrowing),
                subtitle = "Interest in ${simState.horizonYears}y: ${FinanceEngine.formatInr(sim.slowTotalInterestInHorizon)}",
                modifier = Modifier.weight(1f),
                valueColor = BrutalColors.Trap
            )
            BrutalMetricBox(
                label = "AGGRESSIVE TO ZERO",
                value = formatMonthsToZero(sim.aggressiveMonthsToZero, sim.aggressiveDebtGrowing),
                subtitle = "Interest in ${simState.horizonYears}y: ${FinanceEngine.formatInr(sim.aggressiveTotalInterestInHorizon)}",
                modifier = Modifier.weight(1f),
                valueColor = BrutalColors.Safe,
                backgroundColor = BrutalColors.SafeBg
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 5 Interactive Sliders (UI Float -> clean stepped BigDecimal inside ViewModel)
        BrutalSliderRow(
            label = "Card Balance",
            valueText = FinanceEngine.formatInr(simState.balanceRupees),
            value = simState.balanceRupees.toFloat(),
            valueRange = 10000f..300000f,
            steps = 57,
            accentColor = BrutalColors.Primary,
            onValueChange = { raw ->
                val snapped = ((raw / 5000f).roundToInt() * 5000).coerceIn(10000, 300000)
                onUpdate(
                    BigDecimal(snapped),
                    simState.aprPercent,
                    simState.slowPaymentRupees,
                    simState.aggressivePaymentRupees,
                    simState.horizonYears
                )
            }
        )

        BrutalSliderRow(
            label = "Card APR",
            valueText = "${simState.aprPercent.toPlainString()}% p.a.",
            value = simState.aprPercent.toFloat(),
            valueRange = 18f..48f,
            steps = 29,
            accentColor = BrutalColors.Trap,
            onValueChange = { raw ->
                val snapped = raw.roundToInt().coerceIn(18, 48)
                onUpdate(
                    simState.balanceRupees,
                    BigDecimal(snapped),
                    simState.slowPaymentRupees,
                    simState.aggressivePaymentRupees,
                    simState.horizonYears
                )
            }
        )

        BrutalSliderRow(
            label = "Slow Monthly Payment",
            valueText = FinanceEngine.formatInr(simState.slowPaymentRupees),
            value = simState.slowPaymentRupees.toFloat(),
            valueRange = 500f..25000f,
            steps = 48,
            accentColor = BrutalColors.Trap,
            onValueChange = { raw ->
                val snapped = ((raw / 500f).roundToInt() * 500).coerceIn(500, 25000)
                onUpdate(
                    simState.balanceRupees,
                    simState.aprPercent,
                    BigDecimal(snapped),
                    simState.aggressivePaymentRupees,
                    simState.horizonYears
                )
            }
        )

        BrutalSliderRow(
            label = "Aggressive Monthly Payment",
            valueText = FinanceEngine.formatInr(simState.aggressivePaymentRupees),
            value = simState.aggressivePaymentRupees.toFloat(),
            valueRange = 2000f..60000f,
            steps = 57,
            accentColor = BrutalColors.Safe,
            onValueChange = { raw ->
                val snapped = ((raw / 1000f).roundToInt() * 1000).coerceIn(2000, 60000)
                onUpdate(
                    simState.balanceRupees,
                    simState.aprPercent,
                    simState.slowPaymentRupees,
                    BigDecimal(snapped),
                    simState.horizonYears
                )
            }
        )

        BrutalSliderRow(
            label = "Time Horizon",
            valueText = "${simState.horizonYears} Year${if (simState.horizonYears > 1) "s" else ""} (${simState.horizonYears * 12} mos)",
            value = simState.horizonYears.toFloat(),
            valueRange = 1f..5f,
            steps = 3,
            accentColor = BrutalColors.Ink,
            onValueChange = { raw ->
                val snapped = raw.roundToInt().coerceIn(1, 5)
                onUpdate(
                    simState.balanceRupees,
                    simState.aprPercent,
                    simState.slowPaymentRupees,
                    simState.aggressivePaymentRupees,
                    snapped
                )
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Mandatory inline assumption note
        Text(
            text = "Illustrative simulation assuming compounding monthly interest (APR/12) with no new spends and excluding GST on interest charges.",
            style = MaterialTheme.typography.bodySmall.copy(
                color = BrutalColors.MutedInk,
                fontSize = 11.sp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .background(BrutalColors.Canvas)
                .border(1.dp, BrutalColors.Ink)
                .padding(8.dp)
        )
    }
}

@Composable
private fun PayoffCurveCanvas(simulation: FinanceEngine.CreditCardPayoffSimulation) {
    val slowPoints = simulation.slowSeries
    val aggPoints = simulation.aggressiveSeries
    val maxBalanceBd = (slowPoints.map { it.remainingBalance } + aggPoints.map { it.remainingBalance })
        .maxOrNull()
        ?.max(BigDecimal("1000")) ?: BigDecimal("100000")
    val halfBalanceBd = maxBalanceBd.divide(BigDecimal("2"), 0, RoundingMode.HALF_UP)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BrutalColors.Canvas)
            .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
            .padding(10.dp)
    ) {
        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(color = BrutalColors.Trap, label = "Slow Payment Balance")
            LegendItem(color = BrutalColors.Safe, label = "Aggressive Balance")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Y-axis rupee labels
            Column(
                modifier = Modifier
                    .height(170.dp)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(text = compactInr(maxBalanceBd), style = BrutalTextStyles.MonoSmall.copy(fontSize = 10.sp))
                Text(text = compactInr(halfBalanceBd), style = BrutalTextStyles.MonoSmall.copy(fontSize = 10.sp))
                Text(text = "₹0", style = BrutalTextStyles.MonoSmall.copy(fontSize = 10.sp))
            }

            // Line Chart Canvas
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(170.dp)
                    .background(BrutalColors.Surface)
                    .border(1.5.dp, BrutalColors.Ink)
                    .padding(8.dp)
            ) {
                val w = size.width
                val h = size.height
                val maxY = maxBalanceBd.toFloat().coerceAtLeast(1f)
                val maxMonth = simulation.horizonMonths.coerceAtLeast(1).toFloat()

                // Horizontal dashed gridlines
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                listOf(0f, 0.5f, 1f).forEach { frac ->
                    val y = h * frac
                    drawLine(
                        color = Color(0xFFD4D4CC),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 2f,
                        pathEffect = dashEffect
                    )
                }

                fun buildPath(points: List<FinanceEngine.PayoffPoint>): Path {
                    val path = Path()
                    points.forEachIndexed { index, pt ->
                        val x = (pt.month / maxMonth) * w
                        val y = h - (pt.remainingBalance.toFloat() / maxY).coerceIn(0f, 1f) * h
                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    return path
                }

                if (slowPoints.size >= 2) {
                    val slowPath = buildPath(slowPoints)
                    drawPath(
                        path = slowPath,
                        color = BrutalColors.Trap,
                        style = Stroke(
                            width = 6f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    val lastSlow = slowPoints.last()
                    drawCircle(
                        color = BrutalColors.Trap,
                        radius = 7f,
                        center = Offset(
                            w,
                            h - (lastSlow.remainingBalance.toFloat() / maxY).coerceIn(0f, 1f) * h
                        )
                    )
                }

                if (aggPoints.size >= 2) {
                    val aggPath = buildPath(aggPoints)
                    drawPath(
                        path = aggPath,
                        color = BrutalColors.Safe,
                        style = Stroke(
                            width = 6f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    val lastAgg = aggPoints.last()
                    drawCircle(
                        color = BrutalColors.Safe,
                        radius = 7f,
                        center = Offset(
                            w,
                            h - (lastAgg.remainingBalance.toFloat() / maxY).coerceIn(0f, 1f) * h
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // X-axis horizon ticks
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 46.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Mo 0", style = BrutalTextStyles.MonoSmall.copy(fontSize = 10.sp))
            Text(text = "Mo ${simulation.horizonMonths / 2}", style = BrutalTextStyles.MonoSmall.copy(fontSize = 10.sp))
            Text(text = "Mo ${simulation.horizonMonths}", style = BrutalTextStyles.MonoSmall.copy(fontSize = 10.sp))
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color)
                .border(1.dp, BrutalColors.Ink)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp)
        )
    }
}

@Composable
private fun BrutalSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    accentColor: Color,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.labelLarge)
            Text(
                text = valueText,
                style = BrutalTextStyles.MonoCode.copy(color = accentColor)
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = BrutalColors.SurfaceAlt
            )
        )
    }
}

@Composable
private fun CreditCardXRayCard(topic: CreditCardXRayTopic) {
    val accent = if (topic.isTrapAlert) BrutalColors.Trap else BrutalColors.Primary
    val bg = if (topic.isTrapAlert) BrutalColors.TrapBg else BrutalColors.PrimaryBg

    BrutalCard(shadowOffset = BrutalDimens.SmallShadowOffset) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = topic.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            BrutalBadge(
                text = topic.tag,
                accentColor = accent,
                backgroundColor = bg
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = topic.plainSummary,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrutalColors.Canvas)
                .border(1.dp, BrutalColors.Ink)
                .padding(10.dp)
        ) {
            Text(text = "REAL EXAMPLE", style = BrutalTextStyles.Kicker)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = topic.realExample,
                style = BrutalTextStyles.MonoSmall.copy(color = BrutalColors.Ink)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Smart Rule: ${topic.smartRule}",
            style = MaterialTheme.typography.bodySmall.copy(
                color = BrutalColors.Safe,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

private fun formatMonthsToZero(months: Int?, growing: Boolean): String = when {
    growing -> "Never (grows)"
    months == null -> "> 360 mos"
    months == 0 -> "0 mos"
    else -> "$months mos"
}

private fun compactInr(amount: BigDecimal): String {
    val lakh = BigDecimal("100000")
    val thousand = BigDecimal("1000")
    return when {
        amount >= lakh -> "₹${amount.divide(lakh, 1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()}L"
        amount >= thousand -> "₹${amount.divide(thousand, 0, RoundingMode.HALF_UP).toPlainString()}k"
        else -> "₹${amount.setScale(0, RoundingMode.HALF_UP).toPlainString()}"
    }
}
