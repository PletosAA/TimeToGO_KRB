package com.rk.timetogo.presentation.fragments

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Chronometer
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.rk.timetogo.R
import com.rk.timetogo.presentation.MainFragmentViewModel
import com.rk.timetogo.presentation.MainFragmentViewModelFactory
import com.rk.timetogo.presentation.PomodoroSessionType
import com.rk.timetogo.presentation.TimerMode
import com.rk.timetogo.presentation.TimerUiState
import com.rk.timetogo.presentation.blocking.AppPickerActivity
import com.rk.timetogo.presentation.rewards.RewardsActivity
import kotlinx.coroutines.launch

class MainFragment : Fragment() {

    private lateinit var vm: MainFragmentViewModel

    private lateinit var btnStartPauseTimer: FloatingActionButton
    private lateinit var btnStopTimer: FloatingActionButton
    private lateinit var btnAcceptTimer: FloatingActionButton

    private lateinit var cardRewards: MaterialCardView
    private lateinit var cardBlockedApps: MaterialCardView
    private lateinit var cardStatistics: MaterialCardView

    private lateinit var clockFace: Chronometer
    private lateinit var totalTimeFace: TextView
    private lateinit var selectedActivityFace: TextView
    private lateinit var tvModeInfo: TextView
    private lateinit var tvRewardsTitle: TextView
    private lateinit var tvBlockedAppsCardTitle: TextView

