package com.rk.timetogo.presentation.blocking

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.rk.timetogo.di.AppContainer

class AppPickerViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppPickerViewModel::class.java)) {
            return AppPickerViewModel(
                getBlockedPackageNamesUseCase = AppContainer.getBlockedPackageNamesUseCase(appContext),
                saveBlockedAppsUseCase = AppContainer.saveBlockedAppsUseCase(appContext)
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}