package app.vanshajpahwa.sonora.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

val SonoraIcons.ArrowBackIosNew: ImageVector
    get() {
        _ArrowBackIosNew?.let { return it }
        return ImageVector
            .Builder(
                    name = "ArrowBackIosNew",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 256f,
                    viewportHeight = 256f,
                    autoMirror = true,
                )
                .addPath(pathData = addPathNodes("M165.66,202.34a8,8,0,0,1-11.32,11.32l-80-80a8,8,0,0,1,0-11.32l80-80a8,8,0,0,1,11.32,11.32L91.31,128Z"), fill = SolidColor(Color.Black))
                .build()
                .also { _ArrowBackIosNew = it }
    }

private var _ArrowBackIosNew: ImageVector? = null
