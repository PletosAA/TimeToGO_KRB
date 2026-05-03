package com.rk.timetogo.domain.usecase.blocking

import com.rk.timetogo.domain.repository.BlockedAppRepository

class GetBlockedPackageNamesUseCase(
    private val repository: BlockedAppRepository
) {
    suspend operator fun invoke(): Set<String> {
        return repository.getBlockedPackageNames()
    }
}