package com.drnitz.calci

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------------------------------------------------------------------
// Direction: quiet instrument. A matte neutral body, one outlined control
// shape, one amber accent. skills/design.md holds the measured contrast of
// every pairing in use.
// ---------------------------------------------------------------------------
internal data class CalciPalette(
    val body: Color,
    val surface: Color,
    val control: Color,
    val edge: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color,
    val accentText: Color
)

internal val DarkPalette = CalciPalette(
    body = Color(0xFF0B0B0B),
    surface = Color(0xFF151515),
    control = Color(0xFF171717),
    edge = Color(0xFF6B6B6B),
    text = Color(0xFFFFFFFF),
    muted = Color(0xFFA3A3A3),
    accent = Color(0xFFFFC107),
    onAccent = Color(0xFF141414),
    accentText = Color(0xFFFFC107)
)

internal val LightPalette = CalciPalette(
    body = Color(0xFFF4F4F4),
    surface = Color(0xFFFFFFFF),
    control = Color(0xFFFFFFFF),
    edge = Color(0xFF8A8A8A),
    text = Color(0xFF101010),
    muted = Color(0xFF5F5F5F),
    accent = Color(0xFFFFC107),
    onAccent = Color(0xFF141414),
    accentText = Color(0xFF8A6100)
)

internal val LocalCalci = staticCompositionLocalOf { DarkPalette }

// Type: the platform font, because the app should look native and needs
// tabular digits rather than a downloaded face.
internal val DisplayText = TextStyle(
    fontSize = 36.sp,
    fontWeight = FontWeight.Bold,
    fontFeatureSettings = "tnum"
)
internal val TitleText = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold)
internal val KeyText = TextStyle(
    fontSize = 20.sp,
    fontWeight = FontWeight.Bold,
    fontFeatureSettings = "tnum"
)
internal val BodyText = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal)
internal val LabelText = TextStyle(
    fontSize = 13.sp,
    fontWeight = FontWeight.Normal,
    fontFeatureSettings = "tnum"
)

// The result stays on one line and steps down to fit the width it is given,
// so a long value is whole instead of clipped or wrapped inside a fixed box.
internal val ReadoutAutoSize = TextAutoSize.StepBased(
    minFontSize = 16.sp,
    maxFontSize = 36.sp,
    stepSize = 2.sp
)

// Spacing: 4, 8, 12, 16, 24. One rhythm on purpose.
internal val Gap = 8.dp
internal val Gutter = 16.dp
internal val Block = 24.dp

// Radii and strokes.
internal val ControlRadius = 10.dp
internal val SurfaceRadius = 14.dp
internal val Hairline = 1.dp
internal val FocusRing = 2.dp

// Sizes. Breakpoints are measured against the content area each screen gets
// after the navigation suite has taken its space, never the display width.
internal val ControlHeight = 64.dp
internal val ReadingWidth = 560.dp
internal val KeypadWidth = 760.dp
internal val WideCalcMinWidth = 620.dp
internal val WideCalcMinHeight = 360.dp
internal val TwoPaneMinWidth = 720.dp
internal val MinKeyHeight = 44.dp
internal val MaxKeyHeight = 80.dp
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
        secondaryContainer = p.accent,
        onSecondaryContainer = p.onAccent,
        tertiary = p.accentText,
        onTertiary = p.onAccent,
        tertiaryContainer = p.accent,
        onTertiaryContainer = p.onAccent,
        background = p.body,
        onBackground = p.text,
        surface = p.surface,
        onSurface = p.text,
        surfaceVariant = p.control,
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

// One control shape: a pad on the body with a single outline. The outline is
// the component boundary WCAG 1.4.11 asks for, not decoration.
internal fun Modifier.controlSurface(p: CalciPalette, radius: Dp): Modifier = this
    .background(p.control, RoundedCornerShape(radius))
    .border(Hairline, p.edge, RoundedCornerShape(radius))
