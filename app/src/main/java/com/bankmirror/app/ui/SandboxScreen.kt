package com.bankmirror.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bankmirror.app.core.FinanceEngine
import com.bankmirror.app.data.AppLanguage
import com.bankmirror.app.data.LocalizedStrings
import com.bankmirror.app.data.SandboxScenarioId
import com.bankmirror.app.data.SandboxScenarioMeta
import com.bankmirror.app.data.SandboxScenarios
import com.bankmirror.app.data.ScenarioOutcome
import com.bankmirror.app.theme.BrutalColors
import com.bankmirror.app.theme.BrutalDimens
import com.bankmirror.app.theme.BrutalTextStyles
import com.bankmirror.app.ui.components.BrutalBadge
import com.bankmirror.app.ui.components.BrutalButton
import com.bankmirror.app.ui.components.BrutalCard
import com.bankmirror.app.ui.components.BrutalChip
import com.bankmirror.app.ui.components.BrutalMetricBox
import com.bankmirror.app.ui.components.BrutalSectionHeader
import com.bankmirror.app.viewmodel.SandboxUiState
import java.math.BigDecimal
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SandboxScreen(
    state: SandboxUiState,
    language: AppLanguage,
    onSelectScenario: (SandboxScenarioId) -> Unit,
    onUpdateMabDays: (Int) -> Unit,
    onSubmitMabChoice: (Boolean) -> Unit,
    onToggleMadMode: (Boolean) -> Unit,
    onStepMadMonth: () -> Unit,
    onResetMadMonths: () -> Unit,
    onSubmitMadChoice: () -> Unit,
    onSubmitUpiChoice: (Boolean) -> Unit,
    onToggleDarkPatternInsurance: (Boolean) -> Unit,
    onSubmitDarkPatternCheckout: () -> Unit,
    onSubmitKycChoice: (Boolean) -> Unit,
    onResetSandbox: () -> Unit
) {
    val activeId = state.activeScenario ?: SandboxScenarioId.MAB_SHORTFALL
    val activeMeta = SandboxScenarios.all.first { it.id == activeId }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BrutalColors.Canvas),
        contentPadding = PaddingValues(BrutalDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(BrutalDimens.SectionSpacing)
    ) {
        item {
            BrutalSectionHeader(
                kicker = "PILLAR 03 // PRACTICE BANK SANDBOX",
                title = LocalizedStrings.pillarSandboxTitle(language)
            )
        }

        // Mock Bank Balance & Local Persisted Score Card
        item {
            BrutalCard(backgroundColor = BrutalColors.Surface) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalanceWallet,
                            contentDescription = null,
                            tint = BrutalColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "MOCK SAVINGS ACCOUNT (ZERO REAL RISK)",
                            style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Ink)
                        )
                    }
                    BrutalButton(
                        text = "Reset",
                        onClick = onResetSandbox,
                        modifier = Modifier.width(92.dp),
                        containerColor = BrutalColors.SurfaceAlt,
                        contentColor = BrutalColors.Ink,
                        icon = Icons.Filled.Refresh,
                        compact = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BrutalMetricBox(
                        label = "MOCK BALANCE",
                        value = FinanceEngine.formatInr(state.mockBalance, includePaise = true),
                        modifier = Modifier.weight(1.2f),
                        valueColor = if (state.mockBalance < BigDecimal("25000")) BrutalColors.Trap else BrutalColors.Safe,
                        backgroundColor = BrutalColors.Canvas
                    )
                    BrutalMetricBox(
                        label = "SCORE",
                        value = "${state.score}/100",
                        subtitle = "${state.passedCount}/5 traps beaten",
                        modifier = Modifier.weight(0.8f),
                        valueColor = BrutalColors.Primary
                    )
                }
            }
        }

        // 5 Interactive Scenario Selector Pills
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "CHOOSE A BANKING TRAP TO PRACTICE (5 SCENARIOS)",
                    style = BrutalTextStyles.Kicker
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SandboxScenarios.all.forEach { meta ->
                        val outcome = state.outcomes[meta.id] ?: ScenarioOutcome.UNPLAYED
                        val statusPrefix = when (outcome) {
                            ScenarioOutcome.PASSED -> "✓ "
                            ScenarioOutcome.FAILED -> "✕ "
                            ScenarioOutcome.UNPLAYED -> ""
                        }
                        val selectedColor = when (outcome) {
                            ScenarioOutcome.PASSED -> BrutalColors.Safe
                            ScenarioOutcome.FAILED -> BrutalColors.Trap
                            ScenarioOutcome.UNPLAYED -> BrutalColors.Primary
                        }
                        BrutalChip(
                            text = "${statusPrefix}${meta.id.order}. ${meta.title}",
                            onClick = { onSelectScenario(meta.id) },
                            selected = meta.id == activeId,
                            selectedColor = selectedColor
                        )
                    }
                }
            }
        }

        // Active Interactive Scenario Stage
        item {
            val outcome = state.outcomes[activeId] ?: ScenarioOutcome.UNPLAYED
            when (activeId) {
                SandboxScenarioId.MAB_SHORTFALL -> MabShortfallScenarioCard(
                    meta = activeMeta,
                    state = state,
                    outcome = outcome,
                    onUpdateDays = onUpdateMabDays,
                    onSubmitChoice = onSubmitMabChoice
                )

                SandboxScenarioId.CC_MAD_TRAP -> CreditCardMadScenarioCard(
                    meta = activeMeta,
                    state = state,
                    outcome = outcome,
                    onToggleMode = onToggleMadMode,
                    onStepMonth = onStepMadMonth,
                    onResetMonths = onResetMadMonths,
                    onSubmit = onSubmitMadChoice
                )

                SandboxScenarioId.FAKE_UPI_COLLECT -> FakeUpiCollectScenarioCard(
                    meta = activeMeta,
                    outcome = outcome,
                    onSubmit = onSubmitUpiChoice
                )

                SandboxScenarioId.PRECHECKED_ADDON -> PreCheckedAddOnScenarioCard(
                    meta = activeMeta,
                    insuranceChecked = state.darkPatternInsuranceChecked,
                    outcome = outcome,
                    onToggleInsurance = onToggleDarkPatternInsurance,
                    onSubmit = onSubmitDarkPatternCheckout
                )

                SandboxScenarioId.FAKE_KYC_SMS -> FakeKycSmsScenarioCard(
                    meta = activeMeta,
                    outcome = outcome,
                    onSubmit = onSubmitKycChoice
                )
            }
        }

        // Instant Pass/Fail Feedback Card
        val currentOutcome = state.outcomes[activeId] ?: ScenarioOutcome.UNPLAYED
        if (currentOutcome != ScenarioOutcome.UNPLAYED) {
            item {
                val passed = currentOutcome == ScenarioOutcome.PASSED
                val feedbackText = if (state.latestFeedbackScenario == activeId && !state.latestFeedbackMessage.isNullOrBlank()) {
                    state.latestFeedbackMessage
                } else if (passed) {
                    activeMeta.passLesson
                } else {
                    activeMeta.failLesson
                }

                BrutalCard(
                    backgroundColor = if (passed) BrutalColors.SafeBg else BrutalColors.TrapBg
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (passed) Icons.Filled.GppGood else Icons.Filled.Dangerous,
                            contentDescription = null,
                            tint = if (passed) BrutalColors.Safe else BrutalColors.Trap,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (passed) "SCENARIO PASSED (+20 PTS)" else "TRAP TRIGGERED — TRY AGAIN!",
                            style = BrutalTextStyles.MonoCode.copy(
                                color = if (passed) BrutalColors.Safe else BrutalColors.Trap,
                                fontSize = 13.sp
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = feedbackText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = activeMeta.rbiProtectionNote,
                        style = MaterialTheme.typography.bodySmall.copy(color = BrutalColors.Ink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BrutalColors.Surface)
                            .border(1.dp, BrutalColors.Ink)
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScenarioHeader(meta: SandboxScenarioMeta, outcome: ScenarioOutcome) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${meta.numberTag} // ${meta.categoryTag}",
            style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Primary)
        )
        val (badgeText, badgeColor, badgeBg) = when (outcome) {
            ScenarioOutcome.PASSED -> Triple("PASSED", BrutalColors.Safe, BrutalColors.SafeBg)
            ScenarioOutcome.FAILED -> Triple("FAILED", BrutalColors.Trap, BrutalColors.TrapBg)
            ScenarioOutcome.UNPLAYED -> Triple("UNPLAYED", BrutalColors.MutedInk, BrutalColors.SurfaceAlt)
        }
        BrutalBadge(text = badgeText, accentColor = badgeColor, backgroundColor = badgeBg)
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(text = meta.title, style = MaterialTheme.typography.headlineSmall)
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = meta.shortPrompt,
        style = MaterialTheme.typography.bodyMedium.copy(color = BrutalColors.MutedInk)
    )
}

