package dev.anilbeesetti.nextplayer.core.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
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

/** Look of the volume and brightness indicators shown while swiping in the player. */
enum class GestureIndicatorStyle(@StringRes val labelRes: Int) {
    DEFAULT(R.string.gesture_indicator_default),
    PILL(R.string.gesture_indicator_pill),
    RING(R.string.gesture_indicator_ring),
    STEPS(R.string.gesture_indicator_steps),
    MINIMAL_TEXT(R.string.gesture_indicator_minimal_text),
    MINIMAL_BAR(R.string.gesture_indicator_minimal_bar),
}

/** How folders are drawn on the home screen. */
enum class FolderCardStyle(@StringRes val labelRes: Int) {
    DEFAULT(R.string.folder_style_default),
    COMPACT(R.string.folder_style_compact),
    POSTER(R.string.folder_style_poster),
    COLLAGE(R.string.folder_style_collage),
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
    SETTINGS(R.string.settings),
}

/**
 * Buttons of the bottom navigation bar. Locked ones always stay: Home is the start destination and
 * Style is the only place where the bar can be customised again.
 */
enum class NavTab(@StringRes val labelRes: Int, val locked: Boolean = false) {
    HOME(R.string.home, locked = true),
    PLAYLISTS(R.string.playlists),
    NETWORK(R.string.network),
    STYLE(R.string.style, locked = true),
    MORE(R.string.more),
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
    private const val KEY_LAYOUT_EDITING = "layout_editing"
    private const val KEY_COLLAPSIBLE = "collapsible_controls"
    private const val KEY_COLLAPSED = "controls_collapsed"
    private const val KEY_MX_LAYOUT = "mx_layout"
    private const val KEY_MINIMAL_MODE = "minimal_mode"
    private const val KEY_CONTROLS_PANEL = "controls_panel"
    private const val KEY_COMPACT_TRANSPORT = "compact_transport"
    private const val KEY_ROTATE_CONTROLS = "rotate_controls_with_video"
    private const val KEY_LAYOUT_V2 = "layout_v2"
    private const val KEY_CONTROL_OFFSETS = "control_offsets"
    private const val KEY_MATCH_FRAME_RATE = "match_frame_rate"
    private const val KEY_AMBIENT_GLOW = "ambient_glow"
    private const val KEY_FOLDER_CARD_STYLE = "folder_card_style"
    private const val KEY_RESUME_CARD = "resume_card"
    private const val KEY_GESTURE_INDICATOR = "gesture_indicator_style"
    private const val KEY_HIDDEN_NAV_TABS = "hidden_nav_tabs"
    private const val KEY_LOCKED_ORIENTATION = "locked_orientation"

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

    /** Run the display at a multiple of the video's frame rate while playing, to reduce judder. */
    var matchFrameRate by mutableStateOf(false)
        private set

    /** While on, player controls can be dragged around. */
    var layoutEditing by mutableStateOf(false)
        private set

    /** Adds an arrow to the player that hides or shows the control buttons. */
    var collapsibleControls by mutableStateOf(false)
        private set

    var controlsCollapsed by mutableStateOf(false)
        private set

    /** Drag offset per "orientation:control" key, as a fraction of the screen size. */
    var controlOffsets by mutableStateOf<Map<String, Offset>>(emptyMap())
        private set

    /** Previous, play and next sit small inside the seekbar panel instead of mid-screen. */
    var compactTransport by mutableStateOf(false)
        private set

    /** The player controls turn together with the video when it is rotated. */
    var rotateControlsWithVideo by mutableStateOf(false)
        private set

    /** Alternative arrangement of the player controls; the look stays the same. */
    var mxLayout by mutableStateOf(false)
        private set

    /** Draws a rounded panel behind the bottom player controls; glass while [glassMode] is on. */
    var controlsPanel by mutableStateOf(true)
        private set

    /** Hides the panel behind the bottom player controls. */
    var minimalMode by mutableStateOf(false)
        private set

