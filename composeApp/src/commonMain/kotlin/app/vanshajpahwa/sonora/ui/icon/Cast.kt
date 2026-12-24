package app.vanshajpahwa.sonora.ui.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

val SonoraIcons.Cast: ImageVector
    get() {
        _Cast?.let { return it }
        return ImageVector
            .Builder(
                    name = "Cast",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 256f,
                    viewportHeight = 256f,
                )
                .addPath(pathData = addPathNodes("M232,56V200a16,16,0,0,1-16,16H144a8,8,0,0,1,0-16h72V56H40V96a8,8,0,0,1-16,0V56A16,16,0,0,1,40,40H216A16,16,0,0,1,232,56ZM32,184a8,8,0,0,0,0,16,8,8,0,0,1,8,8,8,8,0,0,0,16,0A24,24,0,0,0,32,184Zm0-32a8,8,0,0,0,0,16,40,40,0,0,1,40,40,8,8,0,0,0,16,0A56.06,56.06,0,0,0,32,152Zm0-32a8,8,0,0,0,0,16,72.08,72.08,0,0,1,72,72,8,8,0,0,0,16,0A88.1,88.1,0,0,0,32,120Z"), fill = SolidColor(Color.Black))
                .build()
                .also { _Cast = it }
    }

private var _Cast: ImageVector? = null
