package com.rk.timetogo.domain.usecase.blocking

import com.rk.timetogo.domain.model.BlockedApp
import com.rk.timetogo.domain.repository.BlockedAppRepository

class SaveBlockedAppsUseCase(
    private val repository: BlockedAppRepository
) {
    suspend operator fun invoke(apps: List<BlockedApp>) {
        repository.saveBlockedApps(apps)
    }
}