    /** Control picked in the layout editor, as an "orientation:control" key; the nudge buttons move it. */
    var selectedControl by mutableStateOf<String?>(null)
        private set

    /** Latest nudge request from the layout editor; [ControlNudge.id] differs on every press. */
    var controlNudge by mutableStateOf<ControlNudge?>(null)
        private set

    /** Clearer glass with bright edge highlights; only visible while [glassMode] is on. */
    var liquidGlass by mutableStateOf(false)
        private set

    var controlStyle by mutableStateOf(ControlStyle.DEFAULT)
        private set

    /** Video thumbnail corner radius in dp; negative keeps the theme's shape. */
    var thumbnailCorner by mutableFloatStateOf(-1f)
        private set

    /** Soft light in the black margins around the video, taken from the video's own colors. */
    var ambientGlow by mutableStateOf(false)
        private set

    var folderCardStyle by mutableStateOf(FolderCardStyle.DEFAULT)
        private set

    /** Big "continue watching" card for the last played video at the top of the home screen. */
    var resumeCard by mutableStateOf(true)
        private set

    var gestureIndicatorStyle by mutableStateOf(GestureIndicatorStyle.DEFAULT)
        private set

    /** Bottom bar buttons the user removed; the bar shrinks to the remaining ones. */
    var hiddenNavTabs by mutableStateOf<Set<NavTab>>(emptySet())
        private set

    /**
     * Screen orientation (an ActivityInfo.SCREEN_ORIENTATION_* value) the player keeps for every
     * video while the orientation lock is on, or [NO_ORIENTATION_LOCK].
     */
    var lockedOrientation by mutableIntStateOf(NO_ORIENTATION_LOCK)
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
        matchFrameRate = p.getBoolean(KEY_MATCH_FRAME_RATE, false)
        glassMode = p.getBoolean(KEY_GLASS, false)
        glassIntensity = p.getFloat(KEY_GLASS_INTENSITY, DEFAULT_GLASS_INTENSITY).coerceIn(0f, 1f)
        topControls = (p.getString(KEY_TOP_CONTROLS, null) ?: "").split(',')
            .mapNotNull { name -> runCatching { PlayerControl.valueOf(name) }.getOrNull() }
            .toSet()
        appIconKey = p.getString(KEY_APP_ICON, DEFAULT_APP_ICON) ?: DEFAULT_APP_ICON
        layoutEditing = p.getBoolean(KEY_LAYOUT_EDITING, false)
        collapsibleControls = p.getBoolean(KEY_COLLAPSIBLE, false)
        controlsCollapsed = p.getBoolean(KEY_COLLAPSED, false)
        mxLayout = p.getBoolean(KEY_MX_LAYOUT, false)
        minimalMode = p.getBoolean(KEY_MINIMAL_MODE, false)
        controlsPanel = p.getBoolean(KEY_CONTROLS_PANEL, true)
        liquidGlass = p.getBoolean("liquid_glass", false)
        controlStyle = ControlStyle.entries.firstOrNull { it.name == p.getString("control_style", null) }
            ?: ControlStyle.DEFAULT
        thumbnailCorner = p.getFloat("thumbnail_corner", -1f)
        ambientGlow = p.getBoolean(KEY_AMBIENT_GLOW, false)
        folderCardStyle = FolderCardStyle.entries
            .firstOrNull { it.name == p.getString(KEY_FOLDER_CARD_STYLE, null) }
            ?: FolderCardStyle.DEFAULT
        resumeCard = p.getBoolean(KEY_RESUME_CARD, true)
        gestureIndicatorStyle = GestureIndicatorStyle.entries
            .firstOrNull { it.name == p.getString(KEY_GESTURE_INDICATOR, null) }
            ?: GestureIndicatorStyle.DEFAULT
        hiddenNavTabs = (p.getString(KEY_HIDDEN_NAV_TABS, null) ?: "").split(',')
            .mapNotNull { name -> runCatching { NavTab.valueOf(name) }.getOrNull() }
            .filterNot { it.locked }
            .toSet()
        // The orientation lock button was removed, so a saved lock must not stay on.
        lockedOrientation = NO_ORIENTATION_LOCK
        compactTransport = p.getBoolean(KEY_COMPACT_TRANSPORT, false)
        rotateControlsWithVideo = p.getBoolean(KEY_ROTATE_CONTROLS, false)
        controlOffsets = (p.getString(KEY_CONTROL_OFFSETS, null) ?: "").split('|')
            .mapNotNull { entry ->
                val parts = entry.split('=', ';')
                val x = parts.getOrNull(1)?.toFloatOrNull()
                val y = parts.getOrNull(2)?.toFloatOrNull()
                if (x != null && y != null) parts[0] to Offset(x, y) else null
            }
            .toMap()
        if (!p.getBoolean(KEY_LAYOUT_V2, false)) {
            if (topControls.isNotEmpty()) applyTopControls(topControls + PlayerControl.SETTINGS)
            applyCompactTransport(false)
            applyControlOffsets(controlOffsets - "collapse")
            p.edit().putBoolean(KEY_LAYOUT_V2, true).apply()
        }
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

