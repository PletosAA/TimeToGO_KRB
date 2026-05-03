package com.rk.timetogo.data.mapper

import com.rk.timetogo.data.local.OwnedRewardEntity
import com.rk.timetogo.data.local.RewardEntity
import com.rk.timetogo.domain.model.OwnedReward
import com.rk.timetogo.domain.model.Reward

fun RewardEntity.toDomain(): Reward {
    return Reward(
        id = id,
        title = title,
        priceMinutes = priceMinutes
    )
}

fun Reward.toEntity(): RewardEntity {
    return RewardEntity(
        id = id,
        title = title,
        priceMinutes = priceMinutes
    )
}

fun OwnedRewardEntity.toDomain(): OwnedReward {
    return OwnedReward(
        id = id,
        title = title,
        priceMinutes = priceMinutes,
        boughtAt = boughtAt
    )
}

fun OwnedReward.toEntity(): OwnedRewardEntity {
    return OwnedRewardEntity(
        id = id,
        title = title,
        priceMinutes = priceMinutes,
        boughtAt = boughtAt
    )
}