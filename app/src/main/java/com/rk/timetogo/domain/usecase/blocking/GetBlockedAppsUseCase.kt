package com.rk.timetogo.domain.usecase.blocking

import com.rk.timetogo.domain.repository.BlockedAppRepository

class GetBlockedAppsUseCase(
    private val repository: BlockedAppRepository
) {
    operator fun invoke() = repository.getAllBlockedApps()
}