package com.rk.timetogo.domain.usecase

import com.rk.timetogo.domain.model.TimerLog
import com.rk.timetogo.domain.repository.TimerRepository
import kotlinx.coroutines.flow.Flow

class GetLogsUseCase(private val timerRepository: TimerRepository) {
    operator fun invoke(): Flow<List<TimerLog>> {
        return timerRepository.getAllLogs()
    }
}