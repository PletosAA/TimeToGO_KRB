package com.rk.timetogo.presentation.rewards

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.rk.timetogo.di.AppContainer

class RewardsViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RewardsViewModel::class.java)) {
            return RewardsViewModel(
                getRewardsUseCase = AppContainer.getRewardsUseCase(appContext),
                getOwnedRewardsUseCase = AppContainer.getOwnedRewardsUseCase(appContext),
                addRewardUseCase = AppContainer.addRewardUseCase(appContext),
                deleteRewardUseCase = AppContainer.deleteRewardUseCase(appContext),
                deleteOwnedRewardUseCase = AppContainer.deleteOwnedRewardUseCase(appContext),
                buyRewardUseCase = AppContainer.buyRewardUseCase(appContext),
                getSavedCurrentTimerTimeUseCase = AppContainer.getSavedCurrentTimerTimeUseCase(appContext)
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}