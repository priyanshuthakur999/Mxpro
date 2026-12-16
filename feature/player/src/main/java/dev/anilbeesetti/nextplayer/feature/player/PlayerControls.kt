package dev.anilbeesetti.nextplayer.feature.player

import androidx.activity.compose.LocalActivity
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.state.ProgressStateWithTickInterval
import dev.anilbeesetti.nextplayer.core.common.extensions.isTelevision
import dev.anilbeesetti.nextplayer.core.model.ControlButtonsPosition
import dev.anilbeesetti.nextplayer.core.model.PlayerPreferences
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import dev.anilbeesetti.nextplayer.feature.player.extensions.nameRes
import dev.anilbeesetti.nextplayer.feature.player.state.ChaptersState
import dev.anilbeesetti.nextplayer.feature.player.state.ControlsVisibilityState
import dev.anilbeesetti.nextplayer.feature.player.state.SeekGestureState
import dev.anilbeesetti.nextplayer.feature.player.state.VideoZoomAndContentScaleState
import dev.anilbeesetti.nextplayer.feature.player.state.seekAmountFormatted
import dev.anilbeesetti.nextplayer.feature.player.state.seekToPositionFormated
import dev.anilbeesetti.nextplayer.feature.player.ui.InfoView
import dev.anilbeesetti.nextplayer.feature.player.ui.OverlayView
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.ControlGridSize
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.ControlsBottomView
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.ControlsMiddleView
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.ControlsTopView
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.MxBottomView
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.MxQuickRow
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.PlayerControlActions
import dev.anilbeesetti.nextplayer.feature.player.ui.controls.PlayerSeekbar
import dev.anilbeesetti.nextplayer.feature.player.ui.titleOrDefault
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.DecoderMode

