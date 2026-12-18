package app.veil.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.RemoteViews
import app.veil.R

class ShortcutsWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val rv = RemoteViews(context.packageName, R.layout.widget_shortcuts)
        if (Widgets.applyEnabledState(context, rv)) {
            rv.setOnClickPendingIntent(R.id.btn_wifi, open(context, 1, Settings.Panel.ACTION_INTERNET_CONNECTIVITY))
            rv.setOnClickPendingIntent(R.id.btn_sound, open(context, 2, Settings.Panel.ACTION_VOLUME))
            rv.setOnClickPendingIntent(R.id.btn_display, open(context, 3, Settings.ACTION_DISPLAY_SETTINGS))
            rv.setOnClickPendingIntent(R.id.btn_bt, open(context, 4, Settings.ACTION_BLUETOOTH_SETTINGS))
        }
        for (id in ids) manager.updateAppWidget(id, rv)
    }

    private fun open(ctx: Context, code: Int, action: String): PendingIntent =
        PendingIntent.getActivity(
            ctx, code,
            Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
}
