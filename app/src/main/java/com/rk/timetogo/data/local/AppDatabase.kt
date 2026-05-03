package com.rk.timetogo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        TimerLogEntity::class,
        BlockedAppEntity::class,
        RewardEntity::class,
        OwnedRewardEntity::class,
        ActivityLabelEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun timerLogDao(): TimerLogDao
    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun rewardDao(): RewardDao
    abstract fun activityLabelDao(): ActivityLabelDao
}