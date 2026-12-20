package com.bankmirror.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * BankMirror Neo-Brutalist Minimalist Design Tokens.
 */
object BrutalColors {
    val Canvas = Color(0xFFF4F4F0)       // Warm off-white background
    val Surface = Color(0xFFFFFFFF)      // Crisp card surface
    val SurfaceAlt = Color(0xFFEBEBE4)   // Subtle recessed surface
    val Ink = Color(0xFF0A0A0A)          // Pure brutalist black for borders, shadows & headlines
    val MutedInk = Color(0xFF474744)     // Secondary readable ink
    val SubtleInk = Color(0xFF6B6B66)    // Tertiary metadata ink

    // Semantic Accents
    val Safe = Color(0xFF16A34A)
    val SafeBg = Color(0xFFDCFCE7)

    val Warning = Color(0xFFD97706)
    val WarningBg = Color(0xFFFEF3C7)

    val Trap = Color(0xFFDC2626)
    val TrapBg = Color(0xFFFEE2E2)

    val Primary = Color(0xFF2563EB)
    val PrimaryBg = Color(0xFFDBEAFE)

    val Highlight = Color(0xFFFDE047)
}

object BrutalDimens {
    val BorderWidth = 2.dp
    val ThinBorderWidth = 1.5.dp
    val ShadowOffset = 4.dp
    val SmallShadowOffset = 2.dp
    val ScreenPadding = 16.dp
    val CardPadding = 16.dp
    val SectionSpacing = 16.dp
    val ItemSpacing = 12.dp
}

object BrutalTextStyles {
    val MonoHero = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        color = BrutalColors.Ink
    )

    val MonoValue = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 22.sp,
        color = BrutalColors.Ink
    )

    val MonoCode = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp,
        color = BrutalColors.Ink
    )

    val MonoSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = BrutalColors.MutedInk
    )

    val Kicker = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.sp,
        color = BrutalColors.MutedInk
    )
}

private val BrutalLightColorScheme = lightColorScheme(
    primary = BrutalColors.Primary,
    onPrimary = Color.White,
    primaryContainer = BrutalColors.PrimaryBg,
    onPrimaryContainer = BrutalColors.Ink,
    secondary = BrutalColors.Ink,
    onSecondary = Color.White,
    secondaryContainer = BrutalColors.SurfaceAlt,
    onSecondaryContainer = BrutalColors.Ink,
    tertiary = BrutalColors.Safe,
    onTertiary = Color.White,
    background = BrutalColors.Canvas,
    onBackground = BrutalColors.Ink,
    surface = BrutalColors.Surface,
    onSurface = BrutalColors.Ink,
    surfaceVariant = BrutalColors.SurfaceAlt,
    onSurfaceVariant = BrutalColors.MutedInk,
    outline = BrutalColors.Ink,
    error = BrutalColors.Trap,
    onError = Color.White,
    errorContainer = BrutalColors.TrapBg,
    onErrorContainer = BrutalColors.Trap
)

private val BrutalTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = 28.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.5).sp,
        color = BrutalColors.Ink
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.3).sp,
        color = BrutalColors.Ink
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 18.sp,
        lineHeight = 23.sp,
        color = BrutalColors.Ink
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        color = BrutalColors.Ink
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = BrutalColors.Ink
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = BrutalColors.Ink
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = BrutalColors.Ink
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = BrutalColors.Ink
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = BrutalColors.MutedInk
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = BrutalColors.Ink
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
        color = BrutalColors.Ink
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.5.sp,
        color = BrutalColors.MutedInk
    )
)

@Composable
fun BankMirrorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BrutalLightColorScheme,
        typography = BrutalTypography,
        content = content
    )
}
