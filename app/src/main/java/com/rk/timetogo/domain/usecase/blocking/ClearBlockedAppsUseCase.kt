package com.rk.timetogo.domain.usecase.blocking

import com.rk.timetogo.domain.repository.BlockedAppRepository

class ClearBlockedAppsUseCase(
    private val repository: BlockedAppRepository
) {
    suspend operator fun invoke() {
        repository.clearBlockedApps()
    }
}