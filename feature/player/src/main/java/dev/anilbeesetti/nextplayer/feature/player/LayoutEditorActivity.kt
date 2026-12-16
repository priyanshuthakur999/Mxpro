package dev.anilbeesetti.nextplayer.feature.player

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.state.rememberProgressStateWithTickInterval
import dev.anilbeesetti.nextplayer.core.data.repository.PreferencesRepository
import dev.anilbeesetti.nextplayer.core.model.ControlButtonsPosition
import dev.anilbeesetti.nextplayer.core.model.PlayerPreferences
import dev.anilbeesetti.nextplayer.core.model.VideoContentScale
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.theme.NextPlayerTheme
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import dev.anilbeesetti.nextplayer.feature.player.state.rememberChaptersState
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.ControlGridSize
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.ControlsBottomView
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.ControlsMiddleView
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.ControlsTopView
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.MxBottomView
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.MxQuickRow
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.PlayerControlActions
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.PlayerSeekbar
import dev.anilbeesetti.nextplayer.feature.player.ui.preview.rememberPreviewPlayer
import org.koin.android.ext.android.inject

/** Arranges the player's controls on an empty screen, without any video playing. */
class LayoutEditorActivity : ComponentActivity() {

    private val preferencesRepository: PreferencesRepository by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            val preferences by preferencesRepository.playerPreferences.collectAsStateWithLifecycle()
            NextPlayerTheme(darkTheme = true) {
                LayoutEditor(
                    preferences = preferences,
                    onRotate = ::switchOrientation,
                    onDone = ::finish,
                )
            }
        }
    }

    // The controls are draggable only while this screen is in front.
    override fun onStart() {
        super.onStart()
        StyleState.applyLayoutEditing(true)
    }

    override fun onStop() {
        StyleState.applyLayoutEditing(false)
        super.onStop()
    }

    private fun switchOrientation() {
        requestedOrientation =
            if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun LayoutEditor(preferences: PlayerPreferences, onRotate: () -> Unit, onDone: () -> Unit) {
    val player = rememberPreviewPlayer()
    val progressState = rememberProgressStateWithTickInterval(player = player)
    val chaptersState = rememberChaptersState(player = player, progressState = progressState)
    val mxLayout = StyleState.mxLayout
    val portrait = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT
    val alignment = when (preferences.controlButtonsPosition) {
        ControlButtonsPosition.LEFT -> Alignment.Start
        ControlButtonsPosition.RIGHT -> Alignment.End
    }
    val actions = PlayerControlActions(
        videoContentScale = VideoContentScale.BEST_FIT,
        isPipSupported = true,
        onLockControlsClick = {},
        onVideoContentScaleClick = {},
        onVideoContentScaleLongClick = {},
        onPictureInPictureClick = {},
        onPlayInBackgroundClick = {},
        onPlaybackSpeedClick = {},
    )
    val bottomModifier = Modifier.padding(bottom = preferences.controlsBottomOffset.dp)

    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        if (StyleState.snapToGrid) {
            Canvas(Modifier.matchParentSize()) {
                val cell = ControlGridSize.toPx()
                val color = Color.White.copy(alpha = 0.15f)
                var x = cell
                while (x < size.width) {
                    drawLine(color, Offset(x, 0f), Offset(x, size.height))
                    x += cell
                }
                var y = cell
                while (y < size.height) {
                    drawLine(color, Offset(0f, y), Offset(size.width, y))
                    y += cell
                }
            }
        }
        Column {
            ControlsTopView(
                title = stringResource(R.string.move_controls),
                videoDecoderMode = null,
                player = player,
                controlsAlignment = alignment,
                controlActions = actions,
                overflowMenu = mxLayout,
            )
            if (mxLayout) MxQuickRow(player = player, actions = actions)
            Spacer(Modifier.weight(1f))
            if (mxLayout) {
                MxBottomView(
                    modifier = bottomModifier,
                    player = player,
                    actions = actions,
                    positionMs = 0L,
                    durationMs = 0L,
                    showRemainingTime = false,
                    onToggleTimeDisplay = {},
                    chapterTitle = null,
                    onChaptersClick = {},
                ) {
                    PlayerSeekbar(position = 0f, duration = 1f, chapters = emptyList(), onSeek = {}, onSeekFinished = {})
                }
            } else {
                ControlsBottomView(
                    modifier = bottomModifier,
                    player = player,
                    progressState = progressState,
                    chaptersState = chaptersState,
                    controlsAlignment = alignment,
                    videoContentScale = VideoContentScale.BEST_FIT,
                    isPipSupported = true,
                    showRemainingTime = false,
                    onToggleTimeDisplay = {},
                    onChaptersClick = {},
                    onVideoContentScaleClick = {},
                    onVideoContentScaleLongClick = {},
                    onLockControlsClick = {},
                    onPictureInPictureClick = {},
                    onPlaybackSpeedClick = {},
                    onPlayInBackgroundClick = {},
                    onSeek = {},
                    onSeekEnd = {},
                )
            }
        }
        if (!mxLayout && !StyleState.compactTransport) ControlsMiddleView(player = player)
        Column(
            // Kept clear of the play buttons in the middle of the screen.
            modifier = Modifier.padding(top = if (portrait) 180.dp else 0.dp, bottom = if (portrait) 0.dp else 130.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (portrait) {
                Text(
                    text = stringResource(R.string.move_controls_hint),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { StyleState.applyControlOffsets(emptyMap()) }) {
                    Text(text = stringResource(R.string.reset_positions))
                }
                FilledTonalButton(onClick = onRotate) {
                    Text(text = stringResource(R.string.screen_rotation))
                }
                Button(onClick = onDone) {
                    Text(text = stringResource(R.string.done))
                }
            }
        }
    }
}
