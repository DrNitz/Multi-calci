package com.drnitz.calci

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------------------------------------------------------------------
// Direction: warm graphite. A dark slate body, filled key pads instead of
// outlined boxes, and one apricot accent for the keys that do the work.
// skills/design.md holds the measured contrast of every pairing in use.
// ---------------------------------------------------------------------------
internal data class CalciPalette(
    val body: Color,
    val surface: Color,
    val key: Color,
    val keyPressed: Color,
    val operator: Color,
    val operatorText: Color,
    val edge: Color,
    val text: Color,
    val muted: Color,
    val ghost: Color,
    val accent: Color,
    val onAccent: Color,
    val accentText: Color
)

internal val DarkPalette = CalciPalette(
    body = Color(0xFF0B0B0D),
    surface = Color(0xFF16161A),
    key = Color(0xFF212126),
    keyPressed = Color(0xFF2D2D34),
    operator = Color(0xFF2A2118),
    operatorText = Color(0xFFF2B45C),
    edge = Color(0xFF34343C),
    text = Color(0xFFFFFFFF),
    muted = Color(0xFF9C9CA4),
    ghost = Color(0xFFC7C7CE),
    accent = Color(0xFFF2B45C),
    onAccent = Color(0xFF1A1408),
    accentText = Color(0xFFF2B45C)
)

internal val LightPalette = CalciPalette(
    body = Color(0xFFF2F0EA),
    surface = Color(0xFFFFFFFF),
    key = Color(0xFFFFFFFF),
    keyPressed = Color(0xFFE7E2D8),
    operator = Color(0xFFFBEBD3),
    operatorText = Color(0xFF7A4A00),
    edge = Color(0xFFD9D3C8),
    text = Color(0xFF141414),
    muted = Color(0xFF63636B),
    ghost = Color(0xFF3C3C42),
    accent = Color(0xFFE0A03C),
    onAccent = Color(0xFF171208),
    accentText = Color(0xFF9A5E00)
)

internal val LocalCalci = staticCompositionLocalOf { DarkPalette }

// Type: the platform font, because the app should look native and needs
// tabular digits rather than a downloaded face. The readout is large and
// medium-weight so the numbers carry the screen instead of shouting.
internal val ReadoutText = TextStyle(
    fontSize = 72.sp,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum",
    letterSpacing = (-2).sp
)
internal val ExpressionText = TextStyle(
    fontSize = 18.sp,
    fontWeight = FontWeight.Normal,
    fontFeatureSettings = "tnum"
)
internal val TitleText = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
internal val KeyText = TextStyle(
    fontSize = 24.sp,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum"
)
internal val OperatorKeyText = TextStyle(
    fontSize = 26.sp,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum"
)
internal val FunctionKeyText = TextStyle(
    fontSize = 17.sp,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum"
)
internal val SciKeyText = TextStyle(
    fontSize = 15.sp,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum"
)
internal val BodyText = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal)
internal val ConverterValueText = TextStyle(
    fontSize = 28.sp,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum"
)
internal val GlyphText = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Normal)
internal val LabelText = TextStyle(
    fontSize = 13.sp,
    fontWeight = FontWeight.Medium,
    fontFeatureSettings = "tnum",
    letterSpacing = 0.3.sp
)
internal val HintText = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal)

// The result stays on one line and steps down to fit the width it is given,
// so a long value is whole instead of clipped or wrapped.
internal val ReadoutAutoSize = TextAutoSize.StepBased(
    minFontSize = 22.sp,
    maxFontSize = 72.sp,
    stepSize = 4.sp
)
internal val ReadoutAutoSizeTablet = TextAutoSize.StepBased(
    minFontSize = 24.sp,
    maxFontSize = 80.sp,
    stepSize = 4.sp
)

// Spacing: 4, 8, 12, 16, 24. One rhythm on purpose.
internal val Gap = 8.dp
internal val KeyGap = 10.dp
internal val SciGap = 6.dp
internal val Gutter = 16.dp
internal val Block = 24.dp

// Radii. Keys are soft pads, surfaces are softer.
internal val KeyRadius = 20.dp
internal val ControlRadius = 16.dp
internal val SurfaceRadius = 20.dp
internal val FocusRing = 2.dp

// Sizes. Breakpoints are measured against the content area each screen gets
// after system insets and its own chrome, never the raw display width.
internal val ControlHeight = 60.dp
internal val HeaderHeight = 44.dp
internal val KeypadMaxWidth = 480.dp
internal val MinKeyHeight = 44.dp
internal val MaxKeyHeight = 96.dp
internal val SciKeyHeight = 40.dp
internal val MinDisplayHeight = 96.dp
internal val WideCalcMinWidth = 720.dp
internal val WideCalcMinHeight = 480.dp
internal val TwoPaneMinWidth = 720.dp
internal val MaxInstrumentFontScale = 1.3f

private fun calciScheme(p: CalciPalette, dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = p.accentText,
        onPrimary = p.onAccent,
        primaryContainer = p.accent,
        onPrimaryContainer = p.onAccent,
        secondary = p.accentText,
        onSecondary = p.onAccent,
        secondaryContainer = p.operator,
        onSecondaryContainer = p.operatorText,
        tertiary = p.operatorText,
        onTertiary = p.onAccent,
        tertiaryContainer = p.operator,
        onTertiaryContainer = p.operatorText,
        background = p.body,
        onBackground = p.text,
        surface = p.surface,
        onSurface = p.text,
        surfaceVariant = p.key,
        onSurfaceVariant = p.muted,
        surfaceContainerLowest = p.body,
        surfaceContainerLow = p.body,
        surfaceContainer = p.surface,
        surfaceContainerHigh = p.surface,
        surfaceContainerHighest = p.surface,
        surfaceBright = p.surface,
        surfaceDim = p.body,
        surfaceTint = p.surface,
        inverseSurface = p.text,
        inverseOnSurface = p.body,
        outline = p.edge,
        outlineVariant = p.edge,
        scrim = Color.Black
    )
}

@Composable
internal fun CalciTheme(dark: Boolean, content: @Composable () -> Unit) {
    val palette = if (dark) DarkPalette else LightPalette
    MaterialTheme(colorScheme = calciScheme(palette, dark)) {
        CompositionLocalProvider(LocalCalci provides palette, content = content)
    }
}

// The numeric readout and the keypad keep their scale when the system font
// grows: they are fixed size instrument parts, and scaling them breaks the
// keypad. Every other surface scales with the system setting.
@Composable
internal fun InstrumentScale(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density.density,
            fontScale = density.fontScale.coerceAtMost(MaxInstrumentFontScale)
        ),
        content = content
    )
}
