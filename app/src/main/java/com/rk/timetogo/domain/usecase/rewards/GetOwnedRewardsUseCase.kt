package com.rk.timetogo.domain.usecase.rewards

import com.rk.timetogo.domain.repository.RewardRepository

class GetOwnedRewardsUseCase(
    private val repository: RewardRepository
) {
    operator fun invoke() = repository.getAllOwnedRewards()
}