package com.rk.timetogo.domain.repository

import com.rk.timetogo.domain.model.TimerLog
import kotlinx.coroutines.flow.Flow

interface TimerRepository {
    suspend fun addNewLog(timerLog: TimerLog)
    suspend fun updateLog(timerLog: TimerLog)
    suspend fun deleteLogById(id: Long)
    fun getAllLogs(): Flow<List<TimerLog>>
    suspend fun saveCurrentTimerTime(totalTimerTime: Long)
    suspend fun getSavedCurrentTimerTime(): Long
}