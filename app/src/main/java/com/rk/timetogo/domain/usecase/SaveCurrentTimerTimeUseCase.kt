package com.rk.timetogo.domain.usecase

import com.rk.timetogo.domain.repository.TimerRepository

class SaveCurrentTimerTimeUseCase(
    private val repository: TimerRepository
) {
    suspend operator fun invoke(time: Long) {
        repository.saveCurrentTimerTime(time)
    }
}