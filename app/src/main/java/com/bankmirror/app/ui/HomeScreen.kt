package com.bankmirror.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.dp
import com.bankmirror.app.core.FinanceEngine
import com.bankmirror.app.data.LocalizedStrings
import com.bankmirror.app.theme.BrutalColors
import com.bankmirror.app.theme.BrutalDimens
import com.bankmirror.app.theme.BrutalTextStyles
import com.bankmirror.app.ui.components.BrutalBadge
import com.bankmirror.app.ui.components.BrutalButton
import com.bankmirror.app.ui.components.BrutalCard
import com.bankmirror.app.ui.components.BrutalTextField
import com.bankmirror.app.viewmodel.BankMirrorUiState

@Composable
fun HomeScreen(
    uiState: BankMirrorUiState,
    onQuickSmsChange: (String) -> Unit,
    onDecodeNow: () -> Unit,
    onNavigateToTranslate: () -> Unit,
    onNavigateToAudit: () -> Unit,
    onNavigateToSandbox: () -> Unit
) {
    val lang = uiState.language
    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BrutalColors.Canvas),
        contentPadding = PaddingValues(BrutalDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(BrutalDimens.SectionSpacing)
    ) {
        // Hero Headline Block
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                BrutalBadge(
                    text = "INDIA CITIZEN FINTECH SHIELD",
                    accentColor = BrutalColors.Primary,
                    backgroundColor = BrutalColors.PrimaryBg
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = LocalizedStrings.homeHeroHeadline(lang),
                    style = MaterialTheme.typography.displaySmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = LocalizedStrings.homeHeroSubcopy(lang),
                    style = MaterialTheme.typography.bodyMedium.copy(color = BrutalColors.MutedInk)
                )
            }
        }

        // Quick "Paste Bank SMS" Bar
        item {
            BrutalCard(backgroundColor = BrutalColors.Surface) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LocalizedStrings.quickPasteTitle(lang).uppercase(),
                        style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Ink)
                    )
                    BrutalButton(
                        text = "Paste",
                        onClick = {
                            clipboard.getText()?.text?.let { pasted ->
                                onQuickSmsChange(pasted)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(0.36f),
                        containerColor = BrutalColors.SurfaceAlt,
                        contentColor = BrutalColors.Ink,
                        icon = Icons.Filled.ContentPaste,
                        compact = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                BrutalTextField(
                    value = uiState.homeQuickSmsInput,
                    onValueChange = onQuickSmsChange,
                    placeholder = LocalizedStrings.quickPastePlaceholder(lang),
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                    monospace = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                BrutalButton(
                    text = LocalizedStrings.decodeNowButton(lang),
                    onClick = onDecodeNow,
                    containerColor = BrutalColors.Primary,
                    contentColor = Color.White,
                    icon = Icons.Filled.Search
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tip: Leave blank & tap Decode Now to try a sample SMS, or share any bank SMS directly to BankMirror from your Messages app.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // 3 Large Neo-Brutalist Pillar Cards
        item {
            Text(
                text = "CORE PILLARS",
                style = BrutalTextStyles.Kicker
            )
        }

        item {
            PillarCard(
                numberTag = "01 // TRANSLATOR",
                title = LocalizedStrings.pillarTranslatorTitle(lang),
                description = LocalizedStrings.pillarTranslatorDesc(lang),
                metaBadge = "21 CODES + SILENT FEE RADAR",
                accentColor = BrutalColors.Primary,
                accentBg = BrutalColors.PrimaryBg,
                icon = Icons.Filled.Translate,
                onClick = onNavigateToTranslate
            )
        }

        item {
            PillarCard(
                numberTag = "02 // BEFORE YOU SIGN",
                title = LocalizedStrings.pillarAuditTitle(lang),
                description = LocalizedStrings.pillarAuditDesc(lang),
                metaBadge = "KFS APR + 6 LOANS + CARD X-RAY",
                accentColor = BrutalColors.Warning,
                accentBg = BrutalColors.WarningBg,
                icon = Icons.Filled.Gavel,
                onClick = onNavigateToAudit
            )
        }

        item {
            val sandbox = uiState.sandbox
            val mockBalText = FinanceEngine.formatInr(sandbox.mockBalance)
            PillarCard(
                numberTag = "03 // PRACTICE BANK",
                title = LocalizedStrings.pillarSandboxTitle(lang),
                description = LocalizedStrings.pillarSandboxDesc(lang),
                metaBadge = "${sandbox.passedCount}/5 PASSED • $mockBalText MOCK",
                accentColor = BrutalColors.Safe,
                accentBg = BrutalColors.SafeBg,
                icon = Icons.Filled.AccountBalance,
                onClick = onNavigateToSandbox
            )
        }

        // Privacy Architecture Guarantee Footer
        item {
            BrutalCard(
                backgroundColor = BrutalColors.SafeBg,
                shadowOffset = BrutalDimens.SmallShadowOffset
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = BrutalColors.Safe,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "ZERO-PERMISSION PRIVACY GUARANTEE",
                            style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Safe)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "BankMirror requests no READ_SMS or Internet permission. Account numbers and phone numbers are masked automatically before display, and every KFS PDF & BigDecimal audit stays inside your phone.",
                            style = MaterialTheme.typography.bodySmall.copy(color = BrutalColors.Ink)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PillarCard(
    numberTag: String,
    title: String,
    description: String,
    metaBadge: String,
    accentColor: Color,
    accentBg: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    BrutalCard(
        backgroundColor = BrutalColors.Surface,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = numberTag,
                style = BrutalTextStyles.Kicker.copy(color = accentColor)
            )
            Box(
                modifier = Modifier
                    .background(accentBg)
                    .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium.copy(color = BrutalColors.MutedInk)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrutalBadge(
                text = metaBadge,
                accentColor = accentColor,
                backgroundColor = accentBg
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "OPEN",
                    style = BrutalTextStyles.MonoCode.copy(color = BrutalColors.Ink)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open $title",
                    tint = BrutalColors.Ink,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