// -----------------------------------------------------------------------------
// SCENARIO 1: MAB SHORTFALL TRAP
// -----------------------------------------------------------------------------

@Composable
private fun MabShortfallScenarioCard(
    meta: SandboxScenarioMeta,
    state: SandboxUiState,
    outcome: ScenarioOutcome,
    onUpdateDays: (Int) -> Unit,
    onSubmitChoice: (Boolean) -> Unit
) {
    val pen = state.mabPenaltyPreview
    BrutalCard {
        ScenarioHeader(meta, outcome)

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.5.dp, color = BrutalColors.Ink)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Days balance sits at ₹5,000 (out of 30):", style = MaterialTheme.typography.labelLarge)
            Text(
                text = "${state.mabLowBalanceDays} days",
                style = BrutalTextStyles.MonoCode.copy(color = BrutalColors.Trap)
            )
        }
        Slider(
            value = state.mabLowBalanceDays.toFloat(),
            onValueChange = { onUpdateDays(it.roundToInt()) },
            valueRange = 1f..28f,
            steps = 26,
            colors = SliderDefaults.colors(
                thumbColor = BrutalColors.Primary,
                activeTrackColor = BrutalColors.Primary
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalMetricBox(
                label = "REQUIRED MAB",
                value = FinanceEngine.formatInr(pen.requiredMab),
                modifier = Modifier.weight(1f),
                backgroundColor = BrutalColors.Canvas
            )
            BrutalMetricBox(
                label = "ACHIEVED MAB",
                value = FinanceEngine.formatInr(pen.achievedMab),
                modifier = Modifier.weight(1f),
                valueColor = if (pen.shortfallAmount > BigDecimal.ZERO) BrutalColors.Trap else BrutalColors.Safe
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (pen.totalPenalty > BigDecimal.ZERO) BrutalColors.TrapBg else BrutalColors.SafeBg)
                .border(BrutalDimens.ThinBorderWidth, BrutalColors.Ink)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "Shortfall: ${FinanceEngine.formatInr(pen.shortfallAmount)} (${FinanceEngine.formatPercent(pen.shortfallPercent, 1)})",
                style = BrutalTextStyles.MonoCode
            )
            Text(
                text = "Base Penalty (6% slab): ${FinanceEngine.formatInr(pen.basePenalty, includePaise = true)}  +  18% GST: ${FinanceEngine.formatInr(pen.gstOnPenalty, includePaise = true)}",
                style = BrutalTextStyles.MonoSmall.copy(color = BrutalColors.Ink)
            )
            Text(
                text = "TOTAL MAB PENALTY: ${FinanceEngine.formatInr(pen.totalPenalty, includePaise = true)}",
                style = BrutalTextStyles.MonoValue.copy(color = if (pen.totalPenalty > BigDecimal.ZERO) BrutalColors.Trap else BrutalColors.Safe)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        BrutalButton(
            text = "Top Up Balance Now (Restore ₹10,000 Avg)",
            onClick = { onSubmitChoice(true) },
            containerColor = BrutalColors.Safe,
            icon = Icons.Filled.CheckCircle
        )
        Spacer(modifier = Modifier.height(8.dp))
        BrutalButton(
            text = "Ignore Until Month-End & Pay Penalty",
            onClick = { onSubmitChoice(false) },
            containerColor = BrutalColors.Surface,
            contentColor = BrutalColors.Trap
        )
    }
}

