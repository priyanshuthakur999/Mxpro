package dev.anilbeesetti.nextplayer.core.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import dev.anilbeesetti.nextplayer.core.ui.R

/**
 * Fonts are bundled (res/font) instead of using the generic system families, because many OEM
 * skins map every generic family to one custom system font, which made the choice look broken.
 */
enum class StyleFont(@StringRes val labelRes: Int, val family: FontFamily?) {
    DEFAULT(R.string.font_default, null),
    SANS(
        R.string.font_sans,
        FontFamily(
            Font(R.font.style_sans_regular, FontWeight.Normal),
            Font(R.font.style_sans_bold, FontWeight.Bold),
        ),
    ),
    SERIF(
        R.string.font_serif,
        FontFamily(
            Font(R.font.style_serif_regular, FontWeight.Normal),
            Font(R.font.style_serif_bold, FontWeight.Bold),
        ),
    ),
    MONO(
        R.string.font_mono,
        FontFamily(
            Font(R.font.style_mono_regular, FontWeight.Normal),
            Font(R.font.style_mono_bold, FontWeight.Bold),
        ),
    ),
    CURSIVE(
        R.string.font_casual,
        FontFamily(
            Font(R.font.style_casual_regular, FontWeight.Normal),
            Font(R.font.style_casual_bold, FontWeight.Bold),
        ),
    ),
}

enum class SeekbarStyle(@StringRes val labelRes: Int) {
    DEFAULT(R.string.seekbar_style_default),
    THIN_LINE(R.string.seekbar_thin_line),
    THICK_BAR(R.string.seekbar_thick_bar),
    WAVY(R.string.seekbar_wavy),
    DOT_THUMB(R.string.seekbar_dot_thumb),
    SEGMENTED(R.string.seekbar_segmented),
}

/** Player circle buttons that can be moved between the bottom bar and the top bar. */
enum class PlayerControl(@StringRes val labelRes: Int) {
    LOCK(R.string.control_lock),
    CONTENT_SCALE(R.string.control_content_scale),
    PIP(R.string.control_pip),
    BACKGROUND_PLAY(R.string.control_background_play),
    LOOP(R.string.control_loop),
    SHUFFLE(R.string.control_shuffle),
    SPEED(R.string.control_speed),
    ROTATE(R.string.control_rotate),
}

/**
 * User-chosen look of the app (palette, accent, corners, font). Backed by SharedPreferences and
 * exposed as Compose state, so [NextPlayerTheme] recomposes instantly when a value changes.
 */
object StyleState {
    private const val FILE = "style_prefs"
    private const val KEY_PALETTE = "palette"
    private const val KEY_ACCENT = "accent_hue"
    private const val KEY_SHAPE = "shape_scale"
    private const val KEY_FONT_SCALE = "font_scale"
    private const val KEY_FONT = "font"
    private const val KEY_DYNAMIC_VIDEO = "dynamic_video_color"
    private const val KEY_SEEKBAR = "seekbar_style"
    private const val KEY_AMOLED = "amoled_black"
    private const val KEY_GLASS = "glass_mode"
    private const val KEY_GLASS_INTENSITY = "glass_intensity"
    private const val KEY_TOP_CONTROLS = "top_controls"
    private const val KEY_APP_ICON = "app_icon"

    private var prefs: SharedPreferences? = null

    var paletteId by mutableStateOf(StylePalettes.DEFAULT_ID)
        private set

    /** Hue in degrees (0..360) or [NO_ACCENT] when the palette's own accent is used. */
    var accentHue by mutableFloatStateOf(NO_ACCENT)
        private set

    /** Multiplier for corner radii; 0 = square, 1 = original, 2 = very round. */
    var shapeScale by mutableFloatStateOf(1f)
        private set

    var fontScale by mutableFloatStateOf(1f)
        private set

    var font by mutableStateOf(StyleFont.DEFAULT)
        private set

    /** Tint the player controls with the dominant color of the playing video. */
    var dynamicVideoColor by mutableStateOf(false)
        private set

    var seekbarStyle by mutableStateOf(SeekbarStyle.DEFAULT)
        private set

    /** Pure #000000 surfaces in the dark theme. Never affects the light theme. */
    var amoledBlack by mutableStateOf(false)
        private set

    var glassMode by mutableStateOf(false)
        private set

    /** 0..1: higher means stronger blur / more transparent glass. */
    var glassIntensity by mutableFloatStateOf(DEFAULT_GLASS_INTENSITY)
        private set

    /** Player controls shown in the top bar instead of the bottom bar. */
    var topControls by mutableStateOf<Set<PlayerControl>>(emptySet())
        private set

