package com.rk.timetogo.domain.usecase.rewards

import com.rk.timetogo.domain.model.Reward
import com.rk.timetogo.domain.repository.RewardRepository

class AddRewardUseCase(
    private val repository: RewardRepository
) {
    suspend operator fun invoke(title: String, priceMinutes: Int) {
        repository.addReward(
            Reward(
                title = title,
                priceMinutes = priceMinutes
            )
        )
    }
}