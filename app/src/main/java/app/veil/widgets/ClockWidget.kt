package app.veil.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import app.veil.R

/** L'heure est affichée par des TextClock : aucune mise à jour périodique, donc zéro batterie. */
class ClockWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val rv = RemoteViews(context.packageName, R.layout.widget_clock)
        Widgets.applyEnabledState(context, rv)
        for (id in ids) manager.updateAppWidget(id, rv)
    }
}
