package com.radhi.b10charging

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews

class B10WidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE_MODE) {
            WidgetStore.toggleMode(context)
            updateAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_TOGGLE_MODE = "com.radhi.b10charging.ACTION_TOGGLE_MODE"

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, B10WidgetProvider::class.java)
            )
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int
        ) {
            val d = WidgetStore.load(context)
            val views = RemoteViews(context.packageName, R.layout.widget_b10)

            val isCycle = d.mode == 1
            val label = if (isCycle) d.cLabel else d.mLabel
            val kwh = if (isCycle) d.cKwh else d.mKwh
            val cost = if (isCycle) d.cCost else d.mCost
            val sess = if (isCycle) d.cSess else d.mSess

            views.setTextViewText(R.id.tv_period, label)
            views.setTextViewText(R.id.tv_kwh, kwh)
            views.setTextViewText(R.id.tv_cost, "RM $cost")
            views.setTextViewText(
                R.id.tv_sessions,
                if (sess == 1) "1 session" else "$sess sessions"
            )
            views.setTextViewText(R.id.tv_lifetime, "${d.lifeKwh} kWh")

            if (d.syncedAt.isNotEmpty()) {
                views.setTextViewText(R.id.tv_synced, d.syncedAt)
                views.setViewVisibility(R.id.tv_synced, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.tv_synced, View.GONE)
            }

            views.setImageViewResource(
                R.id.dot_month,
                if (isCycle) R.drawable.dot_inactive else R.drawable.dot_active
            )
            views.setImageViewResource(
                R.id.dot_cycle,
                if (isCycle) R.drawable.dot_active else R.drawable.dot_inactive
            )

            // Tap card body -> launch B10 Charging TWA
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val launchPending = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, launchPending)

            // Tap dots pill OR period label -> toggle Calendar Month / TNB Bill Cycle
            val toggleIntent = Intent(context, B10WidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_MODE
            }
            val togglePending = PendingIntent.getBroadcast(
                context,
                1,
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_toggle, togglePending)
            views.setOnClickPendingIntent(R.id.tv_period, togglePending)

            // Tap camera icon -> one-tap receipt photo picker -> auto-scan in B10 EV Log
            val scanIntent = Intent(context, ScanShortcutActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val scanPending = PendingIntent.getActivity(
                context,
                2,
                scanIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_scan, scanPending)

            manager.updateAppWidget(widgetId, views)
        }
    }
}
