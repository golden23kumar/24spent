package com.example.money.work

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object UpiRefreshScheduler {
    private const val PERIODIC_NAME = "upi_refresh_periodic"
    private const val IMMEDIATE_NAME = "upi_refresh_now"

    fun ensurePeriodicScheduled(context: Context) {
        val req = PeriodicWorkRequestBuilder<UpiRefreshWorker>(30, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(PERIODIC_NAME, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun enqueueImmediate(context: Context) {
        val req = OneTimeWorkRequestBuilder<UpiRefreshWorker>().build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(IMMEDIATE_NAME, ExistingWorkPolicy.REPLACE, req)
    }
}

