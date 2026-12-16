package dev.anilbeesetti.nextplayer.feature.player.state

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import android.view.Surface
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.media3.common.Player
import androidx.media3.common.listen
import androidx.media3.common.util.UnstableApi
import dev.anilbeesetti.nextplayer.core.model.ScreenOrientation
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import dev.anilbeesetti.nextplayer.feature.player.extensions.isPortrait

@Composable
fun rememberRotationState(): RotationState? {
    val activity = LocalActivity.current ?: return null
    return remember(activity) { RotationState(activity = activity) }
}

@Stable
class RotationState(private val activity: Activity) {
    val isOrientationLocked: Boolean
        get() = StyleState.lockedOrientation != StyleState.NO_ORIENTATION_LOCK

    /** Steps through all four sides: portrait, landscape, reverse portrait, reverse landscape. */
    fun rotate() {
        val next = when (currentOrientation()) {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT ->
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE ->
                ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT

            ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT ->
                ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE

            else -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        if (isOrientationLocked) {
            // Rotating while locked moves the lock to the new orientation, so it is remembered.
            lockTo(next)
        } else {
            activity.requestedOrientation = next
        }
    }

    /** Locks the orientation the screen has right now for every video, or releases the lock. */
    fun toggleOrientationLock() {
        if (isOrientationLocked) {
            StyleState.applyLockedOrientation(StyleState.NO_ORIENTATION_LOCK)
            // Back to the player's normal orientation setting; PlayerOrientationEffect re-applies it.
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        } else {
            lockTo(currentOrientation())
        }
    }

    private fun lockTo(orientation: Int) {
        StyleState.applyLockedOrientation(orientation)
        activity.requestedOrientation = orientation
    }

    private fun currentOrientation(): Int {
        @Suppress("DEPRECATION")
        val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display?.rotation ?: Surface.ROTATION_0
        } else {
            activity.windowManager.defaultDisplay.rotation
        }
        val isPortrait =
            activity.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
        return when {
            isPortrait && rotation == Surface.ROTATION_180 ->
                ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT

            isPortrait -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

            rotation == Surface.ROTATION_270 -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE

            else -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
    }
}

/** Applies player-wide orientation policy even when the rotate button is hidden or controls are locked. */
@UnstableApi
@Composable
fun PlayerOrientationEffect(
    player: Player,
    screenOrientation: ScreenOrientation,
    orientationOverride: Int? = null,
) {
    val activity = LocalActivity.current ?: return
    val lockedOrientation = StyleState.lockedOrientation
    LaunchedEffect(
        activity,
        player,
        screenOrientation,
        orientationOverride,
        lockedOrientation,
    ) {
        // The orientation lock keeps one orientation for every video until it is turned off.
        if (orientationOverride == null && lockedOrientation != StyleState.NO_ORIENTATION_LOCK) {
            activity.requestedOrientation = lockedOrientation
            return@LaunchedEffect
        }
        if (orientationOverride != null) {
            activity.requestedOrientation = if (orientationOverride == 99999) {
                activity.videoBasedOrientation(player)
            } else {
                orientationOverride
            }
        } else if (activity.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
            activity.requestedOrientation = when (screenOrientation) {
                ScreenOrientation.AUTOMATIC -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR

                ScreenOrientation.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

                ScreenOrientation.LANDSCAPE_REVERSE ->
                    ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE

                ScreenOrientation.LANDSCAPE_AUTO -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

                ScreenOrientation.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT

                ScreenOrientation.VIDEO_ORIENTATION -> activity.videoBasedOrientation(
                    player = player,
                )
            }
        }
        player.listen { events ->
            if ((
                    orientationOverride == 99999 ||
                        (
                            orientationOverride == null &&
                                screenOrientation == ScreenOrientation.VIDEO_ORIENTATION
                            )
                    ) &&
                events.contains(Player.EVENT_VIDEO_SIZE_CHANGED)
            ) {
                activity.requestedOrientation = activity.videoBasedOrientation(player)
            }
        }
    }
}

@UnstableApi
private fun Activity.videoBasedOrientation(player: Player) = when {
    player.videoSize.width == 0 || player.videoSize.height == 0 -> requestedOrientation
    player.videoSize.isPortrait -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
    else -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
}
