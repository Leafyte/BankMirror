package com.bankmirror.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bankmirror.app.theme.BrutalColors
import com.bankmirror.app.theme.BrutalDimens
import com.bankmirror.app.theme.BrutalTextStyles

/**
 * Draws a crisp zero-blur Neo-Brutalist hard offset drop shadow in #0A0A0A.
 */
fun Modifier.brutalShadow(
    offset: Dp = BrutalDimens.ShadowOffset,
    shadowColor: Color = BrutalColors.Ink
): Modifier = this.drawBehind {
    val px = offset.toPx()
    drawRect(
        color = shadowColor,
        topLeft = Offset(px, px),
        size = Size(size.width, size.height)
    )
}

/**
 * Neo-Brutalist surface card with 2.dp solid #0A0A0A border and 4.dp zero-blur hard drop shadow.
 */
@Composable
fun BrutalCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = BrutalColors.Surface,
    borderColor: Color = BrutalColors.Ink,
    shadowOffset: Dp = BrutalDimens.ShadowOffset,
    contentPadding: PaddingValues = PaddingValues(BrutalDimens.CardPadding),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shift = if (onClick != null && isPressed) shadowOffset / 2 else 0.dp

    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = shift, y = shift)
                .brutalShadow(
                    offset = if (onClick != null && isPressed) shadowOffset / 2 else shadowOffset,
                    shadowColor = borderColor
                )
                .background(backgroundColor)
                .border(BrutalDimens.BorderWidth, borderColor)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Button,
                            onClick = onClick
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Neo-Brutalist button with tactile hard-shadow press displacement.
 */
