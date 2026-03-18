package com.example.money.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Transaction(
    @PrimaryKey val smsId: Long,
    val amount: Double,
    val bank: String,
    val timestamp: Long, // epoch ms
)

