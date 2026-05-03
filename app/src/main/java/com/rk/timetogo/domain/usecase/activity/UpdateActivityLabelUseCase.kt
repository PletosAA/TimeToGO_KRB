package com.rk.timetogo.domain.usecase.activity

import com.rk.timetogo.domain.model.ActivityLabel
import com.rk.timetogo.domain.repository.ActivityLabelRepository

class UpdateActivityLabelUseCase(
    private val repository: ActivityLabelRepository
) {
    suspend operator fun invoke(label: ActivityLabel) {
        repository.updateActivityLabel(label)
    }
}