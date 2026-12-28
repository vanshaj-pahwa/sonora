package app.vanshajpahwa.sonora.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

val SonoraIcons.ArrowForward: ImageVector
    get() {
        _ArrowForward?.let { return it }
        return ImageVector
            .Builder(
                    name = "ArrowForward",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 256f,
                    viewportHeight = 256f,
                    autoMirror = true,
                )
                .addPath(pathData = addPathNodes("M221.66,133.66l-72,72a8,8,0,0,1-11.32-11.32L196.69,136H40a8,8,0,0,1,0-16H196.69L138.34,61.66a8,8,0,0,1,11.32-11.32l72,72A8,8,0,0,1,221.66,133.66Z"), fill = SolidColor(Color.Black))
                .build()
                .also { _ArrowForward = it }
    }

private var _ArrowForward: ImageVector? = null
