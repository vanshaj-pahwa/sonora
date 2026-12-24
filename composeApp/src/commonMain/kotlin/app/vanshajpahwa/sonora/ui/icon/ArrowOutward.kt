package app.vanshajpahwa.sonora.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

val SonoraIcons.ArrowOutward: ImageVector
    get() {
        _ArrowOutward?.let { return it }
        return ImageVector
            .Builder(
                    name = "ArrowOutward",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 256f,
                    viewportHeight = 256f,
                    autoMirror = true,
                )
                .addPath(pathData = addPathNodes("M200,64V168a8,8,0,0,1-16,0V83.31L69.66,197.66a8,8,0,0,1-11.32-11.32L172.69,72H88a8,8,0,0,1,0-16H192A8,8,0,0,1,200,64Z"), fill = SolidColor(Color.Black))
                .build()
                .also { _ArrowOutward = it }
    }

private var _ArrowOutward: ImageVector? = null
