package com.rk.timetogo.domain.usecase.activity

import com.rk.timetogo.domain.repository.ActivityLabelRepository

class GetActivityLabelsUseCase(
    private val repository: ActivityLabelRepository
) {
    operator fun invoke() = repository.getAllActivityLabels()
}