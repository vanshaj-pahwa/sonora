package app.vanshajpahwa.sonora.ui.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

// One receiver per entry in the launcher's picker. A placed widget is bound to its receiver's
// class name, so renaming one of these removes that widget from every home screen it is on.

/** 4x1. */
class AppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MainAppWidget()
}

/** 4x2. */
class CardWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CardAppWidget()
}

/** 4x4. */
class PanelWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PanelAppWidget()
}
