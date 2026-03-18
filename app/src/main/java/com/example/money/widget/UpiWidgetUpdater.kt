package com.example.money.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.money.MainActivity
import com.example.money.R
import com.example.money.TransactionListActivity
import com.example.money.data.TransactionRepository
import com.example.money.work.UpiPermission
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object UpiWidgetUpdater {
    fun updateAll(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, UpiSpendWidgetProvider::class.java))
        if (ids.isEmpty()) return
        update(context, appWidgetManager, ids)
    }

    fun update(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = RemoteViews(context.packageName, R.layout.widget_upi_spend)

        if (!UpiPermission.hasSmsPermission(context)) {
            views.setTextViewText(R.id.tvAmount, "Tap to grant")
            views.setTextViewText(R.id.tvLabel, "SMS permission")
            views.setTextViewText(R.id.tvCount, "required")
            val pi = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            views.setOnClickPendingIntent(R.id.widgetRoot, pi)
            manager.updateAppWidget(appWidgetIds, views)
            return
        }

        val pi = PendingIntent.getActivity(
            context,
            0,
            Intent(context, TransactionListActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        views.setOnClickPendingIntent(R.id.widgetRoot, pi)

        manager.updateAppWidget(appWidgetIds, views)

        CoroutineScope(Dispatchers.IO).launch {
            val repo = TransactionRepository(context)
            val summary = repo.summaryLast24h()
            val amountText = formatRupees(summary.total)
            val countText = when (summary.count) {
                0 -> "No UPI spend in 24 hrs"
                1 -> "1 transaction"
                else -> "${summary.count} transactions"
            }

            val updated = RemoteViews(context.packageName, R.layout.widget_upi_spend).apply {
                setTextViewText(R.id.tvAmount, amountText)
                setTextViewText(R.id.tvLabel, "Last 24 hrs")
                setTextViewText(R.id.tvCount, countText)
                setOnClickPendingIntent(R.id.widgetRoot, pi)
            }

            manager.updateAppWidget(appWidgetIds, updated)
        }
    }

    private fun formatRupees(amount: Double): String {
        val rounded = kotlin.math.round(amount).toLong()
        val formatted = java.text.NumberFormat.getIntegerInstance(java.util.Locale("en", "IN"))
            .format(rounded)
        return "₹$formatted"
    }
}

