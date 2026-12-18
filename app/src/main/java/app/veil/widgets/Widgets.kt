package app.veil.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import app.veil.MainActivity
import app.veil.R
import app.veil.core.Prefs

object Widgets {

    private val providers = listOf(
        BatteryWidget::class.java,
        ClockWidget::class.java,
        ShortcutsWidget::class.java,
    )

    fun refreshAll(ctx: Context) {
        val app = ctx.applicationContext
        val mgr = AppWidgetManager.getInstance(app)
        for (cls in providers) {
            val ids = mgr.getAppWidgetIds(ComponentName(app, cls))
            if (ids.isNotEmpty()) {
                app.sendBroadcast(
                    Intent(app, cls)
                        .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                )
            }
        }
    }

    fun openApp(ctx: Context): PendingIntent =
        PendingIntent.getActivity(
            ctx, 0,
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    /** Affiche "Veil en pause" à la place du contenu quand l'interrupteur général est coupé. */
    fun applyEnabledState(ctx: Context, rv: RemoteViews): Boolean {
        val enabled = Prefs.isEnabled(ctx)
        rv.setViewVisibility(R.id.content, if (enabled) View.VISIBLE else View.GONE)
        rv.setViewVisibility(R.id.off, if (enabled) View.GONE else View.VISIBLE)
        rv.setOnClickPendingIntent(R.id.root, openApp(ctx))
        return enabled
    }
}