    /** Moves every circle button to the top of the player, with the collapse button at its end. */
    fun applyAllControlsOnTop(value: Boolean) {
        applyTopControls(if (value) PlayerControl.entries.toSet() else emptySet())
        if (value) applyCollapsibleControls(true)
    }

    fun applyAppIconKey(value: String) {
        appIconKey = value
        prefs?.edit()?.putString(KEY_APP_ICON, value)?.apply()
    }

    fun applyMatchFrameRate(value: Boolean) {
        matchFrameRate = value
        prefs?.edit()?.putBoolean(KEY_MATCH_FRAME_RATE, value)?.apply()
    }

    fun applyLayoutEditing(value: Boolean) {
        layoutEditing = value
        if (!value) {
            selectedControl = null
            controlNudge = null
        }
        prefs?.edit()?.putBoolean(KEY_LAYOUT_EDITING, value)?.apply()
    }

    fun applyCollapsibleControls(value: Boolean) {
        collapsibleControls = value
        prefs?.edit()?.putBoolean(KEY_COLLAPSIBLE, value)?.apply()
    }

    fun applyControlsCollapsed(value: Boolean) {
        controlsCollapsed = value
        prefs?.edit()?.putBoolean(KEY_COLLAPSED, value)?.apply()
    }

    fun applyControlOffsets(value: Map<String, Offset>) {
        controlOffsets = value
        val encoded = value.entries.joinToString("|") { "${it.key}=${it.value.x};${it.value.y}" }
        prefs?.edit()?.putString(KEY_CONTROL_OFFSETS, encoded)?.apply()
    }

    fun applyRotateControlsWithVideo(value: Boolean) {
        rotateControlsWithVideo = value
        prefs?.edit()?.putBoolean(KEY_ROTATE_CONTROLS, value)?.apply()
    }

    fun applyCompactTransport(value: Boolean) {
        compactTransport = value
        prefs?.edit()?.putBoolean(KEY_COMPACT_TRANSPORT, value)?.apply()
    }

    fun applyMxLayout(value: Boolean) {
        mxLayout = value
        prefs?.edit()?.putBoolean(KEY_MX_LAYOUT, value)?.apply()
    }

    fun applyControlsPanel(value: Boolean) {
        controlsPanel = value
        prefs?.edit()?.putBoolean(KEY_CONTROLS_PANEL, value)?.apply()
    }

    fun applyMinimalMode(value: Boolean) {
        minimalMode = value
        prefs?.edit()?.putBoolean(KEY_MINIMAL_MODE, value)?.apply()
    }

    fun applySelectedControl(key: String?) {
        selectedControl = key
    }

