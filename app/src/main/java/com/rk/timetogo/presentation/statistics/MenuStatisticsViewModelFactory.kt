package com.rk.timetogo.presentation.statistics

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.rk.timetogo.di.AppContainer

class MenuStatisticsViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MenuStatisticsViewModel::class.java)) {
            return MenuStatisticsViewModel(
                getLogsUseCase = AppContainer.getLogsUseCase(appContext),
                deleteLogUseCase = AppContainer.deleteLogUseCase(appContext),
                updateLogUseCase = AppContainer.updateLogUseCase(appContext)
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}