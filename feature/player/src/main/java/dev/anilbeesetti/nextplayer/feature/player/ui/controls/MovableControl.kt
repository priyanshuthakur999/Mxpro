package dev.anilbeesetti.nextplayer.feature.player.ui.controls

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import dev.anilbeesetti.nextplayer.core.ui.theme.StyleState
import kotlin.math.roundToInt

/** Grid cell used while arranging controls. */
val ControlGridSize = 24.dp

/** Portrait and landscape keep separate positions. */
@Composable
private fun orientationPrefix(): String {
    val size = LocalWindowInfo.current.containerSize
    val layout = if (StyleState.mxLayout) "mx-" else ""
    return layout + if (size.width > size.height) "l:" else "p:"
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
    val cell = with(LocalDensity.current) { ControlGridSize.toPx() }
    val snap = StyleState.snapToGrid

    // Snaps the control's center, so controls of different sizes still share a line.
    fun snapped(offset: Offset): Offset {
        if (!snap || bounds == Rect.Zero) return offset
        val center = bounds.center + offset
        val target = Offset((center.x / cell).roundToInt() * cell, (center.y / cell).roundToInt() * cell)
        return target - bounds.center
    }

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

    val positioned = this
        // Placed before offset, so it reports the control's original position.
        .onGloballyPositioned { bounds = Rect(it.positionInRoot(), it.size.toSize()) }
        .offset {
            val offset = current()
            IntOffset(offset.x.roundToInt(), offset.y.roundToInt())
        }
    if (!StyleState.layoutEditing) return positioned

    return positioned.pointerInput(key, screen, saved, snap, cell) {
        awaitEachGesture {
            // Consumed in the initial pass so the control itself does not react while editing.
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial).consume()
            var offset = current()
            // Follows the finger exactly; only the shown position is snapped.
            var finger = offset
            var moved = false
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                event.changes.forEach {
                    val change = it.positionChange()
                    if (change != Offset.Zero) {
                        moved = true
                        finger = clamp(finger + change)
                        offset = clamp(snapped(finger))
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