    /** Moves the selected control by [dx] and [dy] pixels. */
    fun applyControlNudge(dx: Float, dy: Float) {
        val key = selectedControl ?: return
        controlNudge = ControlNudge(id = (controlNudge?.id ?: 0L) + 1L, key = key, dx = dx, dy = dy)
    }

    /** Called by the control that handled [nudge], so it is not applied twice. */
    fun consumeControlNudge(nudge: ControlNudge) {
        if (controlNudge == nudge) controlNudge = null
    }

    fun applyLiquidGlass(value: Boolean) {
        if (value) applyGlassMode(true)
        liquidGlass = value
        prefs?.edit()?.putBoolean("liquid_glass", value)?.apply()
    }

    fun applyControlStyle(value: ControlStyle) {
        controlStyle = value
        prefs?.edit()?.putString("control_style", value.name)?.apply()
    }

    fun applyThumbnailCorner(value: Float) {
        thumbnailCorner = value
        prefs?.edit()?.putFloat("thumbnail_corner", value)?.apply()
    }

    fun applyAmbientGlow(value: Boolean) {
        ambientGlow = value
        prefs?.edit()?.putBoolean(KEY_AMBIENT_GLOW, value)?.apply()
    }

    fun applyFolderCardStyle(value: FolderCardStyle) {
        folderCardStyle = value
        prefs?.edit()?.putString(KEY_FOLDER_CARD_STYLE, value.name)?.apply()
    }

    fun applyResumeCard(value: Boolean) {
        resumeCard = value
        prefs?.edit()?.putBoolean(KEY_RESUME_CARD, value)?.apply()
    }

    fun applyGestureIndicatorStyle(value: GestureIndicatorStyle) {
        gestureIndicatorStyle = value
        prefs?.edit()?.putString(KEY_GESTURE_INDICATOR, value.name)?.apply()
    }

    fun applyHiddenNavTabs(value: Set<NavTab>) {
        val allowed = value.filterNot { it.locked }.toSet()
        hiddenNavTabs = allowed
        prefs?.edit()?.putString(KEY_HIDDEN_NAV_TABS, allowed.joinToString(",") { it.name })?.apply()
    }

    fun applyLockedOrientation(value: Int) {
        lockedOrientation = value
        prefs?.edit()?.putInt(KEY_LOCKED_ORIENTATION, value)?.apply()
    }

    /** Clockwise turn of the video picture only, in degrees. Not saved. */
    var videoRotation by mutableIntStateOf(0)
        private set

    fun applyVideoRotation(value: Int) {
        videoRotation = value % 360
    }

    fun reset() {
        applyVideoRotation(0)
        applyLockedOrientation(NO_ORIENTATION_LOCK)
        applyHiddenNavTabs(emptySet())
        applyGestureIndicatorStyle(GestureIndicatorStyle.DEFAULT)
        applyAmbientGlow(false)
        applyFolderCardStyle(FolderCardStyle.DEFAULT)
        applyResumeCard(true)
        applyLiquidGlass(false)
        applyControlStyle(ControlStyle.DEFAULT)
        applyThumbnailCorner(-1f)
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
        applyMatchFrameRate(false)
        applyLayoutEditing(false)
        applyCollapsibleControls(false)
        applyControlsCollapsed(false)
        applyMxLayout(false)
        applyMinimalMode(false)
        applyControlsPanel(true)
        applyCompactTransport(false)
        applyRotateControlsWithVideo(false)
        applyControlOffsets(emptyMap())
    }

    const val NO_ACCENT = -1f
    const val NO_ORIENTATION_LOCK = -2
    const val DEFAULT_GLASS_INTENSITY = 0.5f
    const val DEFAULT_APP_ICON = "default"
}

enum class ControlStyle { DEFAULT, SOLID, OUTLINE }

/** One pixel-step move request for the control with [key]. */
data class ControlNudge(val id: Long, val key: String, val dx: Float, val dy: Float)
