package com.pulsevault.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    @Query("SELECT * FROM heart_rate_logs ORDER BY timestamp DESC")
    fun getAllHeartRateLogs(): Flow<List<HeartRateLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeartRate(log: HeartRateLog)

    @Query("SELECT * FROM step_logs ORDER BY timestamp DESC")
    fun getAllStepLogs(): Flow<List<StepLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(log: StepLog)

    @Query("DELETE FROM heart_rate_logs")
    suspend fun clearAllHeartRate()
}
