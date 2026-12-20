package com.bankmirror.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bankmirror.app.core.FinanceEngine
import com.bankmirror.app.core.SmsParser
import com.bankmirror.app.data.AppLanguage
import com.bankmirror.app.data.BankCodeCatalog
import com.bankmirror.app.data.BankCodeEntry
import com.bankmirror.app.data.CodeStatus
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
import com.bankmirror.app.viewmodel.TranslatorUiState
import java.math.BigDecimal

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslatorScreen(
    state: TranslatorUiState,
    language: AppLanguage,
    onSelectSubTab: (Int) -> Unit,
    onSmsInputChange: (String) -> Unit,
    onDecodeSms: () -> Unit,
    onSelectSampleSms: (String) -> Unit,
    onClearSms: () -> Unit,
    onRadarInputChange: (String) -> Unit,
    onScanRadar: () -> Unit,
    onLoadSampleRadar: () -> Unit,
    onDictionaryQueryChange: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BrutalColors.Canvas),
        contentPadding = PaddingValues(BrutalDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(BrutalDimens.SectionSpacing)
    ) {
        item {
            BrutalSectionHeader(
                kicker = "PILLAR 01 // THE TRANSLATOR",
                title = LocalizedStrings.pillarTranslatorTitle(language)
            )
        }

        item {
            BrutalSegmentedTabs(
                tabs = listOf(
                    LocalizedStrings.translatorTabDecoder(language),
                    LocalizedStrings.translatorTabRadar(language)
                ),
                selectedIndex = state.selectedSubTab,
                onSelect = onSelectSubTab
            )
        }

        if (state.selectedSubTab == 0) {
            // Share-sheet arrival banner
            if (!state.sharedBannerMessage.isNullOrBlank()) {
                item {
                    BrutalCard(
                        backgroundColor = BrutalColors.SafeBg,
                        shadowOffset = BrutalDimens.SmallShadowOffset
                    ) {
                        Text(
                            text = state.sharedBannerMessage,
                            style = MaterialTheme.typography.labelLarge.copy(color = BrutalColors.Safe)
                        )
                    }
                }
            }

            // SMS / Passbook Decoder Input Card
            item {
                BrutalCard {
                    Text(
                        text = "SMS / PASSBOOK DECODER",
                        style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Ink)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Paste any bank alert or tap a sample code below. Account & mobile numbers are scrubbed on-device before display.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // 4 one-tap sample chips: ACH-DR, MAB-CHG, ECS-RTN, LIEN-HOLD
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BankCodeCatalog.sampleChips.forEach { sample ->
                            BrutalChip(
                                text = sample.chipLabel,
                                onClick = { onSelectSampleSms(sample.smsText) },
                                selected = state.smsInput == sample.smsText,
                                monospace = true,
                                selectedColor = BrutalColors.Primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    BrutalTextField(
                        value = state.smsInput,
                        onValueChange = onSmsInputChange,
                        placeholder = LocalizedStrings.quickPastePlaceholder(language),
                        singleLine = false,
                        minLines = 3,
                        maxLines = 6,
                        monospace = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BrutalButton(
                            text = LocalizedStrings.decodeNowButton(language),
                            onClick = onDecodeSms,
                            modifier = Modifier.weight(1.4f),
                            containerColor = BrutalColors.Primary,
                            icon = Icons.Filled.Search
                        )
                        BrutalButton(
                            text = "Paste",
                            onClick = {
                                clipboard.getText()?.text?.let {
                                    onSmsInputChange(it)
                                    onDecodeSms()
                                }
                            },
                            modifier = Modifier.weight(0.8f),
                            containerColor = BrutalColors.SurfaceAlt,
                            contentColor = BrutalColors.Ink,
                            icon = Icons.Filled.ContentPaste
                        )
                        if (state.smsInput.isNotBlank()) {
                            BrutalButton(
                                text = "Clear",
                                onClick = onClearSms,
                                modifier = Modifier.weight(0.75f),
                                containerColor = BrutalColors.Surface,
                                contentColor = BrutalColors.Trap,
                                icon = Icons.Filled.Clear
                            )
                        }
                    }
                }
            }

            // Decoded Result Card
            state.decodeResult?.let { result ->
                item {
                    SmsDecodeResultCard(result = result, language = language)
                }
            }

            // Full Preloaded Dictionary (21 Indian Banking Codes)
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "PRELOADED CODE DICTIONARY (${BankCodeCatalog.entries.size} CODES)",
                        style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Ink)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    BrutalTextField(
                        value = state.dictionaryQuery,
                        onValueChange = onDictionaryQueryChange,
                        placeholder = "Search code or keyword (e.g. RTGS, CKYC, GST, AUTOPAY)...",
                        singleLine = true
                    )
                }
            }

            val filteredCatalog = BankCodeCatalog.entries.filter { entry ->
                val q = state.dictionaryQuery.trim()
                q.isEmpty() ||
                    entry.code.contains(q, ignoreCase = true) ||
                    entry.title.get(language).contains(q, ignoreCase = true) ||
                    entry.title.en.contains(q, ignoreCase = true) ||
                    entry.meaning.get(language).contains(q, ignoreCase = true)
            }

            items(filteredCatalog, key = { it.code }) { entry ->
                BankCodeDictionaryCard(
                    entry = entry,
                    language = language,
                    onTryCode = { onSelectSampleSms("Bank alert: Transaction ref ${entry.code} Rs. 500.00 on A/c XX4821") }
                )
            }
        } else {
            // Sub-Tab 1: Silent Fee Radar
            item {
                BrutalCard {
                    Text(
                        text = "SILENT FEE RADAR",
                        style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Trap)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Paste multiple mini-statement lines or SMS alerts to detect hidden MAB shortfalls, SMS alert charges, dormant fees, bounced ECS/NACH penalties, ATM fees, card AMC, and 18% GST leaks.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    BrutalTextField(
                        value = state.radarInput,
                        onValueChange = onRadarInputChange,
                        placeholder = "Paste 1 transaction per line (e.g. '02-Oct MAB-CHG Rs. 500.00')...",
                        singleLine = false,
                        minLines = 5,
                        maxLines = 10,
                        monospace = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BrutalButton(
                            text = "Scan Fees",
                            onClick = onScanRadar,
                            modifier = Modifier.weight(1.1f),
                            containerColor = BrutalColors.Trap,
                            icon = Icons.Filled.Radar
                        )
                        BrutalButton(
                            text = "Load Sample",
                            onClick = onLoadSampleRadar,
                            modifier = Modifier.weight(0.9f),
                            containerColor = BrutalColors.SurfaceAlt,
                            contentColor = BrutalColors.Ink
                        )
                    }
                }
            }

            state.radarReport?.let { report ->
                item {
                    FeeRadarSummaryCard(report = report)
                }

                if (report.findings.isEmpty()) {
                    item {
                        BrutalCard(backgroundColor = BrutalColors.SafeBg) {
                            Text(
                                text = "NO SILENT FEE LEAKS DETECTED",
                                style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Safe)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Scanned ${report.scannedLines} line(s). None matched common penalty or hidden service fee patterns.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(report.findings, key = { "${it.lineNumber}_${it.categoryLabel}" }) { finding ->
                        BrutalCard(shadowOffset = BrutalDimens.SmallShadowOffset) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BrutalBadge(
                                    text = finding.matchedCode?.code ?: finding.categoryLabel,
                                    accentColor = BrutalColors.Trap,
                                    backgroundColor = BrutalColors.TrapBg,
                                    icon = Icons.Filled.Warning
                                )
                                Text(
                                    text = FinanceEngine.formatInr(finding.amount, includePaise = true),
                                    style = BrutalTextStyles.MonoValue.copy(color = BrutalColors.Trap)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Line ${finding.lineNumber} • ${finding.categoryLabel}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = finding.scrubbedLine,
                                style = BrutalTextStyles.MonoSmall,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(BrutalColors.SurfaceAlt)
                                    .border(1.dp, BrutalColors.Ink)
                                    .padding(8.dp)
                            )
                            finding.matchedCode?.let { matched ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = matched.nextStep.get(language),
                                    style = MaterialTheme.typography.bodySmall.copy(color = BrutalColors.Ink)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmsDecodeResultCard(
    result: SmsParser.SmsDecodeResult,
    language: AppLanguage
) {
    val primary = result.primaryMatch

    if (primary == null) {
        BrutalCard(backgroundColor = BrutalColors.WarningBg) {
            Text(
                text = "NO KNOWN BANK CODE MATCHED",
                style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Warning)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "We scrubbed sensitive numbers locally, but didn't recognize a standard Indian bank code in that text. Browse the 21-code dictionary below or try one of the sample chips.",
                style = MaterialTheme.typography.bodyMedium
            )
            if (result.scrubbedText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = result.scrubbedText,
                    style = BrutalTextStyles.MonoSmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BrutalColors.Surface)
                        .border(1.dp, BrutalColors.Ink)
                        .padding(8.dp)
                )
            }
        }
        return
    }

    val (accent, bg) = statusColors(primary.status)

    BrutalCard(backgroundColor = BrutalColors.Surface) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = LocalizedStrings.codeDetectedLabel(language),
                    style = BrutalTextStyles.Kicker
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = primary.code,
                    style = BrutalTextStyles.MonoHero.copy(color = accent)
                )
            }
            BrutalBadge(
                text = LocalizedStrings.statusLabel(primary.status, language),
                accentColor = accent,
                backgroundColor = bg
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = primary.title.get(language),
            style = MaterialTheme.typography.titleLarge
        )

        if (result.primaryAmount != null) {
            Spacer(modifier = Modifier.height(10.dp))
            BrutalMetricBox(
                label = "DETECTED AMOUNT",
                value = FinanceEngine.formatInr(result.primaryAmount, includePaise = true),
                valueColor = if (primary.status == CodeStatus.PENALTY) BrutalColors.Trap else BrutalColors.Ink,
                backgroundColor = BrutalColors.Canvas
            )
        }

        // PII-Scrubbed SMS preview
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BrutalBadge(
                text = "PII SCRUBBED ON-DEVICE",
                accentColor = BrutalColors.Safe,
                backgroundColor = BrutalColors.SafeBg,
                icon = Icons.Filled.Shield
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = result.scrubbedText,
            style = BrutalTextStyles.MonoSmall,
            modifier = Modifier
                .fillMaxWidth()
                .background(BrutalColors.SurfaceAlt)
                .border(1.5.dp, BrutalColors.Ink)
                .padding(10.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = LocalizedStrings.plainMeaningLabel(language),
            style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Ink)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = primary.meaning.get(language),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(bg)
                .border(BrutalDimens.ThinBorderWidth, BrutalColors.Ink)
                .padding(12.dp)
        ) {
            Text(
                text = LocalizedStrings.whatToDoNextLabel(language),
                style = BrutalTextStyles.Kicker.copy(color = accent)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = primary.nextStep.get(language),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
            )
        }

        if (result.additionalMatches.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.5.dp, color = BrutalColors.Ink)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "ALSO DETECTED IN THIS SMS",
                style = BrutalTextStyles.Kicker
            )
            Spacer(modifier = Modifier.height(6.dp))
            result.additionalMatches.forEach { extra ->
                val (extraAccent, extraBg) = statusColors(extra.status)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(BrutalColors.Canvas)
                        .border(1.5.dp, BrutalColors.Ink)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = extra.code, style = BrutalTextStyles.MonoCode)
                        BrutalBadge(
                            text = LocalizedStrings.statusLabel(extra.status, language),
                            accentColor = extraAccent,
                            backgroundColor = extraBg
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = extra.meaning.get(language),
                        style = MaterialTheme.typography.bodySmall.copy(color = BrutalColors.Ink)
                    )
                }
            }
        }
    }
}

