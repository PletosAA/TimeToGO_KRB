package com.rk.timetogo.presentation

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rk.timetogo.domain.model.ActivityLabel
import com.rk.timetogo.domain.model.TimerLog
import com.rk.timetogo.domain.usecase.AddLogUseCase
import com.rk.timetogo.domain.usecase.DeleteLogUseCase
import com.rk.timetogo.domain.usecase.GetLogsUseCase
import com.rk.timetogo.domain.usecase.GetSavedCurrentTimerTimeUseCase
import com.rk.timetogo.domain.usecase.SaveCurrentTimerTimeUseCase
import com.rk.timetogo.domain.usecase.UpdateLogUseCase
import com.rk.timetogo.domain.usecase.activity.AddActivityLabelUseCase
import com.rk.timetogo.domain.usecase.activity.EnsureDefaultActivityLabelsUseCase
import com.rk.timetogo.domain.usecase.activity.GetActivityLabelsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainFragmentViewModel(
    private val addLogUseCase: AddLogUseCase,
    private val updateLogUseCase: UpdateLogUseCase,
    private val deleteLogUseCase: DeleteLogUseCase,
    private val getLogsUseCase: GetLogsUseCase,
    private val saveCurrentTimerTimeUseCase: SaveCurrentTimerTimeUseCase,
    private val getSavedCurrentTimerTimeUseCase: GetSavedCurrentTimerTimeUseCase,
    private val getActivityLabelsUseCase: GetActivityLabelsUseCase,
    private val addActivityLabelUseCase: AddActivityLabelUseCase,
    private val ensureDefaultActivityLabelsUseCase: EnsureDefaultActivityLabelsUseCase
) : ViewModel() {

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

    val logs: StateFlow<List<TimerLog>> = getLogsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var pomodoroJob: Job? = null

    init {
        refreshTotalBank()
        observeActivityLabels()
    }

    fun refreshTotalBank() {
        viewModelScope.launch {
            val savedTotalBankTime = getSavedCurrentTimerTimeUseCase()
            _timerState.value = _timerState.value.copy(
                totalBankMillis = savedTotalBankTime
            )
        }
    }

    private fun observeActivityLabels() {
        viewModelScope.launch {
            ensureDefaultActivityLabelsUseCase()

            getActivityLabelsUseCase().collect { labels ->
                _timerState.value = _timerState.value.copy(
                    activities = labels
                )
            }
        }
    }

    fun onStartPauseClicked() {
        when (_timerState.value.timerMode) {
            TimerMode.MANUAL -> handleManualStartPause()
            TimerMode.POMODORO -> handlePomodoroStartPause()
        }
    }

    fun onStopClicked() {
        when (_timerState.value.timerMode) {
            TimerMode.MANUAL -> stopManualTimer()
            TimerMode.POMODORO -> stopPomodoroTimer()
        }
    }

    fun onAcceptClicked() {
        when (_timerState.value.timerMode) {
            TimerMode.MANUAL -> acceptManualTimer()
            TimerMode.POMODORO -> acceptPomodoroPhase()
        }
    }

    fun onActivitySelected(activityId: Long, activityTitle: String) {
        _timerState.value = _timerState.value.copy(
            selectedActivityId = activityId,
            selectedActivityTitle = activityTitle
        )
    }

    fun addNewActivity(title: String) {
        if (title.isBlank()) return

        viewModelScope.launch {
            addActivityLabelUseCase(title)
        }
    }

    fun addNewActivityAndStart(title: String) {
        if (title.isBlank()) return

        viewModelScope.launch {
            val addedActivity = addActivityLabelUseCase(title)

            _timerState.value = _timerState.value.copy(
                selectedActivityId = addedActivity.id,
                selectedActivityTitle = addedActivity.title
            )

            onStartPauseClicked()
        }
    }

    fun setTimerMode(mode: TimerMode) {
        val currentState = _timerState.value

        if (currentState.timerMode == mode) return

        pomodoroJob?.cancel()

        _timerState.value = if (mode == TimerMode.MANUAL) {
            currentState.copy(
                timerMode = TimerMode.MANUAL,
                isRunning = false,
                totalElapsedMillis = 0L,
                startedAtEpochMillis = null,
                startedAtElapsedRealtime = null,
                pomodoroSessionType = PomodoroSessionType.WORK,
                pomodoroRemainingMillis = currentState.pomodoroWorkMinutes * 60_000L,
                pomodoroStartedRemainingMillis = currentState.pomodoroWorkMinutes * 60_000L,
                pomodoroSessionDurationMillis = currentState.pomodoroWorkMinutes * 60_000L
            )
        } else {
            currentState.copy(
                timerMode = TimerMode.POMODORO,
                isRunning = false,
                totalElapsedMillis = 0L,
                startedAtEpochMillis = null,
                startedAtElapsedRealtime = null,
                pomodoroSessionType = PomodoroSessionType.WORK,
                pomodoroRemainingMillis = currentState.pomodoroWorkMinutes * 60_000L,
                pomodoroStartedRemainingMillis = currentState.pomodoroWorkMinutes * 60_000L,
                pomodoroSessionDurationMillis = currentState.pomodoroWorkMinutes * 60_000L
            )
        }
    }

    fun updatePomodoroConfig(workMinutes: Int, breakMinutes: Int) {
        val safeWork = workMinutes.coerceAtLeast(1)
        val safeBreak = breakMinutes.coerceAtLeast(1)
        val currentState = _timerState.value

        pomodoroJob?.cancel()

        val newDuration = if (currentState.pomodoroSessionType == PomodoroSessionType.WORK) {
            safeWork * 60_000L
        } else {
            safeBreak * 60_000L
        }

        _timerState.value = currentState.copy(
            isRunning = false,
            startedAtEpochMillis = null,
            startedAtElapsedRealtime = null,
            pomodoroWorkMinutes = safeWork,
            pomodoroBreakMinutes = safeBreak,
            pomodoroRemainingMillis = newDuration,
            pomodoroStartedRemainingMillis = newDuration,
            pomodoroSessionDurationMillis = newDuration
        )
    }

    private fun handleManualStartPause() {
        val currentState = _timerState.value

        if (!currentState.isRunning) {
            val nowEpoch = System.currentTimeMillis()
            val nowElapsed = SystemClock.elapsedRealtime()

            _timerState.value = currentState.copy(
                isRunning = true,
                startedAtEpochMillis = currentState.startedAtEpochMillis ?: nowEpoch,
                startedAtElapsedRealtime = nowElapsed
            )
        } else {
            pauseManualTimer()
        }
    }

    private fun pauseManualTimer() {
        val currentState = _timerState.value
        val nowElapsed = SystemClock.elapsedRealtime()
        val startedAtElapsed = currentState.startedAtElapsedRealtime ?: nowElapsed

        val newElapsed = currentState.totalElapsedMillis + (nowElapsed - startedAtElapsed)

        _timerState.value = currentState.copy(
            isRunning = false,
            totalElapsedMillis = newElapsed,
            startedAtElapsedRealtime = null
        )
    }

    private fun stopManualTimer() {
        _timerState.value = _timerState.value.copy(
            timerMode = TimerMode.MANUAL,
            isRunning = false,
            totalElapsedMillis = 0L,
            startedAtEpochMillis = null,
            startedAtElapsedRealtime = null,
            selectedActivityId = null,
            selectedActivityTitle = null
        )
    }

    private fun acceptManualTimer() {
        viewModelScope.launch {
            var currentState = _timerState.value

            if (currentState.isRunning) {
                pauseManualTimer()
                currentState = _timerState.value
            }

            val startEpoch = currentState.startedAtEpochMillis
            val duration = currentState.totalElapsedMillis

            if (startEpoch != null && duration > 0L) {
                val endEpoch = System.currentTimeMillis()
                val newBank = currentState.totalBankMillis + duration

                addLogUseCase(
                    TimerLog(
                        id = 0,
                        title = currentState.selectedActivityTitle ?: "Без назви",
                        startTime = startEpoch,
                        endTime = endEpoch,
                        date = startEpoch,
                        duration = duration
                    )
                )

                saveCurrentTimerTimeUseCase(newBank)

                _timerState.value = currentState.copy(
                    timerMode = TimerMode.MANUAL,
                    isRunning = false,
                    totalElapsedMillis = 0L,
                    startedAtEpochMillis = null,
                    startedAtElapsedRealtime = null,
                    totalBankMillis = newBank,
                    selectedActivityId = null,
                    selectedActivityTitle = null
                )
            }
        }
    }

    private fun handlePomodoroStartPause() {
        val currentState = _timerState.value

        if (currentState.isRunning) {
            pausePomodoroTimer()
            return
        }

        val nowElapsed = SystemClock.elapsedRealtime()
        val nowEpoch = System.currentTimeMillis()

        _timerState.value = currentState.copy(
            isRunning = true,
            startedAtElapsedRealtime = nowElapsed,
            startedAtEpochMillis = currentState.startedAtEpochMillis ?: nowEpoch,
            pomodoroStartedRemainingMillis = currentState.pomodoroRemainingMillis
        )

        startPomodoroTicker()
    }

    private fun startPomodoroTicker() {
        pomodoroJob?.cancel()

        pomodoroJob = viewModelScope.launch {
            while (true) {
                val state = _timerState.value

                if (!state.isRunning || state.timerMode != TimerMode.POMODORO) break

                val startedAtElapsed = state.startedAtElapsedRealtime ?: SystemClock.elapsedRealtime()
                val passed = SystemClock.elapsedRealtime() - startedAtElapsed
                val newRemaining = (state.pomodoroStartedRemainingMillis - passed).coerceAtLeast(0L)

                _timerState.value = state.copy(
                    pomodoroRemainingMillis = newRemaining
                )

                if (newRemaining <= 0L) {
                    completePomodoroPhase()
                    break
                }

                delay(250)
            }
        }
    }

    private fun pausePomodoroTimer() {
        pomodoroJob?.cancel()

        val state = _timerState.value
        val startedAtElapsed = state.startedAtElapsedRealtime ?: SystemClock.elapsedRealtime()
        val passed = SystemClock.elapsedRealtime() - startedAtElapsed
        val newRemaining = (state.pomodoroStartedRemainingMillis - passed).coerceAtLeast(0L)

        _timerState.value = state.copy(
            isRunning = false,
            startedAtElapsedRealtime = null,
            pomodoroRemainingMillis = newRemaining,
            pomodoroStartedRemainingMillis = newRemaining
        )
    }

    private fun stopPomodoroTimer() {
        pomodoroJob?.cancel()

        val state = _timerState.value
        val resetDuration = state.pomodoroWorkMinutes * 60_000L

        _timerState.value = state.copy(
            timerMode = TimerMode.MANUAL,
            isRunning = false,
            totalElapsedMillis = 0L,
            startedAtEpochMillis = null,
            startedAtElapsedRealtime = null,
            selectedActivityId = null,
            selectedActivityTitle = null,
            pomodoroSessionType = PomodoroSessionType.WORK,
            pomodoroRemainingMillis = resetDuration,
            pomodoroStartedRemainingMillis = resetDuration,
            pomodoroSessionDurationMillis = resetDuration
        )
    }

    private fun acceptPomodoroPhase() {
        viewModelScope.launch {
            var state = _timerState.value

            if (state.isRunning) {
                pausePomodoroTimer()
                state = _timerState.value
            }

            if (state.pomodoroSessionType == PomodoroSessionType.WORK) {
                val elapsed = (state.pomodoroSessionDurationMillis - state.pomodoroRemainingMillis)
                    .coerceAtLeast(0L)

                if (elapsed > 0L) {
                    val endEpoch = System.currentTimeMillis()
                    val startEpoch = endEpoch - elapsed
                    val newBank = state.totalBankMillis + elapsed

                    addLogUseCase(
                        TimerLog(
                            id = 0,
                            title = state.selectedActivityTitle ?: "Pomodoro",
                            startTime = startEpoch,
                            endTime = endEpoch,
                            date = startEpoch,
                            duration = elapsed
                        )
                    )

                    saveCurrentTimerTimeUseCase(newBank)

                    state = state.copy(
                        totalBankMillis = newBank
                    )
                }

                moveToBreakPhase(state)
            } else {
                resetToInitialManualState(state)
            }
        }
    }

    private fun completePomodoroPhase() {
        viewModelScope.launch {
            val state = _timerState.value

            if (state.pomodoroSessionType == PomodoroSessionType.WORK) {
                val duration = state.pomodoroSessionDurationMillis
                val endEpoch = System.currentTimeMillis()
                val startEpoch = endEpoch - duration
                val newBank = state.totalBankMillis + duration

                addLogUseCase(
                    TimerLog(
                        id = 0,
                        title = state.selectedActivityTitle ?: "Pomodoro",
                        startTime = startEpoch,
                        endTime = endEpoch,
                        date = startEpoch,
                        duration = duration
                    )
                )

                saveCurrentTimerTimeUseCase(newBank)

                moveToBreakPhase(
                    state.copy(totalBankMillis = newBank)
                )
            } else {
                resetToInitialManualState(state)
            }
        }
    }

    private fun moveToBreakPhase(baseState: TimerUiState) {
        pomodoroJob?.cancel()

        val breakDuration = baseState.pomodoroBreakMinutes * 60_000L

        _timerState.value = baseState.copy(
            timerMode = TimerMode.POMODORO,
            isRunning = false,
            startedAtEpochMillis = null,
            startedAtElapsedRealtime = null,
            pomodoroSessionType = PomodoroSessionType.BREAK,
            pomodoroRemainingMillis = breakDuration,
            pomodoroStartedRemainingMillis = breakDuration,
            pomodoroSessionDurationMillis = breakDuration
        )
    }

    private fun resetToInitialManualState(baseState: TimerUiState = _timerState.value) {
        pomodoroJob?.cancel()

        _timerState.value = baseState.copy(
            timerMode = TimerMode.MANUAL,
            isRunning = false,
            totalElapsedMillis = 0L,
            startedAtEpochMillis = null,
            startedAtElapsedRealtime = null,
            selectedActivityId = null,
            selectedActivityTitle = null,
            pomodoroSessionType = PomodoroSessionType.WORK,
            pomodoroRemainingMillis = baseState.pomodoroWorkMinutes * 60_000L,
            pomodoroStartedRemainingMillis = baseState.pomodoroWorkMinutes * 60_000L,
            pomodoroSessionDurationMillis = baseState.pomodoroWorkMinutes * 60_000L
        )
    }

    override fun onCleared() {
        super.onCleared()
        pomodoroJob?.cancel()
    }
}

data class TimerUiState(
    val isRunning: Boolean = false,
    val totalElapsedMillis: Long = 0L,
    val startedAtEpochMillis: Long? = null,
    val startedAtElapsedRealtime: Long? = null,
    val totalBankMillis: Long = 0L,
    val selectedActivityId: Long? = null,
    val selectedActivityTitle: String? = null,
    val timerMode: TimerMode = TimerMode.MANUAL,
    val pomodoroWorkMinutes: Int = 25,
    val pomodoroBreakMinutes: Int = 5,
    val pomodoroSessionType: PomodoroSessionType = PomodoroSessionType.WORK,
    val pomodoroRemainingMillis: Long = 25 * 60_000L,
    val pomodoroStartedRemainingMillis: Long = 25 * 60_000L,
    val pomodoroSessionDurationMillis: Long = 25 * 60_000L,
    val activities: List<ActivityLabel> = emptyList()
)

enum class TimerMode {
    MANUAL,
    POMODORO
}

enum class PomodoroSessionType {
    WORK,
    BREAK
}