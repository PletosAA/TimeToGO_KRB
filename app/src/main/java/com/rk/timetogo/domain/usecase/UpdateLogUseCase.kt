package com.rk.timetogo.domain.usecase

import com.rk.timetogo.domain.model.TimerLog
import com.rk.timetogo.domain.repository.TimerRepository

class UpdateLogUseCase(private val repository: TimerRepository) {
    suspend operator fun invoke(log: TimerLog) {
        repository.updateLog(log)
    }
}