package com.pulsevault.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "heart_rate_logs")
data class HeartRateLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bpm: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "step_logs")
data class StepLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val steps: Int,
    val timestamp: Long = System.currentTimeMillis()
)
