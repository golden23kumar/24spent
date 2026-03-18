package com.example.money.work

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.money.data.TransactionRepository
import com.example.money.sms.SmsInboxScanner
import com.example.money.widget.UpiWidgetUpdater

class UpiRefreshWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        if (!UpiPermission.hasSmsPermission(context)) {
            UpiWidgetUpdater.updateAll(context)
            return Result.success()
        }

        val repo = TransactionRepository(context)
        val now = System.currentTimeMillis()
        val cutoff = now - TransactionRepository.DAY_MS

        return try {
            val scanned = SmsInboxScanner(context).scanLast24h(nowMs = now)
            repo.upsertIgnore(scanned)
            repo.pruneOlderThan(cutoffMs = cutoff)
            UpiWidgetUpdater.updateAll(context)
            Result.success()
        } catch (_: Throwable) {
            Result.retry()
        }
    }
}

object UpiPermission {
    fun hasSmsPermission(context: Context): Boolean {
        val read = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_SMS,
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val receive = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECEIVE_SMS,
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        return read && receive
    }
}

