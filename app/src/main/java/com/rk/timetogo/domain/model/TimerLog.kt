package com.rk.timetogo.domain.model

data class TimerLog(
    val id: Long = 0,
    val title: String,
    val startTime: Long,
    val endTime: Long,
    val date: Long,
    val duration: Long
)