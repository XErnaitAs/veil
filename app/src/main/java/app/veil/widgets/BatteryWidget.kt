package app.veil.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.RemoteViews
import app.veil.R
import java.util.Locale

class BatteryWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val views = build(context)
        for (id in ids) manager.updateAppWidget(id, views)
    }

    private fun build(ctx: Context): RemoteViews {
        val rv = RemoteViews(ctx.packageName, R.layout.widget_battery)
        if (!Widgets.applyEnabledState(ctx, rv)) return rv

        val i = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) level * 100 / scale else 0
        val status = i?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val temp = (i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f

        rv.setTextViewText(R.id.percent, "$pct%")
        rv.setProgressBar(R.id.bar, 100, pct, false)
        rv.setTextViewText(
            R.id.status,
            (if (charging) "En charge" else "Sur batterie") +
                " · " + String.format(Locale.getDefault(), "%.1f°C", temp)
        )
        return rv
    }
}
