package dev.anilbeesetti.nextplayer.feature.player.ui

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

private const val SAMPLE_WIDTH = 32
private const val SAMPLE_HEIGHT = 18
private const val SAMPLE_INTERVAL_MILLIS = 3000L
private const val MIN_POSITION_CHANGE_MILLIS = 1000L
private const val GLOW_ALPHA = 0.6f
private const val CROSSFADE_MILLIS = 1200
private const val BLUR_RADIUS_DP = 40

/**
 * Soft glow of the video's own colors, drawn behind the video so it shows in the black margins
 * around it. A tiny frame is read from the file every few seconds (only while the position
 * changes), stretched over the whole screen and blurred, so it costs almost nothing. Only local
 * videos are supported, because reading frames from a stream would block on the network.
 */
@Composable
internal fun AmbientGlow(player: Player, modifier: Modifier = Modifier) {
    val appContext = LocalContext.current.applicationContext
    var mediaUri by remember(player) {
        mutableStateOf(player.currentMediaItem?.localConfiguration?.uri)
    }
    var glow by remember(player) { mutableStateOf<ImageBitmap?>(null) }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                mediaUri = mediaItem?.localConfiguration?.uri
            }
        }
        mediaUri = player.currentMediaItem?.localConfiguration?.uri
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    LaunchedEffect(player, mediaUri) {
        glow = null
        val uri = mediaUri ?: return@LaunchedEffect
        if (uri.scheme != "content" && uri.scheme != "file") return@LaunchedEffect
        val retriever = withContext(Dispatchers.IO) { openRetriever(appContext, uri) }
            ?: return@LaunchedEffect
        try {
            var lastSampleMillis = Long.MIN_VALUE
            while (isActive) {
                val positionMillis = player.currentPosition
                if (glow == null || abs(positionMillis - lastSampleMillis) >= MIN_POSITION_CHANGE_MILLIS) {
                    lastSampleMillis = positionMillis
                    val frame = withContext(Dispatchers.IO) {
                        sampleFrame(retriever, positionMillis * 1000L)
                    }
                    if (frame != null) glow = frame.asImageBitmap()
                }
                delay(SAMPLE_INTERVAL_MILLIS)
            }
        } finally {
            withContext(Dispatchers.IO) { runCatching { retriever.release() } }
        }
    }

    Crossfade(
        targetState = glow,
        animationSpec = tween(durationMillis = CROSSFADE_MILLIS),
        modifier = modifier
            .fillMaxSize()
            .then(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Modifier.blur(radius = BLUR_RADIUS_DP.dp)
                } else {
                    Modifier
                },
            ),
        label = "ambient_glow",
    ) { bitmap ->
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                filterQuality = FilterQuality.Medium,
                alpha = GLOW_ALPHA,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private fun openRetriever(context: Context, uri: Uri): MediaMetadataRetriever? {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        retriever
    } catch (_: Exception) {
        runCatching { retriever.release() }
        null
    }
}

private fun sampleFrame(retriever: MediaMetadataRetriever, timeUs: Long): Bitmap? = try {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
        retriever.getScaledFrameAtTime(
            timeUs,
            MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
            SAMPLE_WIDTH,
            SAMPLE_HEIGHT,
        )
    } else {
        retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let {
            Bitmap.createScaledBitmap(it, SAMPLE_WIDTH, SAMPLE_HEIGHT, true).also { scaled ->
                if (scaled !== it) it.recycle()
            }
        }
    }
} catch (_: Exception) {
    null
}
