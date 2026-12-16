package dev.anilbeesetti.nextplayer.feature.player.ui.controls

import androidx.compose.ui.res.stringResource
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import dev.anilbeesetti.nextplayer.core.model.VideoContentScale
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.theme.PlayerControl
import dev.anilbeesetti.nextplayer.feature.player.buttons.LoopButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.PlaybackSpeedButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.PlayerButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.OrientationLockButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.RotateButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.SettingsButton
import dev.anilbeesetti.nextplayer.feature.player.buttons.ShuffleButton
import dev.anilbeesetti.nextplayer.feature.player.extensions.drawableRes

/** Click handlers for the circle buttons that can live in either the top or the bottom bar. */
class PlayerControlActions(
    val videoContentScale: VideoContentScale,
    val isPipSupported: Boolean,
    val onLockControlsClick: () -> Unit,
    val onVideoContentScaleClick: () -> Unit,
    val onVideoContentScaleLongClick: () -> Unit,
    val onPictureInPictureClick: () -> Unit,
    val onPlayInBackgroundClick: () -> Unit,
    val onPlaybackSpeedClick: () -> Unit,
)

/** Controls that can actually be shown on this device, in display order. */
fun availablePlayerControls(isPipSupported: Boolean, isTv: Boolean): List<PlayerControl> =
    PlayerControl.entries.filter {
        when (it) {
            PlayerControl.PIP -> isPipSupported
            PlayerControl.ROTATE -> !isTv
            else -> true
        }
    }

@Composable
fun PlayerControlButton(
    control: PlayerControl,
    player: Player?,
    actions: PlayerControlActions,
) {
    when (control) {
        PlayerControl.LOCK -> PlayerButton(onClick = actions.onLockControlsClick) {
            Icon(painter = painterResource(R.drawable.ic_lock_open), contentDescription = null)
        }

        PlayerControl.CONTENT_SCALE -> PlayerButton(
            onClick = actions.onVideoContentScaleClick,
            onLongClick = actions.onVideoContentScaleLongClick,
        ) {
            Icon(
                painter = painterResource(actions.videoContentScale.drawableRes()),
                contentDescription = null,
            )
        }

        PlayerControl.PIP -> PlayerButton(onClick = actions.onPictureInPictureClick) {
            Icon(painter = painterResource(R.drawable.ic_pip), contentDescription = null)
        }

        PlayerControl.BACKGROUND_PLAY -> PlayerButton(onClick = actions.onPlayInBackgroundClick) {
            Icon(painter = painterResource(R.drawable.ic_headset), contentDescription = null)
        }

        PlayerControl.LOOP -> LoopButton(player = player)
        PlayerControl.SHUFFLE -> ShuffleButton(player = player)
        PlayerControl.SPEED -> PlaybackSpeedButton(
            player = player,
            onClick = actions.onPlaybackSpeedClick,
        )

        PlayerControl.ROTATE -> RotateButton()

        PlayerControl.ORIENTATION_LOCK -> OrientationLockButton()

        PlayerControl.SETTINGS -> SettingsButton()
    }
}

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerControlsRow(
    controls: List<PlayerControl>,
    player: Player?,
    actions: PlayerControlActions,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    if (isCustomControlLayout()) {
        // Wraps instead of scrolling: a scrolling row would clip buttons dragged out of it.
        FlowRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, alignment = alignment),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            controls.forEach { MovablePlayerControl(it, player, actions) }
            trailing?.invoke()
        }
        return
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(state = rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, alignment = alignment),
    ) {
        controls.forEach { MovablePlayerControl(it, player, actions) }
        trailing?.invoke()
    }
}

/**
 * True when the circle buttons moved to the top bar show the expander at their end, which then
 * replaces the expander of the bottom bar.
 */
fun topRowHasExpander(isPipSupported: Boolean, isTv: Boolean, overflowMenu: Boolean): Boolean =
    StyleState.collapsibleControls && !overflowMenu &&
        availablePlayerControls(isPipSupported = isPipSupported, isTv = isTv)
            .any { it in StyleState.topControls }

/** Hides or shows the player's circle buttons. Points right when open, left when hidden. */
@Composable
fun ControlsExpanderButton(modifier: Modifier = Modifier) {
    val collapsed = StyleState.controlsCollapsed && !StyleState.layoutEditing
    PlayerButton(
        modifier = modifier.movable("collapse"),
        onClick = { StyleState.applyControlsCollapsed(!StyleState.controlsCollapsed) },
    ) {
        Icon(
            imageVector = if (collapsed) {
                Icons.AutoMirrored.Rounded.KeyboardArrowLeft
            } else {
                Icons.AutoMirrored.Rounded.KeyboardArrowRight
            },
            contentDescription = stringResource(
                if (collapsed) R.string.show_controls else R.string.hide_controls,
            ),
        )
    }
}

@Composable
fun MovablePlayerControl(control: PlayerControl, player: Player?, actions: PlayerControlActions) {
    Box(modifier = Modifier.movable("control_${control.name}")) {
        PlayerControlButton(control = control, player = player, actions = actions)
    }
}
