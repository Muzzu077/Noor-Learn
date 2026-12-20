package com.noorlearn.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.noorlearn.data.local.entity.RecitationLogEntity

@Dao
interface RecitationLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: RecitationLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLogs(logs: List<RecitationLogEntity>)

    @Query("SELECT * FROM recitation_logs WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getLogsForUser(userId: String): List<RecitationLogEntity>

    @Query("SELECT * FROM recitation_logs ORDER BY timestamp DESC")
    suspend fun getAllLogs(): List<RecitationLogEntity>

    @Query("DELETE FROM recitation_logs WHERE userId = :userId")
    suspend fun deleteLogsForUser(userId: String)
}