// -----------------------------------------------------------------------------
// SCENARIO 2: CREDIT CARD MAD TRAP
// -----------------------------------------------------------------------------

@Composable
private fun CreditCardMadScenarioCard(
    meta: SandboxScenarioMeta,
    state: SandboxUiState,
    outcome: ScenarioOutcome,
    onToggleMode: (Boolean) -> Unit,
    onStepMonth: () -> Unit,
    onResetMonths: () -> Unit,
    onSubmit: () -> Unit
) {
    BrutalCard {
        ScenarioHeader(meta, outcome)

        Spacer(modifier = Modifier.height(12.dp))

        // Toggle Pay Total Due vs Pay Minimum Due
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrutalChip(
                text = "Pay Total Due (₹20,000)",
                onClick = { onToggleMode(true) },
                selected = state.madPayTotalDueSelected,
                fillWidth = true,
                selectedColor = BrutalColors.Safe,
                modifier = Modifier.weight(1f)
            )
            BrutalChip(
                text = "Pay Minimum Due (5%)",
                onClick = { onToggleMode(false) },
                selected = !state.madPayTotalDueSelected,
                fillWidth = true,
                selectedColor = BrutalColors.Trap,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Step Forward Month-by-Month controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrutalButton(
                text = "Step Forward +1 Month (${state.madSimulatedMonths}/12)",
                onClick = onStepMonth,
                modifier = Modifier.weight(1.3f),
                containerColor = BrutalColors.Ink,
                contentColor = Color.White,
                enabled = state.madSimulatedMonths < 12,
                compact = true
            )
            BrutalButton(
                text = "Mo 1",
                onClick = onResetMonths,
                modifier = Modifier.weight(0.45f),
                containerColor = BrutalColors.SurfaceAlt,
                contentColor = BrutalColors.Ink,
                compact = true
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Monospace Month-by-Month Ledger Table
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrutalColors.Canvas)
                .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
                .padding(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("MO", style = BrutalTextStyles.MonoSmall.copy(fontWeight = FontWeight.Black), modifier = Modifier.weight(0.55f))
                Text("OPEN", style = BrutalTextStyles.MonoSmall.copy(fontWeight = FontWeight.Black), modifier = Modifier.weight(1f))
                Text("INT(42%)", style = BrutalTextStyles.MonoSmall.copy(fontWeight = FontWeight.Black), modifier = Modifier.weight(1f))
                Text("PAID", style = BrutalTextStyles.MonoSmall.copy(fontWeight = FontWeight.Black), modifier = Modifier.weight(1f))
                Text("CLOSE", style = BrutalTextStyles.MonoSmall.copy(fontWeight = FontWeight.Black), modifier = Modifier.weight(1f))
            }
            HorizontalDivider(thickness = 1.5.dp, color = BrutalColors.Ink, modifier = Modifier.padding(vertical = 4.dp))

            state.madSchedule.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                ) {
                    Text("M${row.month}", style = BrutalTextStyles.MonoSmall.copy(fontSize = 11.sp), modifier = Modifier.weight(0.55f))
                    Text(FinanceEngine.formatInr(row.openingBalance), style = BrutalTextStyles.MonoSmall.copy(fontSize = 11.sp), modifier = Modifier.weight(1f))
                    Text(
                        FinanceEngine.formatInr(row.interestCharged),
                        style = BrutalTextStyles.MonoSmall.copy(
                            fontSize = 11.sp,
                            color = if (row.interestCharged > BigDecimal.ZERO) BrutalColors.Trap else BrutalColors.Safe
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Text(FinanceEngine.formatInr(row.paymentMade), style = BrutalTextStyles.MonoSmall.copy(fontSize = 11.sp), modifier = Modifier.weight(1f))
                    Text(FinanceEngine.formatInr(row.closingBalance), style = BrutalTextStyles.MonoSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                }
            }

            val totalInterest = state.madSchedule.lastOrNull()?.cumulativeInterest ?: BigDecimal.ZERO
            val remaining = state.madSchedule.lastOrNull()?.closingBalance ?: BigDecimal.ZERO
            HorizontalDivider(thickness = 1.dp, color = BrutalColors.Ink, modifier = Modifier.padding(vertical = 6.dp))
            Text(
                text = "After ${state.madSimulatedMonths} mo(s): Interest Burned = ${FinanceEngine.formatInr(totalInterest)} • Still Owed = ${FinanceEngine.formatInr(remaining)}",
                style = BrutalTextStyles.MonoCode.copy(
                    fontSize = 11.sp,
                    color = if (totalInterest > BigDecimal.ZERO) BrutalColors.Trap else BrutalColors.Safe
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        BrutalButton(
            text = if (state.madPayTotalDueSelected) "Lock In: Pay Total Due" else "Lock In: Pay Minimum Due",
            onClick = onSubmit,
            containerColor = if (state.madPayTotalDueSelected) BrutalColors.Safe else BrutalColors.Primary
        )
    }
}

// -----------------------------------------------------------------------------
// SCENARIO 3: FAKE UPI COLLECT REQUEST
// -----------------------------------------------------------------------------

@Composable
private fun FakeUpiCollectScenarioCard(
    meta: SandboxScenarioMeta,
    outcome: ScenarioOutcome,
    onSubmit: (Boolean) -> Unit
) {
    BrutalCard {
        ScenarioHeader(meta, outcome)

        Spacer(modifier = Modifier.height(12.dp))

        // Mock UPI Collect Notification UI
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrutalColors.WarningBg)
                .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BrutalBadge(
                    text = "INCOMING COLLECT REQUEST",
                    accentColor = BrutalColors.Trap,
                    backgroundColor = BrutalColors.Surface,
                    icon = Icons.Filled.Warning
                )
                Text(text = "EXPIRES 04:52", style = BrutalTextStyles.MonoSmall.copy(color = BrutalColors.Trap))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "From: Rahul Verma (olx.buyer99@okaxis)", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "₹5,000.00", style = BrutalTextStyles.MonoHero)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Remark: \"Bicycle advance! Tap Pay & enter UPI PIN to RECEIVE ₹5,000 instantly.\"",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        BrutalButton(
            text = "Decline & Report Collect Request",
            onClick = { onSubmit(true) },
            containerColor = BrutalColors.Safe,
            icon = Icons.Filled.GppGood
        )
        Spacer(modifier = Modifier.height(8.dp))
        BrutalButton(
            text = "Tap Pay & Enter UPI PIN to Receive ₹5,000",
            onClick = { onSubmit(false) },
            containerColor = BrutalColors.Surface,
            contentColor = BrutalColors.Trap
        )
    }
}

// -----------------------------------------------------------------------------
// SCENARIO 4: PRE-CHECKED LOAN ADD-ON (DARK PATTERN)
// -----------------------------------------------------------------------------

@Composable
private fun PreCheckedAddOnScenarioCard(
    meta: SandboxScenarioMeta,
    insuranceChecked: Boolean,
    outcome: ScenarioOutcome,
    onToggleInsurance: (Boolean) -> Unit,
    onSubmit: () -> Unit
) {
    val audit = remember(insuranceChecked) {
        FinanceEngine.auditKfsOffer(
            FinanceEngine.KfsLoanInput(
                principal = BigDecimal("50000"),
                tenureMonths = 12,
                claimedRatePercent = BigDecimal("16.0"),
                processingFee = BigDecimal("1000"),
                insuranceAddOn = if (insuranceChecked) BigDecimal("4200") else BigDecimal.ZERO,
                prepaymentPenaltyPercent = BigDecimal("3.0"),
                coolingOffDays = 3,
                lenderName = "FastCash NBFC"
            )
        )
    }

    BrutalCard {
        ScenarioHeader(meta, outcome)

        Spacer(modifier = Modifier.height(12.dp))

        // Mock Instant Loan Checkout UI
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrutalColors.Canvas)
                .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
                .padding(12.dp)
        ) {
            Text(text = "FASTCASH APP — FINAL CHECKOUT", style = BrutalTextStyles.Kicker)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Sanctioned Loan:", style = MaterialTheme.typography.bodyMedium)
                Text("₹50,000 (12 mos @ 16%)", style = BrutalTextStyles.MonoCode)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Processing Fee:", style = MaterialTheme.typography.bodyMedium)
                Text("-₹1,000", style = BrutalTextStyles.MonoCode)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sneaky Pre-Checked Bundled Insurance Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (insuranceChecked) BrutalColors.TrapBg else BrutalColors.SafeBg)
                    .border(BrutalDimens.ThinBorderWidth, BrutalColors.Ink)
                    .clickable { onToggleInsurance(!insuranceChecked) }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = insuranceChecked,
                    onCheckedChange = onToggleInsurance,
                    colors = CheckboxDefaults.colors(
                        checkedColor = BrutalColors.Trap,
                        uncheckedColor = BrutalColors.Ink
                    )
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Credit Shield Insurance & Wellness Pack (Optional)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "₹4,200 deducted upfront from your loan disbursement",
                        style = BrutalTextStyles.MonoSmall.copy(
                            color = if (insuranceChecked) BrutalColors.Trap else BrutalColors.Safe
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BrutalMetricBox(
                    label = "NET DISBURSED",
                    value = FinanceEngine.formatInr(audit.netDisbursedAmount),
                    modifier = Modifier.weight(1f),
                    valueColor = if (insuranceChecked) BrutalColors.Trap else BrutalColors.Safe
                )
                BrutalMetricBox(
                    label = "TRUE EFFECTIVE APR",
                    value = FinanceEngine.formatPercent(audit.trueEffectiveAprPercent),
                    modifier = Modifier.weight(1f),
                    valueColor = if (insuranceChecked) BrutalColors.Trap else BrutalColors.Safe
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        BrutalButton(
            text = "Accept & Disburse Loan",
            onClick = onSubmit,
            containerColor = BrutalColors.Primary
        )
    }
}

// -----------------------------------------------------------------------------
// SCENARIO 5: FAKE KYC SUSPENSION SMS
// -----------------------------------------------------------------------------

@Composable
private fun FakeKycSmsScenarioCard(
    meta: SandboxScenarioMeta,
    outcome: ScenarioOutcome,
    onSubmit: (Boolean) -> Unit
) {
    BrutalCard {
        ScenarioHeader(meta, outcome)

        Spacer(modifier = Modifier.height(12.dp))

        // Mock Phishing SMS Bubble
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrutalColors.SurfaceAlt)
                .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Sms,
                    contentDescription = null,
                    tint = BrutalColors.Trap,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "SENDER: +91-98450-12849 (NOT A BANK SHORTCODE)",
                    style = BrutalTextStyles.MonoSmall.copy(color = BrutalColors.Trap, fontWeight = FontWeight.Bold)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\"URGENT!! Your Bank A/c ending XX4821 will be BLOCKED in 2 hours due to incomplete PAN e-KYC. Update immediately at http://kyc-bank-verify-in.xyz/pan or call +91-98450-12849.\"",
                style = BrutalTextStyles.MonoCode.copy(fontWeight = FontWeight.Medium)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        BrutalButton(
            text = "Ignore SMS & Check Inside Official Bank App",
            onClick = { onSubmit(true) },
            containerColor = BrutalColors.Safe,
            icon = Icons.Filled.GppGood
        )
        Spacer(modifier = Modifier.height(8.dp))
        BrutalButton(
            text = "Click http://kyc-bank-verify-in.xyz/pan",
            onClick = { onSubmit(false) },
            containerColor = BrutalColors.Surface,
            contentColor = BrutalColors.Trap
        )
        Spacer(modifier = Modifier.height(8.dp))
        BrutalButton(
            text = "Call +91-98450-12849 for Urgent Help",
            onClick = { onSubmit(false) },
            containerColor = BrutalColors.Surface,
            contentColor = BrutalColors.Trap
        )
    }
}