@Composable
private fun BankCodeDictionaryCard(
    entry: BankCodeEntry,
    language: AppLanguage,
    onTryCode: () -> Unit
) {
    val (accent, bg) = statusColors(entry.status)
    BrutalCard(
        shadowOffset = BrutalDimens.SmallShadowOffset,
        onClick = onTryCode
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = entry.code,
                style = BrutalTextStyles.MonoValue.copy(color = BrutalColors.Ink)
            )
            BrutalBadge(
                text = LocalizedStrings.statusLabel(entry.status, language),
                accentColor = accent,
                backgroundColor = bg
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = entry.title.get(language),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = entry.meaning.get(language),
            style = MaterialTheme.typography.bodySmall.copy(color = BrutalColors.Ink)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Action: ${entry.nextStep.get(language)}",
            style = MaterialTheme.typography.bodySmall.copy(
                color = BrutalColors.MutedInk,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
private fun FeeRadarSummaryCard(report: SmsParser.FeeRadarReport) {
    val hasLeaks = report.totalDetectedFees > BigDecimal.ZERO
    BrutalCard(
        backgroundColor = if (hasLeaks) BrutalColors.TrapBg else BrutalColors.SafeBg
    ) {
        Text(
            text = "SILENT FEE LEAKS SUMMARY",
            style = BrutalTextStyles.Kicker.copy(
                color = if (hasLeaks) BrutalColors.Trap else BrutalColors.Safe
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BrutalMetricBox(
                label = "TOTAL FEES FOUND",
                value = FinanceEngine.formatInr(report.totalDetectedFees, includePaise = true),
                modifier = Modifier.weight(1.2f),
                valueColor = if (hasLeaks) BrutalColors.Trap else BrutalColors.Safe
            )
            BrutalMetricBox(
                label = "FLAGGED LINES",
                value = "${report.findings.size} / ${report.scannedLines}",
                modifier = Modifier.weight(0.8f)
            )
        }

        if (report.categoryTotals.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "BREAKDOWN BY CATEGORY",
                style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Ink)
            )
            Spacer(modifier = Modifier.height(6.dp))
            report.categoryTotals.forEach { (category, amount) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .background(BrutalColors.Surface)
                        .border(1.dp, BrutalColors.Ink)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = category, style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = FinanceEngine.formatInr(amount, includePaise = true),
                        style = BrutalTextStyles.MonoCode.copy(color = BrutalColors.Trap)
                    )
                }
            }
        }
    }
}

private fun statusColors(status: CodeStatus): Pair<Color, Color> = when (status) {
    CodeStatus.NORMAL -> BrutalColors.Safe to BrutalColors.SafeBg
    CodeStatus.RECURRING_MANDATE -> BrutalColors.Primary to BrutalColors.PrimaryBg
    CodeStatus.PENALTY -> BrutalColors.Trap to BrutalColors.TrapBg
    CodeStatus.ACTION_NEEDED -> BrutalColors.Warning to BrutalColors.WarningBg
}
