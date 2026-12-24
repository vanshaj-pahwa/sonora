package app.vanshajpahwa.sonora.expect.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import app.vanshajpahwa.sonora.ui.theme.GlassStrength

expect class PlatformBackdrop

expect fun Modifier.layerBackdrop(backdrop: PlatformBackdrop): Modifier

expect fun Modifier.drawBackdropCustomShape(
    backdrop: PlatformBackdrop,
    layer: GraphicsLayer,
    luminanceAnimation: Float,
    shape: Shape,
    strength: GlassStrength = GlassStrength.Balanced,
): Modifier

@Composable
expect fun rememberBackdrop(color: Color): PlatformBackdrop