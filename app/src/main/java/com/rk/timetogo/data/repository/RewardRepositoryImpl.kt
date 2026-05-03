package com.rk.timetogo.data.repository

import com.rk.timetogo.data.local.RewardDao
import com.rk.timetogo.data.mapper.toDomain
import com.rk.timetogo.data.mapper.toEntity
import com.rk.timetogo.domain.model.OwnedReward
import com.rk.timetogo.domain.model.Reward
import com.rk.timetogo.domain.repository.RewardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RewardRepositoryImpl(
    private val rewardDao: RewardDao
) : RewardRepository {

    override fun getAllRewards(): Flow<List<Reward>> {
        return rewardDao.getAllRewards().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getAllOwnedRewards(): Flow<List<OwnedReward>> {
        return rewardDao.getAllOwnedRewards().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun addReward(reward: Reward) {
        rewardDao.insertReward(reward.toEntity())
    }

    override suspend fun addOwnedReward(ownedReward: OwnedReward) {
        rewardDao.insertOwnedReward(ownedReward.toEntity())
    }

    override suspend fun deleteRewardById(rewardId: Long) {
        rewardDao.deleteRewardById(rewardId)
    }

    override suspend fun deleteOwnedRewardById(ownedRewardId: Long) {
        rewardDao.deleteOwnedRewardById(ownedRewardId)
    }
}