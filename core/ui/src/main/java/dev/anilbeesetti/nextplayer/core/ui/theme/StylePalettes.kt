package dev.anilbeesetti.nextplayer.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb

/** Minimal set of colors a palette needs; the rest of the Material scheme is derived from them. */
data class PaletteColors(
    val background: Color,
    val onBackground: Color,
    val primary: Color,
)

data class StylePalette(
    val id: String,
    val name: String,
    val light: PaletteColors,
    val dark: PaletteColors,
) {
    fun scheme(darkTheme: Boolean): ColorScheme = (if (darkTheme) dark else light).toScheme(darkTheme)
}

internal fun readableOn(color: Color): Color = if (color.luminance() > 0.5f) Color(0xFF101010) else Color.White

internal fun rotateHue(color: Color, degrees: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    hsv[0] = (hsv[0] + degrees) % 360f
    return Color(android.graphics.Color.HSVToColor(hsv))
}

private fun PaletteColors.toScheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val bg = background
    val fg = onBackground
    fun tint(amount: Float) = lerp(bg, fg, amount)
    val secondary = lerp(primary, fg, 0.35f)
    val tertiary = rotateHue(primary, 40f)
    return base.copy(
        primary = primary,
        onPrimary = readableOn(primary),
        primaryContainer = lerp(bg, primary, 0.28f),
        onPrimaryContainer = fg,
        secondary = secondary,
        onSecondary = readableOn(secondary),
        secondaryContainer = lerp(bg, secondary, 0.22f),
        onSecondaryContainer = fg,
        tertiary = tertiary,
        onTertiary = readableOn(tertiary),
        tertiaryContainer = lerp(bg, tertiary, 0.25f),
        onTertiaryContainer = fg,
        background = bg,
        onBackground = fg,
        surface = bg,
        onSurface = fg,
        surfaceVariant = tint(0.09f),
        onSurfaceVariant = lerp(fg, bg, 0.30f),
        outline = lerp(fg, bg, 0.55f),
        outlineVariant = lerp(fg, bg, 0.80f),
        inverseSurface = fg,
        inverseOnSurface = bg,
        inversePrimary = primary,
        surfaceDim = bg,
        surfaceBright = tint(0.10f),
        surfaceContainerLowest = bg,
        surfaceContainerLow = tint(0.03f),
        surfaceContainer = tint(0.05f),
        surfaceContainerHigh = tint(0.08f),
        surfaceContainerHighest = tint(0.11f),
    )
}

internal fun ColorScheme.withAccentHue(hue: Float, dark: Boolean): ColorScheme {
    val accent = Color.hsv(
        hue = hue,
        saturation = if (dark) 0.5f else 0.7f,
        value = if (dark) 0.95f else 0.6f,
    )
    return copy(
        primary = accent,
        onPrimary = readableOn(accent),
        primaryContainer = lerp(surface, accent, 0.28f),
        onPrimaryContainer = onSurface,
        inversePrimary = accent,
    )
}

private fun p(bg: Long, fg: Long, primary: Long) = PaletteColors(Color(bg), Color(fg), Color(primary))

object StylePalettes {
    /** Id of the "no custom palette" option: the app's original colors (or dynamic colors). */
    const val DEFAULT_ID = "default"

    val all: List<StylePalette> = listOf(
        StylePalette(
            id = "ink",
            name = "Ink",
            light = p(0xFFF4F4F2, 0xFF111111, 0xFF222222),
            dark = p(0xFF0B0B0B, 0xFFEDEDED, 0xFFFFFFFF),
        ),
        StylePalette(
            id = "sage",
            name = "Sage",
            light = p(0xFFF2F5EE, 0xFF1D2A1F, 0xFF5B7F5F),
            dark = p(0xFF0F1511, 0xFFE3EBE2, 0xFF9DBF9F),
        ),
        StylePalette(
            id = "dusk",
            name = "Dusk",
            light = p(0xFFF3F1F8, 0xFF211E2E, 0xFF6B5B95),
            dark = p(0xFF110F19, 0xFFEAE6F6, 0xFFB7A6F0),
        ),
        StylePalette(
            id = "sand",
            name = "Sand",
            light = p(0xFFF7F1E5, 0xFF2B2419, 0xFFA8702F),
            dark = p(0xFF16120C, 0xFFF0E6D2, 0xFFE0B073),
        ),
        StylePalette(
            id = "rose",
            name = "Rosé",
            light = p(0xFFFBF1F2, 0xFF2E1B20, 0xFFB4536B),
            dark = p(0xFF1A1013, 0xFFF5E1E5, 0xFFF0A1B4),
        ),
        StylePalette(
            id = "ocean",
            name = "Ocean",
            light = p(0xFFEDF4F7, 0xFF12262F, 0xFF1F7A99),
            dark = p(0xFF09141A, 0xFFDCEBF1, 0xFF6CC3E0),
        ),
        StylePalette(
            id = "ember",
            name = "Ember",
            light = p(0xFFFAEFE9, 0xFF2A1710, 0xFFC94E24),
            dark = p(0xFF140C09, 0xFFF4E2D8, 0xFFFF8A5B),
        ),
        StylePalette(
            id = "nord",
            name = "Nord",
            light = p(0xFFECEFF4, 0xFF2E3440, 0xFF5E81AC),
            dark = p(0xFF2B303B, 0xFFECEFF4, 0xFF88C0D0),
        ),
        StylePalette(
            id = "mocha",
            name = "Mocha",
            light = p(0xFFF2EAE5, 0xFF2C211C, 0xFF8B5E4B),
            dark = p(0xFF1A130F, 0xFFEADFD8, 0xFFE0A98F),
        ),
        StylePalette(
            id = "terminal",
            name = "Terminal",
            light = p(0xFFF0F6F0, 0xFF0F1F12, 0xFF1F8A3C),
            dark = p(0xFF050805, 0xFFCDEBCF, 0xFF39FF7A),
        ),
        StylePalette(
            id = "slate",
            name = "Slate",
            light = p(0xFFF1F3F5, 0xFF1B2127, 0xFF4A5C6A),
            dark = p(0xFF0F1317, 0xFFE2E7EB, 0xFF9FB3C2),
        ),
        StylePalette(
            id = "lavender",
            name = "Lavender Mist",
            light = p(0xFFF6F2FA, 0xFF261F30, 0xFF8E6BB8),
            dark = p(0xFF15101B, 0xFFEFE6F8, 0xFFD2B2F5),
        ),
    )

    fun find(id: String): StylePalette? = all.firstOrNull { it.id == id }
}
