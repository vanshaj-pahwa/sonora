package app.vanshajpahwa.sonora.expect.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import app.vanshajpahwa.sonora.ui.theme.GlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import kotlin.math.sign
import com.kyant.backdrop.backdrops.layerBackdrop as nativeBackdrop
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

actual typealias PlatformBackdrop = LayerBackdrop

@Composable
actual fun rememberBackdrop(color: Color): PlatformBackdrop =
    rememberLayerBackdrop {
        drawRect(color)
        drawContent()
    }

actual fun Modifier.layerBackdrop(backdrop: PlatformBackdrop): Modifier = this.nativeBackdrop(backdrop)

actual fun Modifier.drawBackdropCustomShape(
    backdrop: PlatformBackdrop,
    layer: GraphicsLayer,
    luminanceAnimation: Float,
    shape: Shape,
    strength: GlassStrength,
): Modifier =
    this.drawBackdrop(
        backdrop = backdrop,
        effects = {
            val l = (luminanceAnimation * 2f - 1f).let { sign(it) * it * it }
            vibrancy()
            colorControls(
                // Brightness and contrast stay neutral, or the glass washes out to white over a
                // bright backdrop. The veil in onDrawSurface does the darkening.
                brightness = 0.05f,
                contrast = 1f,
                saturation = 1.5f,
            )
            blur(strength.blurRadius.toPx() * (1f + 0.25f * l))
            lens(24f.dp.toPx(), size.minDimension / 2f, true)
        },
        onDrawBackdrop = { drawBackdrop ->
            drawBackdrop()
            layer.record { drawBackdrop() }
        },
        shape = { shape },
        onDrawSurface = {
            drawRect(SonoraColors.GlassShade.copy(alpha = strength.tintAlphaFor(luminanceAnimation)))
        },
    )