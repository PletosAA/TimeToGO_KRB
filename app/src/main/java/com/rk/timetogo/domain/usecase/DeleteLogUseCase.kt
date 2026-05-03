package com.rk.timetogo.domain.usecase

import com.rk.timetogo.domain.repository.TimerRepository

class DeleteLogUseCase(private val repository: TimerRepository) {
    suspend operator fun invoke(id: Long) {
        repository.deleteLogById(id)
    }
}