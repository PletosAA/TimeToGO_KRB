package com.rk.timetogo.domain.usecase.rewards

import com.rk.timetogo.domain.repository.RewardRepository

class DeleteRewardUseCase(
    private val repository: RewardRepository
) {
    suspend operator fun invoke(rewardId: Long) {
        repository.deleteRewardById(rewardId)
    }
}