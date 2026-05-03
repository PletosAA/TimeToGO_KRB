package com.rk.timetogo.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class TimerPreferencesDataSource(
    private val context: Context
) {

    suspend fun saveCurrentTimerTime(totalTimerTime: Long) {
        context.settingsDataStore.edit { prefs ->
            prefs[TOTAL_TIME_KEY] = totalTimerTime
        }
    }

    suspend fun getSavedCurrentTimerTime(): Long {
        return context.settingsDataStore.data
            .map { prefs -> prefs[TOTAL_TIME_KEY] ?: 0L }
            .first()
    }

    companion object {
        private val TOTAL_TIME_KEY = longPreferencesKey("total_time_key")
    }
}