    /** Key of the launcher icon chosen in Style (see AppIcon in the app module). */
    var appIconKey by mutableStateOf(DEFAULT_APP_ICON)
        private set

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        prefs = p
        paletteId = p.getString(KEY_PALETTE, StylePalettes.DEFAULT_ID) ?: StylePalettes.DEFAULT_ID
        accentHue = p.getFloat(KEY_ACCENT, NO_ACCENT)
        shapeScale = p.getFloat(KEY_SHAPE, 1f)
        fontScale = p.getFloat(KEY_FONT_SCALE, 1f)
        font = runCatching { StyleFont.valueOf(p.getString(KEY_FONT, null) ?: "") }
            .getOrDefault(StyleFont.DEFAULT)
        dynamicVideoColor = p.getBoolean(KEY_DYNAMIC_VIDEO, false)
        seekbarStyle = runCatching { SeekbarStyle.valueOf(p.getString(KEY_SEEKBAR, null) ?: "") }
            .getOrDefault(SeekbarStyle.DEFAULT)
        amoledBlack = p.getBoolean(KEY_AMOLED, false)
        glassMode = p.getBoolean(KEY_GLASS, false)
        glassIntensity = p.getFloat(KEY_GLASS_INTENSITY, DEFAULT_GLASS_INTENSITY).coerceIn(0f, 1f)
        topControls = (p.getString(KEY_TOP_CONTROLS, null) ?: "").split(',')
            .mapNotNull { name -> runCatching { PlayerControl.valueOf(name) }.getOrNull() }
            .toSet()
        appIconKey = p.getString(KEY_APP_ICON, DEFAULT_APP_ICON) ?: DEFAULT_APP_ICON
    }

    fun applyPalette(id: String) {
        paletteId = id
        prefs?.edit()?.putString(KEY_PALETTE, id)?.apply()
    }

    fun applyAccentHue(value: Float) {
        accentHue = value
        prefs?.edit()?.putFloat(KEY_ACCENT, value)?.apply()
    }

    fun applyShapeScale(value: Float) {
        shapeScale = value
        prefs?.edit()?.putFloat(KEY_SHAPE, value)?.apply()
    }

    fun applyFontScale(value: Float) {
        fontScale = value
        prefs?.edit()?.putFloat(KEY_FONT_SCALE, value)?.apply()
    }

    fun applyFont(value: StyleFont) {
        font = value
        prefs?.edit()?.putString(KEY_FONT, value.name)?.apply()
    }

    fun applyDynamicVideoColor(value: Boolean) {
        dynamicVideoColor = value
        prefs?.edit()?.putBoolean(KEY_DYNAMIC_VIDEO, value)?.apply()
    }

    fun applySeekbarStyle(value: SeekbarStyle) {
        seekbarStyle = value
        prefs?.edit()?.putString(KEY_SEEKBAR, value.name)?.apply()
    }

    fun applyAmoledBlack(value: Boolean) {
        amoledBlack = value
        prefs?.edit()?.putBoolean(KEY_AMOLED, value)?.apply()
    }

    fun applyGlassMode(value: Boolean) {
        glassMode = value
        prefs?.edit()?.putBoolean(KEY_GLASS, value)?.apply()
    }

    fun applyGlassIntensity(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        glassIntensity = clamped
        prefs?.edit()?.putFloat(KEY_GLASS_INTENSITY, clamped)?.apply()
    }

    fun applyTopControls(value: Set<PlayerControl>) {
        topControls = value
        prefs?.edit()?.putString(KEY_TOP_CONTROLS, value.joinToString(",") { it.name })?.apply()
    }

    fun applyAppIconKey(value: String) {
        appIconKey = value
        prefs?.edit()?.putString(KEY_APP_ICON, value)?.apply()
    }

    fun reset() {
        applyPalette(StylePalettes.DEFAULT_ID)
        applyAccentHue(NO_ACCENT)
        applyShapeScale(1f)
        applyFontScale(1f)
        applyFont(StyleFont.DEFAULT)
        applyDynamicVideoColor(false)
        applySeekbarStyle(SeekbarStyle.DEFAULT)
        applyAmoledBlack(false)
        applyGlassMode(false)
        applyGlassIntensity(DEFAULT_GLASS_INTENSITY)
        applyTopControls(emptySet())
        applyAppIconKey(DEFAULT_APP_ICON)
    }

    const val NO_ACCENT = -1f
    const val DEFAULT_GLASS_INTENSITY = 0.5f
    const val DEFAULT_APP_ICON = "default"
}
