package com.rk.timetogo.domain.usecase.activity

import com.rk.timetogo.domain.repository.ActivityLabelRepository

class EnsureDefaultActivityLabelsUseCase(
    private val repository: ActivityLabelRepository
) {
    suspend operator fun invoke() {
        repository.ensureDefaultLabels()
    }
}