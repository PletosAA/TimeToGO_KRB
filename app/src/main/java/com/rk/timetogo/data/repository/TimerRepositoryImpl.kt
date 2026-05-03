package com.rk.timetogo.data.repository

import android.content.Context
import com.rk.timetogo.data.local.DatabaseProvider
import com.rk.timetogo.data.local.TimerLogDao
import com.rk.timetogo.data.mapper.toDomain
import com.rk.timetogo.data.mapper.toEntity
import com.rk.timetogo.data.preferences.TimerPreferencesDataSource
import com.rk.timetogo.domain.model.TimerLog
import com.rk.timetogo.domain.repository.TimerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TimerRepositoryImpl(
    private val timerLogDao: TimerLogDao,
    private val timerPreferencesDataSource: TimerPreferencesDataSource
) : TimerRepository {

    constructor(context: Context) : this(
        timerLogDao = DatabaseProvider.getDatabase(context.applicationContext).timerLogDao(),
        timerPreferencesDataSource = TimerPreferencesDataSource(context.applicationContext)
    )

    override suspend fun addNewLog(timerLog: TimerLog) {
        timerLogDao.insertLog(timerLog.toEntity())
    }

    override suspend fun updateLog(timerLog: TimerLog) {
        timerLogDao.updateLog(timerLog.toEntity())
    }

    override suspend fun deleteLogById(id: Long) {
        timerLogDao.deleteLogById(id)
    }

    override fun getAllLogs(): Flow<List<TimerLog>> {
        return timerLogDao.getAllLogs().map { list ->
            list.map { entity ->
                entity.toDomain()
            }
        }
    }

    override suspend fun saveCurrentTimerTime(totalTimerTime: Long) {
        timerPreferencesDataSource.saveCurrentTimerTime(totalTimerTime)
    }

    override suspend fun getSavedCurrentTimerTime(): Long {
        return timerPreferencesDataSource.getSavedCurrentTimerTime()
    }
}