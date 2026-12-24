package app.vanshajpahwa.sonora.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

val SonoraIcons.ArrowForwardIos: ImageVector
    get() {
        _ArrowForwardIos?.let { return it }
        return ImageVector
            .Builder(
                    name = "ArrowForwardIos",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 256f,
                    viewportHeight = 256f,
                    autoMirror = true,
                )
                .addPath(pathData = addPathNodes("M181.66,133.66l-80,80a8,8,0,0,1-11.32-11.32L164.69,128,90.34,53.66a8,8,0,0,1,11.32-11.32l80,80A8,8,0,0,1,181.66,133.66Z"), fill = SolidColor(Color.Black))
                .build()
                .also { _ArrowForwardIos = it }
    }

private var _ArrowForwardIos: ImageVector? = null
