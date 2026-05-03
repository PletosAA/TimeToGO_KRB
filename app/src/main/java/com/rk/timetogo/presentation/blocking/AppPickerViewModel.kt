package com.rk.timetogo.presentation.blocking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rk.timetogo.domain.model.BlockedApp
import com.rk.timetogo.domain.usecase.blocking.GetBlockedPackageNamesUseCase
import com.rk.timetogo.domain.usecase.blocking.SaveBlockedAppsUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AppPickerViewModel(
    private val getBlockedPackageNamesUseCase: GetBlockedPackageNamesUseCase,
    private val saveBlockedAppsUseCase: SaveBlockedAppsUseCase
) : ViewModel() {

    private val _savedPackages = MutableStateFlow<Set<String>>(emptySet())
    val savedPackages: StateFlow<Set<String>> = _savedPackages

    private val _events = MutableSharedFlow<AppPickerEvent>()
    val events: SharedFlow<AppPickerEvent> = _events

    fun loadSavedSelection() {
        viewModelScope.launch {
            _savedPackages.value = getBlockedPackageNamesUseCase()
        }
    }

    fun saveSelection(apps: List<BlockedApp>) {
        viewModelScope.launch {
            saveBlockedAppsUseCase(apps)

            _savedPackages.value = apps.map { it.packageName }.toSet()

            _events.emit(
                AppPickerEvent.SelectionSaved(
                    selectedCount = apps.size
                )
            )
        }
    }
}

sealed class AppPickerEvent {
    data class SelectionSaved(
        val selectedCount: Int
    ) : AppPickerEvent()
}