@OptIn(UnstableApi::class)
@Composable
fun PlayerControls(
    player: Player?,
    title: String,
    playerPreferences: PlayerPreferences,
    videoDecoderMode: DecoderMode?,
    controlsVisibilityState: ControlsVisibilityState,
    seekGestureState: SeekGestureState,
    videoZoomAndContentScaleState: VideoZoomAndContentScaleState,
    progressState: ProgressStateWithTickInterval,
    chaptersState: ChaptersState,
    isPipSupported: Boolean,
    onShowOverlay: (OverlayView) -> Unit,
    onBackClick: () -> Unit,
    onPlayInBackgroundClick: () -> Unit,
    onToggleTimeDisplay: () -> Unit,
    onPictureInPictureClick: () -> Unit,
    modifier: Modifier = Modifier,
    middleControlsModifier: Modifier = Modifier,
) {
    val controlActions = PlayerControlActions(
        videoContentScale = videoZoomAndContentScaleState.videoContentScale,
        isPipSupported = isPipSupported,
        onLockControlsClick = {
            controlsVisibilityState.showControls()
            controlsVisibilityState.lockControls()
        },
        onVideoContentScaleClick = {
            controlsVisibilityState.showControls()
            videoZoomAndContentScaleState.switchToNextVideoContentScale()
        },
        onVideoContentScaleLongClick = { onShowOverlay(OverlayView.VIDEO_CONTENT_SCALE) },
        onPictureInPictureClick = onPictureInPictureClick,
        onPlayInBackgroundClick = onPlayInBackgroundClick,
        onPlaybackSpeedClick = { onShowOverlay(OverlayView.PLAYBACK_SPEED) },
    )
    val context = LocalContext.current
    val isTv = remember { context.isTelevision }
    val activity = LocalActivity.current
    val editing = StyleState.layoutEditing && !isTv && activity?.isInPictureInPictureMode != true
    LaunchedEffect(editing, controlsVisibilityState.controlsVisible) {
        if (editing && !controlsVisibilityState.controlsVisible) {
            controlsVisibilityState.showControls()
        }
    }
    // TV keeps the default layout, which D-pad focus is built around.
    val mxLayout = StyleState.mxLayout && !isTv
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        if (editing && StyleState.snapToGrid) {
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
            AnimatedVisibility(
                visible = editing || controlsVisibilityState.controlsVisible,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column {
                    ControlsTopView(
                        title = title,
                        videoDecoderMode = videoDecoderMode,
                        player = player,
                        controlsAlignment = when (playerPreferences.controlButtonsPosition) {
                            ControlButtonsPosition.LEFT -> Alignment.Start
                            ControlButtonsPosition.RIGHT -> Alignment.End
                        },
                        controlActions = controlActions,
                        onDecoderClick = { onShowOverlay(OverlayView.DECODER_SELECTOR) },
                        onAudioClick = { onShowOverlay(OverlayView.AUDIO_SELECTOR) },
                        onSubtitleClick = { onShowOverlay(OverlayView.SUBTITLE_SELECTOR) },
                        onPlaylistClick = { onShowOverlay(OverlayView.PLAYLIST) },
                        onBackClick = onBackClick,
                        overflowMenu = mxLayout,
                    )
                    if (mxLayout) {
                        MxQuickRow(player = player, actions = controlActions)
                    }
                }
            }
            Spacer(modifier = Modifier.weight(weight = 1f))
            AnimatedVisibility(
                visible = editing ||
                    (
                        controlsVisibilityState.controlsVisible &&
                            !controlsVisibilityState.controlsLocked
                        ),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                if (mxLayout) {
                    MxBottomView(
                        modifier = Modifier.padding(bottom = playerPreferences.controlsBottomOffset.dp),
                        player = player,
                        actions = controlActions,
                        positionMs = progressState.currentPositionMs,
                        durationMs = progressState.durationMs,
                        showRemainingTime = playerPreferences.showRemainingTime,
                        onToggleTimeDisplay = onToggleTimeDisplay,
                        chapterTitle = chaptersState.chapters
                            .getOrNull(chaptersState.currentChapterIndex)
                            ?.titleOrDefault(chaptersState.currentChapterIndex),
                        onChaptersClick = { onShowOverlay(OverlayView.CHAPTERS) },
                    ) {
                        PlayerSeekbar(
                            position = progressState.currentPositionMs.toFloat(),
                            duration = progressState.durationMs.toFloat(),
                            chapters = chaptersState.chapters,
                            onSeek = { seekGestureState.onSeek(it.toLong()) },
                            onSeekFinished = { seekGestureState.onSeekEnd() },
                        )
                    }
                } else {
                    ControlsBottomView(
                        modifier = Modifier.padding(bottom = playerPreferences.controlsBottomOffset.dp),
                        player = player,
                        progressState = progressState,
                        chaptersState = chaptersState,
                        onChaptersClick = { onShowOverlay(OverlayView.CHAPTERS) },
                        controlsAlignment = when (playerPreferences.controlButtonsPosition) {
                            ControlButtonsPosition.LEFT -> Alignment.Start
                            ControlButtonsPosition.RIGHT -> Alignment.End
                        },
                        videoContentScale = videoZoomAndContentScaleState.videoContentScale,
                        isPipSupported = isPipSupported,
                        showRemainingTime = playerPreferences.showRemainingTime,
                        onToggleTimeDisplay = onToggleTimeDisplay,
                        onSeek = seekGestureState::onSeek,
                        onSeekEnd = seekGestureState::onSeekEnd,
                        onPlaybackSpeedClick = { onShowOverlay(OverlayView.PLAYBACK_SPEED) },
                        onPlayInBackgroundClick = onPlayInBackgroundClick,
                        onLockControlsClick = {
                            controlsVisibilityState.showControls()
                            controlsVisibilityState.lockControls()
                        },
                        onVideoContentScaleClick = {
                            controlsVisibilityState.showControls()
                            videoZoomAndContentScaleState.switchToNextVideoContentScale()
                        },
                        onVideoContentScaleLongClick = {
                            onShowOverlay(OverlayView.VIDEO_CONTENT_SCALE)
                        },
                        onPictureInPictureClick = onPictureInPictureClick,
                    )
                }
            }
        }
        when {
            seekGestureState.seekAmount != null -> InfoView(
                info =
                    "${seekGestureState.seekAmountFormatted}\n" +
                        "[${seekGestureState.seekToPositionFormated}]",
            )

            videoZoomAndContentScaleState.isZooming -> InfoView(
                info = "${(videoZoomAndContentScaleState.zoom * 100).toInt()}%",
            )

            videoZoomAndContentScaleState.showContentScaleIndicator -> InfoView(
                info = stringResource(videoZoomAndContentScaleState.videoContentScale.nameRes()),
            )

            (editing || controlsVisibilityState.controlsVisible) &&
                !mxLayout && (isTv || !StyleState.compactTransport) -> ControlsMiddleView(
                player = player,
                modifier = middleControlsModifier,
            )
        }
        if (editing) {
            Row(
                modifier = Modifier
                    // The MXPlayer layout has buttons near the top, so the bar sits mid-screen there.
                    .align(if (mxLayout) Alignment.Center else Alignment.TopCenter)
                    .padding(top = if (mxLayout) 0.dp else 96.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(onClick = { StyleState.applyControlOffsets(emptyMap()) }) {
                    Text(text = stringResource(R.string.reset_positions))
                }
                Button(onClick = { StyleState.applyLayoutEditing(false) }) {
                    Text(text = stringResource(R.string.done))
                }
            }
        }
    }
}
