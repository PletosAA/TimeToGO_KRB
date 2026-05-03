package com.rk.timetogo.domain.usecase.rewards

import com.rk.timetogo.domain.repository.RewardRepository

class DeleteOwnedRewardUseCase(
    private val repository: RewardRepository
) {
    suspend operator fun invoke(ownedRewardId: Long) {
        repository.deleteOwnedRewardById(ownedRewardId)
    }
}