    private val prefs by lazy {
        requireContext().getSharedPreferences("pomodoro_prefs", Context.MODE_PRIVATE)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_main, container, false)
    }

    override fun onResume() {
        super.onResume()
        vm.refreshTotalBank()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        vm = ViewModelProvider(
            this,
            MainFragmentViewModelFactory(requireContext())
        )[MainFragmentViewModel::class.java]

        btnStartPauseTimer = view.findViewById(R.id.fab_start_timer)
        btnStopTimer = view.findViewById(R.id.fab_stop_timer)
        btnAcceptTimer = view.findViewById(R.id.fab_accept_timer)

        cardStatistics = view.findViewById(R.id.mcv_menu_statistics)
        cardRewards = view.findViewById(R.id.ll_menu_second)
        cardBlockedApps = view.findViewById(R.id.mcv_menu_third)

        clockFace = view.findViewById(R.id.chronometer_main)
        totalTimeFace = view.findViewById(R.id.tv_total_time_bank)
        selectedActivityFace = view.findViewById(R.id.tv_selected_activity)
        tvModeInfo = view.findViewById(R.id.tv_mode_info)
        tvRewardsTitle = view.findViewById(R.id.tv_menu_mode_title)
        tvBlockedAppsCardTitle = view.findViewById(R.id.tv_menu_blocking_title)

        tvRewardsTitle.text = "Обмін винагород"
        tvBlockedAppsCardTitle.text = "Блокування застосунків"

        applySavedPomodoroSettings()
        setupClicks()
        observeTimerState()
    }

    private fun applySavedPomodoroSettings() {
        val savedWork = prefs.getInt(KEY_POMODORO_WORK, 25)
        val savedBreak = prefs.getInt(KEY_POMODORO_BREAK, 5)
        vm.updatePomodoroConfig(savedWork, savedBreak)
    }

    private fun setupClicks() {
        btnStartPauseTimer.setOnClickListener {
            val state = vm.timerState.value

            when {
                state.isRunning -> {
                    vm.onStartPauseClicked()
                }

                shouldResumeExistingSession(state) -> {
                    vm.onStartPauseClicked()
                }

                else -> {
                    showTimerTypeChooser()
                }
            }
        }

        btnStopTimer.setOnClickListener {
            vm.onStopClicked()
        }

        btnAcceptTimer.setOnClickListener {
            vm.onAcceptClicked()
        }

        cardRewards.setOnClickListener {
            startActivity(Intent(requireContext(), RewardsActivity::class.java))
        }

        cardBlockedApps.setOnClickListener {
            startActivity(Intent(requireContext(), AppPickerActivity::class.java))
        }

        cardStatistics.setOnClickListener {
            findNavController().navigate(R.id.menuStatisticsFragment)
        }
    }

    private fun shouldResumeExistingSession(state: TimerUiState): Boolean {
        return when (state.timerMode) {
            TimerMode.MANUAL -> {
                state.totalElapsedMillis > 0L || state.selectedActivityId != null
            }

            TimerMode.POMODORO -> {
                val fullDuration = if (state.pomodoroSessionType == PomodoroSessionType.WORK) {
                    state.pomodoroWorkMinutes * 60_000L
                } else {
                    state.pomodoroBreakMinutes * 60_000L
                }

                state.selectedActivityId != null ||
                        state.pomodoroRemainingMillis < fullDuration ||
                        state.pomodoroSessionType == PomodoroSessionType.BREAK
            }
        }
    }

    private fun showTimerTypeChooser() {
        val items = arrayOf("Звичайний секундомір", "Помодоро")

        AlertDialog.Builder(requireContext())
            .setTitle("Обери режим таймера")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> {
                        vm.setTimerMode(TimerMode.MANUAL)
                        showActivityPickerAndStart()
                    }

                    1 -> {
                        vm.setTimerMode(TimerMode.POMODORO)
                        showPomodoroSetupThenStart()
                    }
                }
            }
            .setNegativeButton("Відміна", null)
            .show()
    }

    private fun showPomodoroSetupThenStart() {
        val currentState = vm.timerState.value

        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val pad = dp(20)
            setPadding(pad, pad, pad, pad)
        }

        val workInput = EditText(requireContext()).apply {
            hint = "Робота, хв"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(currentState.pomodoroWorkMinutes.toString())
        }

        val breakInput = EditText(requireContext()).apply {
            hint = "Перерва, хв"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(currentState.pomodoroBreakMinutes.toString())
        }

        container.addView(workInput)
        container.addView(breakInput)

        AlertDialog.Builder(requireContext())
            .setTitle("Налаштування помодоро")
            .setView(container)
            .setPositiveButton("Далі") { _, _ ->
                val workMinutes = workInput.text.toString().toIntOrNull()?.coerceAtLeast(1) ?: 25
                val breakMinutes = breakInput.text.toString().toIntOrNull()?.coerceAtLeast(1) ?: 5

                prefs.edit()
                    .putInt(KEY_POMODORO_WORK, workMinutes)
                    .putInt(KEY_POMODORO_BREAK, breakMinutes)
                    .apply()

                vm.updatePomodoroConfig(workMinutes, breakMinutes)
                showActivityPickerAndStart()
            }
            .setNegativeButton("Відміна", null)
            .show()
    }

    private fun showActivityPickerAndStart() {
        val state = vm.timerState.value

        val sheet = ActivityPickerBottomSheet(
            activities = state.activities,
            onActivitySelected = { activity ->
                vm.onActivitySelected(activity.id, activity.title)
                vm.onStartPauseClicked()
            },
            onAddActivityClicked = { title ->
                vm.addNewActivityAndStart(title)
            }
        )

        sheet.show(childFragmentManager, "ActivityPickerBottomSheet")
    }

    private fun observeTimerState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.timerState.collect { state ->

                    if (state.timerMode == TimerMode.MANUAL) {
                        tvModeInfo.text = "Режим: секундомір"

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            clockFace.isCountDown = false
                        }

                        if (state.isRunning) {
                            btnStartPauseTimer.setImageResource(R.drawable.ic_pause_timer_btn)

                            val startedAtElapsed = state.startedAtElapsedRealtime
                                ?: SystemClock.elapsedRealtime()

                            clockFace.base = startedAtElapsed - state.totalElapsedMillis
                            clockFace.start()
                        } else {
                            btnStartPauseTimer.setImageResource(R.drawable.ic_start_timer_btn)
                            clockFace.stop()
                            clockFace.base = SystemClock.elapsedRealtime() - state.totalElapsedMillis
                        }

                    } else {
                        val sessionText = if (state.pomodoroSessionType == PomodoroSessionType.WORK) {
                            "Помодоро: працює"
                        } else {
                            "Помодоро: перерва"
                        }

                        tvModeInfo.text = sessionText

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            clockFace.isCountDown = true
                        }

                        btnStartPauseTimer.setImageResource(
                            if (state.isRunning) R.drawable.ic_pause_timer_btn
                            else R.drawable.ic_start_timer_btn
                        )

                        clockFace.stop()
                        clockFace.base = SystemClock.elapsedRealtime() + state.pomodoroRemainingMillis

                        if (state.isRunning) {
                            clockFace.start()
                        }
                    }

                    totalTimeFace.text = formatDuration(state.totalBankMillis)
                    selectedActivityFace.text =
                        state.selectedActivityTitle ?: "Активність не обрана"
                }
            }
        }
    }

    private fun formatDuration(timeMillis: Long): String {
        val totalSeconds = timeMillis / 1000
        val seconds = totalSeconds % 60
        val minutes = (totalSeconds / 60) % 60
        val hours = (totalSeconds / 3600) % 24
        val days = totalSeconds / 86400
        return "$days : $hours : $minutes : $seconds"
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    companion object {
        private const val KEY_POMODORO_WORK = "pomodoro_work"
        private const val KEY_POMODORO_BREAK = "pomodoro_break"
    }
}