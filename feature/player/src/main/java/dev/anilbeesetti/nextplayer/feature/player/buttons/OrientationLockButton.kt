package dev.anilbeesetti.nextplayer.feature.player.buttons

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.feature.player.LocalControlsVisibilityState
import dev.anilbeesetti.nextplayer.feature.player.state.rememberRotationState

/**
 * Keeps the current screen orientation for this and every other video until it is turned off.
 * Shows a closed lock while the lock is on.
 */
@Composable
fun OrientationLockButton(modifier: Modifier = Modifier) {
    val rotationState = rememberRotationState()
    val controlsVisibilityState = LocalControlsVisibilityState.current
    val locked = rotationState?.isOrientationLocked == true
    PlayerButton(
        modifier = modifier,
        enabled = rotationState != null,
        onClick = {
            rotationState?.toggleOrientationLock()
            controlsVisibilityState?.showControls()
        },
    ) {
        Icon(
            painter = painterResource(
                if (locked) R.drawable.ic_lock else R.drawable.ic_screen_rotation_alt,
            ),
            contentDescription = stringResource(R.string.control_orientation_lock),
        )
    }
}
