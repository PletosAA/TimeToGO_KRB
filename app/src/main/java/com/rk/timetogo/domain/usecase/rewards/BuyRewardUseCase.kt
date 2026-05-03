package com.rk.timetogo.domain.usecase.rewards

import com.rk.timetogo.domain.model.OwnedReward
import com.rk.timetogo.domain.model.Reward
import com.rk.timetogo.domain.repository.RewardRepository
import com.rk.timetogo.domain.repository.TimerRepository

class BuyRewardUseCase(
    private val rewardRepository: RewardRepository,
    private val timerRepository: TimerRepository
) {

    suspend operator fun invoke(reward: Reward): BuyRewardResult {
        val currentBankMillis = timerRepository.getSavedCurrentTimerTime()
        val currentBankMinutes = currentBankMillis / 60_000L

        if (currentBankMinutes < reward.priceMinutes) {
            return BuyRewardResult.NotEnoughMinutes
        }

        val newBankMillis = currentBankMillis - reward.priceMinutes * 60_000L

        timerRepository.saveCurrentTimerTime(newBankMillis)

        rewardRepository.addOwnedReward(
            OwnedReward(
                title = reward.title,
                priceMinutes = reward.priceMinutes,
                boughtAt = System.currentTimeMillis()
            )
        )

        return BuyRewardResult.Success(
            newBankMillis = newBankMillis
        )
    }
}

sealed class BuyRewardResult {
    data class Success(
        val newBankMillis: Long
    ) : BuyRewardResult()

    data object NotEnoughMinutes : BuyRewardResult()
}