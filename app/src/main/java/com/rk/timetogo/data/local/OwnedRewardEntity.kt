package com.rk.timetogo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "owned_rewards")
data class OwnedRewardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val priceMinutes: Int,
    val boughtAt: Long = System.currentTimeMillis()
)