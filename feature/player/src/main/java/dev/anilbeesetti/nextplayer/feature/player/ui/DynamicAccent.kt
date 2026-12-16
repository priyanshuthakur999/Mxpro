package dev.anilbeesetti.nextplayer.feature.player.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Re-themes [content] with the dominant color of the playing video as `primary`, which the
 * seekbar, buttons and indicators already use. Falls back to the normal theme when the setting is
 * off or no color could be extracted.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun VideoAccentTheme(player: Player, content: @Composable () -> Unit) {
    val accent = rememberVideoAccent(player = player)
    val scheme = MaterialTheme.colorScheme
    // Always wrap, so the content's state is kept when the accent appears or changes.
    MaterialTheme(
        colorScheme = if (accent == null) {
            scheme
        } else {
            scheme.copy(
                primary = accent,
                onPrimary = if (accent.luminance() > 0.5f) Color(0xFF101010) else Color.White,
                primaryContainer = lerp(scheme.surface, accent, 0.28f),
                inversePrimary = accent,
            )
        },
        shapes = MaterialTheme.shapes,
        typography = MaterialTheme.typography,
        motionScheme = MaterialTheme.motionScheme,
        content = content,
    )
}

@Composable
private fun rememberVideoAccent(player: Player): Color? {
    val enabled = StyleState.dynamicVideoColor
    val appContext = LocalContext.current.applicationContext
    var mediaUri by remember(player) { mutableStateOf<Uri?>(null) }
    var accent by remember(player) { mutableStateOf<Color?>(null) }

    DisposableEffect(player, enabled) {
        if (!enabled) {
            mediaUri = null
            return@DisposableEffect onDispose {}
        }
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                mediaUri = mediaItem?.localConfiguration?.uri
            }
        }
        mediaUri = player.currentMediaItem?.localConfiguration?.uri
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    // One extraction per media item (results are cached), never per frame.
    LaunchedEffect(enabled, mediaUri) {
        val uri = mediaUri
        accent = if (!enabled || uri == null) {
            null
        } else {
            VideoAccentExtractor.accentFor(appContext, uri)?.let { Color(it) }
        }
    }
    return if (enabled) accent else null
}

internal object VideoAccentExtractor {
    private const val SAMPLE_SIZE = 48
    private const val HUE_BUCKETS = 12
    private const val NO_COLOR = 0
    private val cache = LruCache<String, Int>(32)

    /** Dominant ARGB color of the video, or null when it cannot be read or has no usable color. */
    suspend fun accentFor(context: Context, uri: Uri): Int? {
        val key = uri.toString()
        cache.get(key)?.let { return it.takeIf { color -> color != NO_COLOR } }
        val color = withContext(Dispatchers.IO) { extract(context, uri) }
        cache.put(key, color ?: NO_COLOR)
        return color
    }

    private fun extract(context: Context, uri: Uri): Int? {
        // Reading frames from remote streams would block on the network, so only local media is used.
        if (uri.scheme != "content" && uri.scheme != "file") return null
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val durationMs = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            // The very first frame is often black, so sample a little into the video, then the middle.
            listOf(10L, 50L).firstNotNullOfOrNull { percent ->
                val frame = frameAt(retriever, durationMs * 1000L * percent / 100L)
                frame?.let { bitmap -> dominantColor(bitmap).also { bitmap.recycle() } }
            }
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun frameAt(retriever: MediaMetadataRetriever, timeUs: Long): Bitmap? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            retriever.getScaledFrameAtTime(
                timeUs,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                SAMPLE_SIZE,
                SAMPLE_SIZE,
            )
        } else {
            retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let {
                Bitmap.createScaledBitmap(it, SAMPLE_SIZE, SAMPLE_SIZE, true).also { scaled ->
                    if (scaled !== it) it.recycle()
                }
            }
        }
    } catch (_: Exception) {
        null
    }

    /** Weighted hue histogram: vivid, bright pixels count most; grey/black frames return null. */
    private fun dominantColor(bitmap: Bitmap): Int? {
        val width = bitmap.width
        val height = bitmap.height
        if (width == 0 || height == 0) return null
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val weights = FloatArray(HUE_BUCKETS)
        val hueSums = FloatArray(HUE_BUCKETS)
        val satSums = FloatArray(HUE_BUCKETS)
        val hsv = FloatArray(3)
        for (pixel in pixels) {
            AndroidColor.colorToHSV(pixel, hsv)
            if (hsv[1] < 0.25f || hsv[2] < 0.2f) continue
            val bucket = (hsv[0] / (360f / HUE_BUCKETS)).toInt().coerceIn(0, HUE_BUCKETS - 1)
            val weight = hsv[1] * hsv[2]
            weights[bucket] += weight
            hueSums[bucket] += hsv[0] * weight
            satSums[bucket] += hsv[1] * weight
        }
        val best = weights.indices.maxByOrNull { weights[it] } ?: return null
        if (weights[best] <= 0f) return null

        val hue = hueSums[best] / weights[best]
        val saturation = (satSums[best] / weights[best]).coerceIn(0.45f, 0.9f)
        // Forced bright so it stays readable on the dark player controls.
        return AndroidColor.HSVToColor(floatArrayOf(hue, saturation, 0.9f))
    }
}
