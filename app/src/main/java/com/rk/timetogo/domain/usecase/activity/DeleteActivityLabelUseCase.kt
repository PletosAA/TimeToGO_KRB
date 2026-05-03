package com.rk.timetogo.domain.usecase.activity

import com.rk.timetogo.domain.repository.ActivityLabelRepository

class DeleteActivityLabelUseCase(
    private val repository: ActivityLabelRepository
) {
    suspend operator fun invoke(id: Long) {
        repository.deleteActivityLabelById(id)
    }
}