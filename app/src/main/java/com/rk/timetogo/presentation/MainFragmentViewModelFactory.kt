package com.rk.timetogo.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.rk.timetogo.di.AppContainer

class MainFragmentViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainFragmentViewModel::class.java)) {
            return MainFragmentViewModel(
                addLogUseCase = AppContainer.addLogUseCase(appContext),
                updateLogUseCase = AppContainer.updateLogUseCase(appContext),
                deleteLogUseCase = AppContainer.deleteLogUseCase(appContext),
                getLogsUseCase = AppContainer.getLogsUseCase(appContext),
                saveCurrentTimerTimeUseCase = AppContainer.saveCurrentTimerTimeUseCase(appContext),
                getSavedCurrentTimerTimeUseCase = AppContainer.getSavedCurrentTimerTimeUseCase(appContext),
                getActivityLabelsUseCase = AppContainer.getActivityLabelsUseCase(appContext),
                addActivityLabelUseCase = AppContainer.addActivityLabelUseCase(appContext),
                ensureDefaultActivityLabelsUseCase = AppContainer.ensureDefaultActivityLabelsUseCase(appContext)
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}