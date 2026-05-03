package com.rk.timetogo.domain.usecase.activity

import com.rk.timetogo.domain.model.ActivityLabel
import com.rk.timetogo.domain.repository.ActivityLabelRepository

class AddActivityLabelUseCase(
    private val repository: ActivityLabelRepository
) {
    suspend operator fun invoke(title: String): ActivityLabel {
        return repository.addActivityLabel(title)
    }
}