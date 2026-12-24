package app.vanshajpahwa.sonora.expect.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import app.vanshajpahwa.sonora.ui.theme.GlassStrength

actual class PlatformBackdrop

actual fun Modifier.layerBackdrop(backdrop: PlatformBackdrop): Modifier = this

actual fun Modifier.drawBackdropCustomShape(
    backdrop: PlatformBackdrop,
    layer: GraphicsLayer,
    luminanceAnimation: Float,
    shape: Shape,
    strength: GlassStrength,
) = this

@Composable
actual fun rememberBackdrop(color: Color): PlatformBackdrop = PlatformBackdrop()