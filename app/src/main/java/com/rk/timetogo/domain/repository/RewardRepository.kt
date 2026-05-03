package com.rk.timetogo.domain.repository

import com.rk.timetogo.domain.model.OwnedReward
import com.rk.timetogo.domain.model.Reward
import kotlinx.coroutines.flow.Flow

interface RewardRepository {

    fun getAllRewards(): Flow<List<Reward>>

    fun getAllOwnedRewards(): Flow<List<OwnedReward>>

    suspend fun addReward(reward: Reward)

    suspend fun addOwnedReward(ownedReward: OwnedReward)

    suspend fun deleteRewardById(rewardId: Long)

    suspend fun deleteOwnedRewardById(ownedRewardId: Long)
}