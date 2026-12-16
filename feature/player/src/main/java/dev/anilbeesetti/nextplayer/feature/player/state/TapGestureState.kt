package dev.anilbeesetti.nextplayer.feature.player.state

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import dev.anilbeesetti.nextplayer.core.model.DoubleTapGesture
import dev.anilbeesetti.nextplayer.core.model.LongPressZone
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@UnstableApi
@Composable
fun rememberTapGestureState(
    player: Player,
    doubleTapGesture: DoubleTapGesture,
    seekIncrementMillis: Long,
    useLongPressGesture: Boolean,
    longPressSpeed: Float,
    longPressZone: LongPressZone = LongPressZone.ANYWHERE,
    longPressSlowSpeed: Float = 0.5f,
    longPressSwipeAdjust: Boolean = true,
): TapGestureState {
    val coroutineScope = rememberCoroutineScope()
    val tapGestureState = remember {
        TapGestureState(
            player = player,
            doubleTapGesture = doubleTapGesture,
            seekIncrementMillis = seekIncrementMillis,
            useLongPressGesture = useLongPressGesture,
            longPressSpeed = longPressSpeed,
            longPressZone = longPressZone,
            longPressSlowSpeed = longPressSlowSpeed,
            longPressSwipeAdjust = longPressSwipeAdjust,
            coroutineScope = coroutineScope,
        )
    }
    return tapGestureState
}

@Stable
class TapGestureState(
    private val player: Player,
    private val seekIncrementMillis: Long,
    private val useLongPressGesture: Boolean = true,
    private val coroutineScope: CoroutineScope,
    val longPressSpeed: Float = 2.0f,
    val longPressZone: LongPressZone = LongPressZone.ANYWHERE,
    val longPressSlowSpeed: Float = 0.5f,
    val longPressSwipeAdjust: Boolean = true,
    val doubleTapGesture: DoubleTapGesture,
    val interactionSource: MutableInteractionSource = MutableInteractionSource(),
) {
    var seekMillis by mutableLongStateOf(value = 0L)
    var isLongPressGestureInAction by mutableStateOf(value = false)

    /** Speed currently applied by the hold gesture (can change while swiping). */
    var activeLongPressSpeed by mutableFloatStateOf(value = longPressSpeed)
        private set

    private var swipeAccumulatorPx = 0f

    private var resetJob: Job? = null
    private var currentSpeed: Float = player.playbackParameters.speed

    fun handleDoubleTap(offset: Offset, size: IntSize) {
        if (!player.isCurrentMediaItemSeekable) return

        val action = when (doubleTapGesture) {
            DoubleTapGesture.FAST_FORWARD_AND_REWIND -> {
                val viewCenterX = size.width / 2
                when {
                    offset.x < viewCenterX -> DoubleTapAction.SEEK_BACKWARD
                    else -> DoubleTapAction.SEEK_FORWARD
                }
            }

            DoubleTapGesture.BOTH -> {
                val eventPositionX = offset.x / size.width
                when {
                    eventPositionX < 0.35 -> DoubleTapAction.SEEK_BACKWARD
                    eventPositionX > 0.65 -> DoubleTapAction.SEEK_FORWARD
                    else -> DoubleTapAction.PLAY_PAUSE
                }
            }

            DoubleTapGesture.PLAY_PAUSE -> DoubleTapAction.PLAY_PAUSE

            DoubleTapGesture.NONE -> return
        }

        when (action) {
            DoubleTapAction.SEEK_BACKWARD -> {
                player.seekTo(player.currentPosition - seekIncrementMillis)
                if (seekMillis > 0L) {
                    seekMillis = 0L
                }
                seekMillis -= seekIncrementMillis
                interactionSource.tryEmit(PressInteraction.Press(pressPosition = offset))
            }

            DoubleTapAction.SEEK_FORWARD -> {
                player.seekTo(player.currentPosition + seekIncrementMillis)
                if (seekMillis < 0L) {
                    seekMillis = 0L
                }
                seekMillis += seekIncrementMillis
                interactionSource.tryEmit(PressInteraction.Press(pressPosition = offset))
            }

            DoubleTapAction.PLAY_PAUSE -> {
                when (player.isPlaying) {
                    true -> player.pause()
                    false -> player.play()
                }
            }
        }
        resetDoubleTapSeekState()
    }

    fun handleLongPress(offset: Offset, size: IntSize = IntSize.Zero) {
        if (!useLongPressGesture) return
        if (!player.isPlaying) return

        val xFraction = if (size.width > 0) offset.x / size.width else 1f
        val startSpeed = when (longPressZone) {
            LongPressZone.ANYWHERE -> longPressSpeed
            LongPressZone.RIGHT_SIDE -> if (xFraction >= 0.5f) longPressSpeed else return
            LongPressZone.BOTH_SIDES -> if (xFraction >= 0.5f) longPressSpeed else longPressSlowSpeed
        }

        isLongPressGestureInAction = true
        swipeAccumulatorPx = 0f
        currentSpeed = player.playbackParameters.speed
        activeLongPressSpeed = startSpeed
        player.setPlaybackSpeed(startSpeed)
    }

    /**
     * While holding, swiping up speeds playback up and swiping down slows it down
     * in 0.25x steps (one step per 6% of the player height).
     */
    fun handleLongPressDrag(deltaY: Float, playerHeightPx: Int) {
        if (!isLongPressGestureInAction || !longPressSwipeAdjust || playerHeightPx <= 0) return

        val stepPx = playerHeightPx * 0.06f
        swipeAccumulatorPx += -deltaY
        var speed = activeLongPressSpeed
        while (abs(swipeAccumulatorPx) >= stepPx) {
            val direction = if (swipeAccumulatorPx > 0) 1 else -1
            speed = (speed + direction * SPEED_STEP).coerceIn(MIN_SPEED, MAX_SPEED)
            swipeAccumulatorPx -= direction * stepPx
        }
        if (speed != activeLongPressSpeed) {
            activeLongPressSpeed = speed
            player.setPlaybackSpeed(speed)
        }
    }

    fun handleOnLongPressRelease() {
        if (isLongPressGestureInAction) {
            isLongPressGestureInAction = false
            swipeAccumulatorPx = 0f
            player.setPlaybackSpeed(currentSpeed)
        }
    }

    private fun resetDoubleTapSeekState() {
        resetJob?.cancel()
        resetJob = coroutineScope.launch {
            delay(750.milliseconds)
            seekMillis = 0L
        }
    }
}

private const val SPEED_STEP = 0.25f
private const val MIN_SPEED = 0.25f
private const val MAX_SPEED = 4.0f

enum class DoubleTapAction {
    SEEK_BACKWARD,
    SEEK_FORWARD,
    PLAY_PAUSE,
}
