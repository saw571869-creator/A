package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

class VoltAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Iterate through all widgets currently on the homescreen
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.volt_widget_layout)

        // 1. Shortcut: Generate Screen
        val generateIntent = Intent(context, MainActivity::class.java).apply {
            putExtra("screen", "generate")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingGenerate = PendingIntent.getActivity(
            context,
            101,
            generateIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.btn_widget_generate, pendingGenerate)

        // 2. Shortcut: History Screen
        val historyIntent = Intent(context, MainActivity::class.java).apply {
            putExtra("screen", "history")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingHistory = PendingIntent.getActivity(
            context,
            102,
            historyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.btn_widget_history, pendingHistory)

        // 3. Shortcut: Direct WhatsApp Link
        val whatsappIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/9647881054569"))
        val pendingWhatsapp = PendingIntent.getActivity(
            context,
            103,
            whatsappIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.btn_widget_whatsapp, pendingWhatsapp)

        // 4. Shortcut: Direct TikTok Link
        val tiktokIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tiktok.com/@voltteam"))
        val pendingTiktok = PendingIntent.getActivity(
            context,
            104,
            tiktokIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.btn_widget_tiktok, pendingTiktok)

        // Tell the AppWidgetManager to perform an update on the current app widget
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