@Composable
fun BrutalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = BrutalColors.Primary,
    contentColor: Color = Color.White,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    compact: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shadow = if (compact) BrutalDimens.SmallShadowOffset else BrutalDimens.ShadowOffset
    val shift = if (enabled && isPressed) shadow / 2 else 0.dp
    val effectiveBg = if (enabled) containerColor else BrutalColors.SurfaceAlt
    val effectiveFg = if (enabled) contentColor else BrutalColors.SubtleInk

    Box(
        modifier = modifier.padding(end = shadow, bottom = shadow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = shift, y = shift)
                .brutalShadow(
                    offset = if (enabled && isPressed) shadow / 2 else shadow,
                    shadowColor = BrutalColors.Ink
                )
                .background(effectiveBg)
                .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                )
                .padding(
                    horizontal = if (compact) 12.dp else 16.dp,
                    vertical = if (compact) 9.dp else 13.dp
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = effectiveFg,
                    modifier = Modifier.size(if (compact) 16.dp else 18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = effectiveFg,
                    fontSize = if (compact) 12.sp else 14.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Compact Neo-Brutalist selectable or clickable chip.
 */
@Composable
fun BrutalChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    monospace: Boolean = false,
    fillWidth: Boolean = false,
    selectedColor: Color = BrutalColors.Ink,
    selectedContentColor: Color = Color.White
) {
    val bg = if (selected) selectedColor else BrutalColors.Surface
    val fg = if (selected) selectedContentColor else BrutalColors.Ink
    val shadow = if (selected) 0.dp else BrutalDimens.SmallShadowOffset

    Box(
        modifier = modifier.padding(end = BrutalDimens.SmallShadowOffset, bottom = BrutalDimens.SmallShadowOffset)
    ) {
        Box(
            modifier = Modifier
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .then(if (shadow > 0.dp) Modifier.brutalShadow(shadow) else Modifier)
                .background(bg)
                .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = if (monospace) {
                    BrutalTextStyles.MonoCode.copy(color = fg, fontSize = 12.sp)
                } else {
                    MaterialTheme.typography.labelMedium.copy(color = fg, fontSize = 12.sp)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Semantic status pill (Normal / Recurring Mandate / Penalty / Action Needed / PASS / WARN).
 */
@Composable
fun BrutalBadge(
    text: String,
    accentColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .background(backgroundColor)
            .border(BrutalDimens.ThinBorderWidth, BrutalColors.Ink)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text.uppercase(),
            style = BrutalTextStyles.Kicker.copy(
                color = accentColor,
                fontSize = 10.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Neo-Brutalist bordered text input field supporting single-line numbers and multi-line SMS paste.
 */
@Composable
fun BrutalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    prefix: String? = null,
    suffix: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    monospace: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = BrutalColors.Ink,
                    fontWeight = FontWeight.ExtraBold
                ),
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrutalColors.Surface)
                .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
        ) {
            if (!prefix.isNullOrBlank()) {
                Text(
                    text = prefix,
                    style = BrutalTextStyles.MonoCode.copy(
                        color = BrutalColors.MutedInk,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = TextStyle(
                            fontFamily = if (monospace) FontFamily.Monospace else FontFamily.SansSerif,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = BrutalColors.SubtleInk
                        )
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = singleLine,
                    minLines = minLines,
                    maxLines = maxLines,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    cursorBrush = SolidColor(BrutalColors.Primary),
                    textStyle = TextStyle(
                        fontFamily = if (monospace) FontFamily.Monospace else FontFamily.SansSerif,
                        fontWeight = if (monospace) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = BrutalColors.Ink
                    )
                )
            }
            if (!suffix.isNullOrBlank()) {
                Text(
                    text = suffix,
                    style = BrutalTextStyles.MonoCode.copy(
                        color = BrutalColors.MutedInk,
                        fontSize = 13.sp
                    ),
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
    }
}

/**
 * Global Neo-Brutalist Top Bar: BankMirror title, On-Device privacy badge, and EN | HI | KN toggle.
 */
@Composable
fun BrutalTopBar(
    selectedLanguageCode: String,
    onSelectLanguage: (String) -> Unit,
    onDeviceLabel: String = "ON-DEVICE"
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BrutalColors.Canvas)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "BankMirror",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp
                    )
                )
                BrutalBadge(
                    text = onDeviceLabel,
                    accentColor = BrutalColors.Safe,
                    backgroundColor = BrutalColors.SafeBg,
                    icon = Icons.Filled.Lock
                )
            }

            // Instant EN | HI | KN toggle
            Row(
                modifier = Modifier
                    .height(IntrinsicSize.Min)
                    .background(BrutalColors.Surface)
                    .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
            ) {
                val langs = listOf("EN", "HI", "KN")
                langs.forEachIndexed { index, code ->
                    val isSelected = selectedLanguageCode == code
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .background(if (isSelected) BrutalColors.Ink else BrutalColors.Surface)
                            .clickable(role = Role.Tab) { onSelectLanguage(code) }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = code,
                            style = BrutalTextStyles.MonoCode.copy(
                                fontSize = 11.sp,
                                color = if (isSelected) Color.White else BrutalColors.Ink
                            )
                        )
                    }
                    if (index < langs.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(1.5.dp)
                                .fillMaxHeight()
                                .background(BrutalColors.Ink)
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = BrutalDimens.BorderWidth, color = BrutalColors.Ink)
    }
}

data class BrutalNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

/**
 * 4-Tab Neo-Brutalist Bottom Navigation Bar: Home | Translate | Audit | Sandbox.
 */
@Composable
fun BrutalBottomBar(
    items: List<BrutalNavItem>,
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BrutalColors.Surface)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = BrutalDimens.BorderWidth, color = BrutalColors.Ink)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.route
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (selected) BrutalColors.Primary else BrutalColors.Surface)
                        .then(
                            if (selected) {
                                Modifier.border(BrutalDimens.BorderWidth, BrutalColors.Ink)
                            } else {
                                Modifier.border(1.dp, Color.Transparent)
                            }
                        )
                        .clickable(role = Role.Tab) { onNavigate(item.route) }
                        .padding(vertical = 7.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) Color.White else BrutalColors.Ink,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (selected) Color.White else BrutalColors.Ink,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Neo-Brutalist segmented sub-tab control.
 */
@Composable
fun BrutalSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = BrutalDimens.SmallShadowOffset, bottom = BrutalDimens.SmallShadowOffset)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .brutalShadow(BrutalDimens.SmallShadowOffset)
                .background(BrutalColors.Surface)
                .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
        ) {
            tabs.forEachIndexed { index, title ->
                val selected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (selected) BrutalColors.Ink else BrutalColors.Surface)
                        .clickable(role = Role.Tab) { onSelect(index) }
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (selected) Color.White else BrutalColors.Ink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (index < tabs.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(BrutalDimens.BorderWidth)
                            .fillMaxHeight()
                            .background(BrutalColors.Ink)
                    )
                }
            }
        }
    }
}

/**
 * Compact metric display box with monospace financial readout.
 */
@Composable
fun BrutalMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = BrutalColors.Ink,
    backgroundColor: Color = BrutalColors.Surface,
    subtitle: String? = null
) {
    Column(
        modifier = modifier
            .background(backgroundColor)
            .border(BrutalDimens.BorderWidth, BrutalColors.Ink)
            .padding(10.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = BrutalTextStyles.Kicker,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = BrutalTextStyles.MonoValue.copy(color = valueColor),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BrutalSectionHeader(
    kicker: String,
    title: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = kicker.uppercase(),
            style = BrutalTextStyles.Kicker.copy(color = BrutalColors.Primary)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall
        )
    }
}
