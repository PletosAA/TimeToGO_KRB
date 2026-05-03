package com.rk.timetogo.domain.usecase

import com.rk.timetogo.domain.repository.TimerRepository

class GetSavedCurrentTimerTimeUseCase(private val repository: TimerRepository) {
    suspend operator fun invoke(): Long {
        return repository.getSavedCurrentTimerTime()
    }
}