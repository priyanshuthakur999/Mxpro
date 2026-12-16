package dev.anilbeesetti.nextplayer.core.ui.theme

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Recorded screen content that liquid glass surfaces bend and blur. */
class GlassBackdrop(val layer: GraphicsLayer) {
    var origin by mutableStateOf(Offset.Zero)
}

val isLiquidRefractionSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/** Records this content into [backdrop]. A surface reading it must not be a child of this node. */
fun Modifier.glassBackdropSource(backdrop: GlassBackdrop, background: Color): Modifier = this
    .onGloballyPositioned { backdrop.origin = it.positionInRoot() }
    .drawWithContent {
        backdrop.layer.record {
            drawRect(background)
            this@drawWithContent.drawContent()
        }
        drawLayer(backdrop.layer)
    }

// Pixels near the rim are sampled from further inside, which reads as a thick curved lens.
private const val LENS_SHADER = """
uniform shader content;
uniform float2 size;
uniform float radius;
uniform float band;
uniform float strength;

half4 main(float2 p) {
    float2 c = p - size * 0.5;
    float2 q = abs(c) - (size * 0.5 - radius);
    float d = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;
    float t = clamp(1.0 + d / band, 0.0, 1.0);
    float2 m = max(q, 0.0);
    float2 n = length(m) > 0.0 ? normalize(m) : (q.x > q.y ? float2(1.0, 0.0) : float2(0.0, 1.0));
    float2 bend = n * sign(c) * t * t * strength;
    half4 color = content.eval(p - bend);
    color.r = content.eval(p - bend * 1.12).r;
    color.b = content.eval(p - bend * 0.88).b;
    return color;
}
"""

/** Draws the blurred, refracted [backdrop] behind a capsule. Clip to the capsule before this. */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun Modifier.liquidRefraction(backdrop: GlassBackdrop, lens: GraphicsLayer): Modifier {
    val density = LocalDensity.current
    val shader = remember { RuntimeShader(LENS_SHADER) }
    var position by remember { mutableStateOf(Offset.Zero) }
    return this
        .onGloballyPositioned { position = it.positionInRoot() }
        .drawBehind {
            with(density) {
                shader.setFloatUniform("size", size.width, size.height)
                shader.setFloatUniform("radius", size.minDimension / 2)
                shader.setFloatUniform("band", 20.dp.toPx())
                shader.setFloatUniform("strength", 18.dp.toPx())
                val blur = 3.dp.toPx()
                lens.renderEffect = RenderEffect.createChainEffect(
                    RenderEffect.createRuntimeShaderEffect(shader, "content"),
                    RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP),
                ).asComposeRenderEffect()
            }
            lens.record(IntSize(size.width.roundToInt(), size.height.roundToInt())) {
                translate(backdrop.origin.x - position.x, backdrop.origin.y - position.y) {
                    drawLayer(backdrop.layer)
                }
            }
            drawLayer(lens)
        }
}
