package dev.anilbeesetti.nextplayer.feature.player.ui.controls

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import kotlin.math.roundToInt

/** True while the window is wider than it is tall. */
@Composable
fun isLandscapeWindow(): Boolean {
    val size = LocalWindowInfo.current.containerSize
    return size.width > size.height
}

/** The MX arrangement is used when chosen in Style, and always in landscape. */
@Composable
fun useMxLayout(): Boolean = StyleState.mxLayout || isLandscapeWindow()

/** Portrait and landscape keep separate positions. */
@Composable
private fun orientationPrefix(): String {
    val layout = if (useMxLayout()) "mx-" else ""
    return layout + if (isLandscapeWindow()) "l:" else "p:"
}

/** True when controls must not be clipped by scrolling rows or panels. */
@Composable
fun isCustomControlLayout(): Boolean {
    val prefix = orientationPrefix()
    return StyleState.layoutEditing || StyleState.controlOffsets.keys.any { it.startsWith(prefix) }
}

/** Applies the saved position of control [id] and, in edit mode, lets it be dragged. */
@Composable
fun Modifier.movable(id: String): Modifier {
    val key = orientationPrefix() + id
    val screen = LocalWindowInfo.current.containerSize.toSize()
    val saved = StyleState.controlOffsets[key] ?: Offset.Zero
    var dragged by remember(key) { mutableStateOf<Offset?>(null) }
    var bounds by remember { mutableStateOf(Rect.Zero) }
    val selected = StyleState.layoutEditing && StyleState.selectedControl == key
    val outline = MaterialTheme.colorScheme.primary

    // Keeps the control on screen, also after the layout underneath it has changed.
    fun clamp(offset: Offset): Offset {
        if (bounds == Rect.Zero) return offset
        val area = screen.toRect()
        val minX = area.left - bounds.left
        val minY = area.top - bounds.top
        return Offset(
            offset.x.coerceIn(minX, maxOf(minX, area.right - bounds.right)),
            offset.y.coerceIn(minY, maxOf(minY, area.bottom - bounds.bottom)),
        )
    }

    fun current(): Offset =
        clamp(dragged ?: Offset(saved.x * screen.width, saved.y * screen.height))

    val nudge = StyleState.controlNudge
    // Applies a pixel step from the layout editor's arrow buttons.
    LaunchedEffect(nudge) {
        if (nudge == null || nudge.key != key || bounds == Rect.Zero) return@LaunchedEffect
        val moved = clamp(current() + Offset(nudge.dx, nudge.dy))
        StyleState.applyControlOffsets(
            StyleState.controlOffsets + (key to Offset(moved.x / screen.width, moved.y / screen.height)),
        )
        StyleState.consumeControlNudge(nudge)
    }

    val positioned = this
        // Placed before offset, so it reports the control's original position.
        .onGloballyPositioned { bounds = Rect(it.positionInRoot(), it.size.toSize()) }
        .offset {
            val offset = current()
            IntOffset(offset.x.roundToInt(), offset.y.roundToInt())
        }
    if (!StyleState.layoutEditing) return positioned

    return positioned
        .then(if (selected) Modifier.border(2.dp, outline, RoundedCornerShape(percent = 50)) else Modifier)
        .pointerInput(key, screen, saved) {
            awaitEachGesture {
                // Consumed in the initial pass so the control itself does not react while editing.
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial).consume()
                StyleState.applySelectedControl(key)
                var offset = current()
                var moved = false
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.forEach {
                        val change = it.positionChange()
                        if (change != Offset.Zero) {
                            moved = true
                            offset = clamp(offset + change)
                        }
                        it.consume()
                    }
                    dragged = offset
                } while (event.changes.any { it.pressed })
                if (moved) {
                    StyleState.applyControlOffsets(
                        StyleState.controlOffsets +
                            (key to Offset(offset.x / screen.width, offset.y / screen.height)),
                    )
                }
                dragged = null
            }
        }
}
