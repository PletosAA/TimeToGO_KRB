package com.rk.timetogo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TimerLogDao {

    @Insert
    suspend fun insertLog(log: TimerLogEntity)

    @Update
    suspend fun updateLog(log: TimerLogEntity)

    @Query("SELECT * FROM timer_logs ORDER BY date DESC")
    fun getAllLogs(): Flow<List<TimerLogEntity>>

    @Query("DELETE FROM timer_logs WHERE id = :id")
    suspend fun deleteLogById(id: Long)
}