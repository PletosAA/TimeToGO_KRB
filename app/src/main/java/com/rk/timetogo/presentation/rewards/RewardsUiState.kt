package com.rk.timetogo.presentation.rewards

import com.rk.timetogo.domain.model.OwnedReward
import com.rk.timetogo.domain.model.Reward

data class RewardsUiState(
    val balanceMinutes: Long = 0L,
    val rewards: List<Reward> = emptyList(),
    val ownedRewards: List<OwnedReward> = emptyList()
)