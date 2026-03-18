package com.example.money.data

import android.content.Context

class TransactionRepository(context: Context) {
    private val dao = AppDatabase.get(context).transactionDao()

    suspend fun upsertIgnore(txns: List<Transaction>) {
        if (txns.isEmpty()) return
        dao.insertIgnore(txns)
    }

    suspend fun pruneOlderThan(cutoffMs: Long) {
        dao.deleteOlderThan(cutoffMs)
    }

    suspend fun summaryLast24h(nowMs: Long = System.currentTimeMillis()): SpendSummary {
        val cutoff = nowMs - DAY_MS
        return dao.getSummarySince(cutoff)
    }

    fun observeLast24h(nowMs: Long = System.currentTimeMillis()) =
        dao.observeSince(nowMs - DAY_MS)

    companion object {
        const val DAY_MS = 86_400_000L
    }
}

