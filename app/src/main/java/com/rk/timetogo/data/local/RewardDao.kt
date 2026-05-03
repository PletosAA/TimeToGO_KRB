package com.rk.timetogo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RewardDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReward(reward: RewardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOwnedReward(reward: OwnedRewardEntity)

    @Query("SELECT * FROM rewards ORDER BY id DESC")
    fun getAllRewards(): Flow<List<RewardEntity>>

    @Query("SELECT * FROM owned_rewards ORDER BY boughtAt DESC")
    fun getAllOwnedRewards(): Flow<List<OwnedRewardEntity>>

    @Query("DELETE FROM rewards WHERE id = :rewardId")
    suspend fun deleteRewardById(rewardId: Long)

    @Query("DELETE FROM owned_rewards WHERE id = :ownedRewardId")
    suspend fun deleteOwnedRewardById(ownedRewardId: Long)
}