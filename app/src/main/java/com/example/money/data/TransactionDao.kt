package com.example.money.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class SpendSummary(
    val total: Double,
    val count: Int,
)

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(txn: Transaction): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(txns: List<Transaction>): List<Long>

    @Query("DELETE FROM `Transaction` WHERE timestamp < :cutoffMs")
    suspend fun deleteOlderThan(cutoffMs: Long): Int

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0.0) AS total,
               COUNT(*) AS count
        FROM `Transaction`
        WHERE timestamp >= :cutoffMs
        """,
    )
    suspend fun getSummarySince(cutoffMs: Long): SpendSummary

    @Query(
        """
        SELECT * FROM `Transaction`
        WHERE timestamp >= :cutoffMs
        ORDER BY timestamp DESC
        """,
    )
    fun observeSince(cutoffMs: Long): Flow<List<Transaction>>
}

