package com.rk.timetogo.data.mapper

import com.rk.timetogo.data.local.TimerLogEntity
import com.rk.timetogo.domain.model.TimerLog

fun TimerLog.toEntity(): TimerLogEntity {
    return TimerLogEntity(
        id = id,
        title = title,
        startTime = startTime,
        endTime = endTime,
        date = date,
        duration = duration
    )
}

fun TimerLogEntity.toDomain(): TimerLog {
    return TimerLog(
        id = id,
        title = title,
        startTime = startTime,
        endTime = endTime,
        date = date,
        duration = duration
    )
}