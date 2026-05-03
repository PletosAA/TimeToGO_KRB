package com.rk.timetogo.di

import android.content.Context
import com.rk.timetogo.data.local.DatabaseProvider
import com.rk.timetogo.data.preferences.TimerPreferencesDataSource
import com.rk.timetogo.data.repository.ActivityLabelRepositoryImpl
import com.rk.timetogo.data.repository.BlockedAppRepositoryImpl
import com.rk.timetogo.data.repository.RewardRepositoryImpl
import com.rk.timetogo.data.repository.TimerRepositoryImpl
import com.rk.timetogo.domain.repository.ActivityLabelRepository
import com.rk.timetogo.domain.repository.BlockedAppRepository
import com.rk.timetogo.domain.repository.RewardRepository
import com.rk.timetogo.domain.repository.TimerRepository
import com.rk.timetogo.domain.usecase.AddLogUseCase
import com.rk.timetogo.domain.usecase.DeleteLogUseCase
import com.rk.timetogo.domain.usecase.GetLogsUseCase
import com.rk.timetogo.domain.usecase.GetSavedCurrentTimerTimeUseCase
import com.rk.timetogo.domain.usecase.SaveCurrentTimerTimeUseCase
import com.rk.timetogo.domain.usecase.UpdateLogUseCase
import com.rk.timetogo.domain.usecase.activity.AddActivityLabelUseCase
import com.rk.timetogo.domain.usecase.activity.DeleteActivityLabelUseCase
import com.rk.timetogo.domain.usecase.activity.EnsureDefaultActivityLabelsUseCase
import com.rk.timetogo.domain.usecase.activity.GetActivityLabelsUseCase
import com.rk.timetogo.domain.usecase.activity.UpdateActivityLabelUseCase
import com.rk.timetogo.domain.usecase.blocking.ClearBlockedAppsUseCase
import com.rk.timetogo.domain.usecase.blocking.GetBlockedAppsUseCase
import com.rk.timetogo.domain.usecase.blocking.GetBlockedPackageNamesUseCase
import com.rk.timetogo.domain.usecase.blocking.SaveBlockedAppsUseCase
import com.rk.timetogo.domain.usecase.rewards.AddRewardUseCase
import com.rk.timetogo.domain.usecase.rewards.BuyRewardUseCase
import com.rk.timetogo.domain.usecase.rewards.DeleteOwnedRewardUseCase
import com.rk.timetogo.domain.usecase.rewards.DeleteRewardUseCase
import com.rk.timetogo.domain.usecase.rewards.GetOwnedRewardsUseCase
import com.rk.timetogo.domain.usecase.rewards.GetRewardsUseCase

object AppContainer {

    fun timerRepository(context: Context): TimerRepository {
        val appContext = context.applicationContext
        val database = DatabaseProvider.getDatabase(appContext)

        return TimerRepositoryImpl(
            timerLogDao = database.timerLogDao(),
            timerPreferencesDataSource = TimerPreferencesDataSource(appContext)
        )
    }

    fun rewardRepository(context: Context): RewardRepository {
        val appContext = context.applicationContext
        val database = DatabaseProvider.getDatabase(appContext)

        return RewardRepositoryImpl(
            rewardDao = database.rewardDao()
        )
    }

    fun blockedAppRepository(context: Context): BlockedAppRepository {
        val appContext = context.applicationContext
        val database = DatabaseProvider.getDatabase(appContext)

        return BlockedAppRepositoryImpl(
            blockedAppDao = database.blockedAppDao()
        )
    }

    fun activityLabelRepository(context: Context): ActivityLabelRepository {
        val appContext = context.applicationContext
        val database = DatabaseProvider.getDatabase(appContext)

        return ActivityLabelRepositoryImpl(
            activityLabelDao = database.activityLabelDao()
        )
    }

    fun addLogUseCase(context: Context): AddLogUseCase {
        return AddLogUseCase(timerRepository(context))
    }

    fun updateLogUseCase(context: Context): UpdateLogUseCase {
        return UpdateLogUseCase(timerRepository(context))
    }

    fun deleteLogUseCase(context: Context): DeleteLogUseCase {
        return DeleteLogUseCase(timerRepository(context))
    }

    fun getLogsUseCase(context: Context): GetLogsUseCase {
        return GetLogsUseCase(timerRepository(context))
    }

    fun saveCurrentTimerTimeUseCase(context: Context): SaveCurrentTimerTimeUseCase {
        return SaveCurrentTimerTimeUseCase(timerRepository(context))
    }

    fun getSavedCurrentTimerTimeUseCase(context: Context): GetSavedCurrentTimerTimeUseCase {
        return GetSavedCurrentTimerTimeUseCase(timerRepository(context))
    }

    fun getRewardsUseCase(context: Context): GetRewardsUseCase {
        return GetRewardsUseCase(rewardRepository(context))
    }

    fun getOwnedRewardsUseCase(context: Context): GetOwnedRewardsUseCase {
        return GetOwnedRewardsUseCase(rewardRepository(context))
    }

    fun addRewardUseCase(context: Context): AddRewardUseCase {
        return AddRewardUseCase(rewardRepository(context))
    }

    fun deleteRewardUseCase(context: Context): DeleteRewardUseCase {
        return DeleteRewardUseCase(rewardRepository(context))
    }

    fun deleteOwnedRewardUseCase(context: Context): DeleteOwnedRewardUseCase {
        return DeleteOwnedRewardUseCase(rewardRepository(context))
    }

    fun buyRewardUseCase(context: Context): BuyRewardUseCase {
        return BuyRewardUseCase(
            rewardRepository = rewardRepository(context),
            timerRepository = timerRepository(context)
        )
    }

    fun getBlockedAppsUseCase(context: Context): GetBlockedAppsUseCase {
        return GetBlockedAppsUseCase(blockedAppRepository(context))
    }

    fun getBlockedPackageNamesUseCase(context: Context): GetBlockedPackageNamesUseCase {
        return GetBlockedPackageNamesUseCase(blockedAppRepository(context))
    }

    fun saveBlockedAppsUseCase(context: Context): SaveBlockedAppsUseCase {
        return SaveBlockedAppsUseCase(blockedAppRepository(context))
    }

    fun clearBlockedAppsUseCase(context: Context): ClearBlockedAppsUseCase {
        return ClearBlockedAppsUseCase(blockedAppRepository(context))
    }

    fun getActivityLabelsUseCase(context: Context): GetActivityLabelsUseCase {
        return GetActivityLabelsUseCase(activityLabelRepository(context))
    }

    fun addActivityLabelUseCase(context: Context): AddActivityLabelUseCase {
        return AddActivityLabelUseCase(activityLabelRepository(context))
    }

    fun updateActivityLabelUseCase(context: Context): UpdateActivityLabelUseCase {
        return UpdateActivityLabelUseCase(activityLabelRepository(context))
    }

    fun deleteActivityLabelUseCase(context: Context): DeleteActivityLabelUseCase {
        return DeleteActivityLabelUseCase(activityLabelRepository(context))
    }

    fun ensureDefaultActivityLabelsUseCase(context: Context): EnsureDefaultActivityLabelsUseCase {
        return EnsureDefaultActivityLabelsUseCase(activityLabelRepository(context))
    }
}