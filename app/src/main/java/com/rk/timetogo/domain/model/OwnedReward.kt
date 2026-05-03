package com.rk.timetogo.domain.model

data class OwnedReward(
    val id: Long = 0,
    val title: String,
    val priceMinutes: Int,
    val boughtAt: Long
)