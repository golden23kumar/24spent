package com.example.money.boot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.money.work.UpiRefreshScheduler
import com.example.money.widget.UpiWidgetUpdater

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        UpiRefreshScheduler.ensurePeriodicScheduled(context)
        UpiRefreshScheduler.enqueueImmediate(context)
        UpiWidgetUpdater.updateAll(context)
    }
}

