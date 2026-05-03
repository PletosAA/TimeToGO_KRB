package com.rk.timetogo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timer_logs")
data class TimerLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val startTime: Long,
    val endTime: Long,
    val date: Long,
    val duration: Long
)