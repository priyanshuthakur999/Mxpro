package dev.anilbeesetti.nextplayer.feature.player

import android.view.Display
import android.view.Window
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import kotlin.math.abs
import kotlin.math.roundToInt

private const val REFRESH_RATE_TOLERANCE = 0.5f

/**
 * While [enabled], asks the display for the highest refresh rate that is a whole multiple of the
 * video frame rate, so every frame stays on screen equally long. No new frames are generated.
 */
@Composable
fun FrameRateMatchEffect(
    player: Player,
    enabled: Boolean,
    loadFrameRate: suspend (String) -> Float?,
) {
    val window = LocalActivity.current?.window ?: return
    var mediaId by remember(player) { mutableStateOf(player.currentMediaItem?.mediaId) }
    var trackFrameRate by remember(player) { mutableStateOf(player.currentTracks.videoFrameRate()) }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                mediaId = player.currentMediaItem?.mediaId
                trackFrameRate = player.currentTracks.videoFrameRate()
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    LaunchedEffect(window, enabled, mediaId, trackFrameRate) {
        val frameRate = if (enabled) {
            trackFrameRate ?: mediaId?.let { loadFrameRate(it) }?.takeIf { it > 0f }
        } else {
            null
        }
        window.setPreferredDisplayMode(frameRate?.let { window.matchingModeId(it) } ?: 0)
    }

    DisposableEffect(window) {
        onDispose { window.setPreferredDisplayMode(0) }
    }
}

private fun Tracks.videoFrameRate(): Float? = groups
    .filter { it.type == C.TRACK_TYPE_VIDEO }
    .firstNotNullOfOrNull { group ->
        (0 until group.length)
            .firstOrNull { group.isTrackSelected(it) }
            ?.let { group.getTrackFormat(it).frameRate }
            ?.takeIf { it > 0f }
    }

/** Keeps the current resolution. Returns null if no refresh rate fits [frameRate]. */
private fun Window.matchingModeId(frameRate: Float): Int? {
    val display: Display = decorView.display ?: return null
    val current = display.mode
    return display.supportedModes
        .filter { it.physicalWidth == current.physicalWidth && it.physicalHeight == current.physicalHeight }
        .filter { mode ->
            val multiple = (mode.refreshRate / frameRate).roundToInt()
            multiple >= 1 && abs(mode.refreshRate - multiple * frameRate) < REFRESH_RATE_TOLERANCE
        }
        .maxByOrNull { it.refreshRate }
        ?.modeId
}

/** 0 hands the choice back to the system. */
private fun Window.setPreferredDisplayMode(modeId: Int) {
    if (attributes.preferredDisplayModeId == modeId) return
    attributes = attributes.apply { preferredDisplayModeId = modeId }
}
