package dev.anilbeesetti.nextplayer.core.ui.theme

import android.content.Context
import android.os.Build
import android.view.WindowManager
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
private fun isBlurApiAvailable() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@RequiresApi(Build.VERSION_CODES.S)
private fun crossWindowBlurEnabled(context: Context): Boolean {
    val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    return runCatching { windowManager?.isCrossWindowBlurEnabled == true }.getOrDefault(false)
}

/**
 * True when the system can blur what is behind a window: Android 12+ and the device/user has not
 * turned cross-window blur off (battery saver, low-end GPUs and developer options can disable it).
 */
fun supportsWindowBlur(context: Context): Boolean =
    isBlurApiAvailable() && crossWindowBlurEnabled(context)

/**
 * Frosted-glass fill for player controls: a translucent white gradient with a light rim.
 * [rim] is the border tint (use a darker color on light surfaces where white would vanish).
 * Does nothing unless Glass mode is enabled. Compose has no backdrop blur over a video surface,
 * so controls always use this translucent look; real blur is applied to dialogs.
 */
@Composable
fun Modifier.glassSurface(shape: Shape, rim: Color = Color.White, clip: Boolean = true): Modifier {
    if (!StyleState.glassMode) return this
    val intensity = StyleState.glassIntensity
    if (StyleState.liquidGlass) return liquidGlassSurface(shape, rim, intensity, clip)
    return frostedGlassSurface(shape, rim, intensity, clip)
}

/**
 * Glass look of the player's own buttons and box. It is always on, whatever Glass mode says:
 * liquid glass while Liquid glass is on, normal frosted glass otherwise. A faint dark base keeps
 * icons and text readable over bright video.
 */
@Composable
fun Modifier.playerGlassSurface(
    shape: Shape,
    rim: Color = Color.White,
    clip: Boolean = true,
): Modifier {
    val intensity = if (StyleState.glassMode) StyleState.glassIntensity else StyleState.DEFAULT_GLASS_INTENSITY
    val base = (if (clip) this.clip(shape) else this).background(Color.Black.copy(alpha = 0.18f), shape)
    return if (StyleState.liquidGlass && StyleState.glassMode) {
        base.liquidGlassSurface(shape, rim, intensity, clip = false)
    } else {
        base.frostedGlassSurface(shape, rim, intensity, clip = false)
    }
}

private fun Modifier.frostedGlassSurface(
    shape: Shape,
    rim: Color,
    intensity: Float,
    clip: Boolean,
): Modifier {
    val fill = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = 0.14f + 0.22f * intensity),
            Color.White.copy(alpha = 0.06f + 0.14f * intensity),
        ),
    )
    val rimBrush = Brush.verticalGradient(
        listOf(rim.copy(alpha = 0.45f), rim.copy(alpha = 0.08f)),
    )
    return (if (clip) clip(shape) else this)
        .background(brush = fill, shape = shape)
        .border(width = 1.dp, brush = rimBrush, shape = shape)
}

/**
 * Surface of the panel behind the bottom player controls. With the glass box on it is glass that
 * follows the theme (liquid glass when Liquid glass is on); otherwise it follows Glass mode.
 */
@Composable
fun Modifier.controlsPanelSurface(shape: Shape): Modifier = when {
    StyleState.glassBox -> playerGlassSurface(shape = shape, clip = false)
    StyleState.glassMode -> glassSurface(shape = shape, clip = false)
    else -> background(color = Color.Black.copy(alpha = 0.5f), shape = shape)
}

/** Nearly clear body, a soft top sheen and light catching opposite edges. */
private fun Modifier.liquidGlassSurface(
    shape: Shape,
    rim: Color,
    intensity: Float,
    clip: Boolean,
): Modifier = (if (clip) clip(shape) else this)
    .background(Color.White.copy(alpha = 0.04f + 0.12f * intensity), shape)
    .background(
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.22f),
            0.45f to Color.Transparent,
            1f to Color.White.copy(alpha = 0.10f),
        ),
        shape,
    )
    .border(
        width = 1.2.dp,
        brush = Brush.linearGradient(
            0f to rim.copy(alpha = 0.85f),
            0.3f to rim.copy(alpha = 0.10f),
            0.7f to rim.copy(alpha = 0.10f),
            1f to rim.copy(alpha = 0.60f),
        ),
        shape = shape,
    )

/** Dialog container color: translucent in Glass mode (more opaque when real blur is unavailable). */
@Composable
fun glassDialogContainerColor(default: Color): Color {
    if (!StyleState.glassMode) return default
    val blurred = supportsWindowBlur(LocalContext.current)
    val intensity = StyleState.glassIntensity
    val alpha = if (blurred) 0.80f - 0.40f * intensity else 0.96f - 0.16f * intensity
    return default.copy(alpha = alpha)
}

/**
 * Call from inside a dialog's content. On Android 12+ with cross-window blur enabled it blurs
 * everything behind the dialog; otherwise it does nothing and [glassDialogContainerColor] keeps
 * the dialog readable with a semi-transparent fallback.
 */
@Composable
fun GlassDialogWindowEffect() {
    val view = LocalView.current
    val context = LocalContext.current
    val enabled = StyleState.glassMode
    val intensity = StyleState.glassIntensity
    SideEffect {
        if (!enabled || !supportsWindowBlur(context)) return@SideEffect
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        applyBlurBehind(window, (8f + 72f * intensity).toInt())
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun applyBlurBehind(window: android.view.Window, radiusPx: Int) {
    runCatching {
        window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        val params = window.attributes
        params.blurBehindRadius = radiusPx
        window.attributes = params
    }
}

/**
 * Makes every surface role translucent so cards, bars, sheets and menus let [glassBackdrop] show
 * through. Higher [intensity] means more transparent glass; alpha never drops below 0.55 so text
 * stays readable.
 */
internal fun ColorScheme.withGlassSurfaces(intensity: Float): ColorScheme {
    val alpha = 0.90f - 0.35f * intensity.coerceIn(0f, 1f)
    return copy(
        background = background.copy(alpha = alpha),
        surface = surface.copy(alpha = alpha),
        surfaceDim = surfaceDim.copy(alpha = alpha),
        surfaceBright = surfaceBright.copy(alpha = alpha),
        surfaceContainerLowest = surfaceContainerLowest.copy(alpha = alpha),
        surfaceContainerLow = surfaceContainerLow.copy(alpha = alpha),
        surfaceContainer = surfaceContainer.copy(alpha = alpha),
        surfaceContainerHigh = surfaceContainerHigh.copy(alpha = alpha),
        surfaceContainerHighest = surfaceContainerHighest.copy(alpha = alpha),
    )
}

/**
 * Soft color wash drawn behind the whole app in Glass mode. Translucent surfaces are meaningless
 * over a flat color, so this gives the glass something to refract. No-op when Glass mode is off.
 */
@Composable
fun Modifier.glassBackdrop(): Modifier {
    if (!StyleState.glassMode) return this
    val scheme = MaterialTheme.colorScheme
    val base = scheme.background.copy(alpha = 1f)
    val brush = Brush.linearGradient(
        listOf(
            lerp(base, scheme.primary, 0.32f),
            lerp(base, scheme.tertiary, 0.22f),
            base,
        ),
    )
    return background(brush = brush)
}
