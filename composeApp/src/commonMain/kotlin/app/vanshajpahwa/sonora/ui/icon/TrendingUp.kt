package app.vanshajpahwa.sonora.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

val SonoraIcons.TrendingUp: ImageVector
    get() {
        _TrendingUp?.let { return it }
        return ImageVector
            .Builder(
                    name = "TrendingUp",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 256f,
                    viewportHeight = 256f,
                    autoMirror = true,
                )
                .addPath(pathData = addPathNodes("M240,56v64a8,8,0,0,1-16,0V75.31l-82.34,82.35a8,8,0,0,1-11.32,0L96,123.31,29.66,189.66a8,8,0,0,1-11.32-11.32l72-72a8,8,0,0,1,11.32,0L136,140.69,212.69,64H168a8,8,0,0,1,0-16h64A8,8,0,0,1,240,56Z"), fill = SolidColor(Color.Black))
                .build()
                .also { _TrendingUp = it }
    }

private var _TrendingUp: ImageVector? = null
