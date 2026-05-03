package com.rk.timetogo.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rk.timetogo.domain.model.TimerLog
import com.rk.timetogo.domain.usecase.DeleteLogUseCase
import com.rk.timetogo.domain.usecase.GetLogsUseCase
import com.rk.timetogo.domain.usecase.UpdateLogUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class MenuStatisticsViewModel(
    private val getLogsUseCase: GetLogsUseCase,
    private val deleteLogUseCase: DeleteLogUseCase,
    private val updateLogUseCase: UpdateLogUseCase
) : ViewModel() {

    private val selectedPeriodFlow = MutableStateFlow(StatisticsPeriod.DAY)
    private val selectedTaskFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<MenuStatisticsUiState> = combine(
        getLogsUseCase(),
        selectedPeriodFlow,
        selectedTaskFlow
    ) { allLogs, selectedPeriod, selectedTask ->

        val availableTasks = buildList {
            add("Усі задачі")
            addAll(allLogs.map { it.title }.distinct().sorted())
        }

        val logsByTask = if (selectedTask == null || selectedTask == "Усі задачі") {
            allLogs
        } else {
            allLogs.filter { it.title == selectedTask }
        }

        val logsByPeriod = filterLogsByPeriod(logsByTask, selectedPeriod)
            .sortedByDescending { it.startTime }

        val chartPoints = buildChartPoints(logsByPeriod, selectedPeriod)

        MenuStatisticsUiState(
            selectedPeriod = selectedPeriod,
            selectedTask = selectedTask,
            availableTasks = availableTasks,
            filteredLogs = logsByPeriod,
            chartPoints = chartPoints
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MenuStatisticsUiState()
    )

    fun onPeriodSelected(period: StatisticsPeriod) {
        selectedPeriodFlow.value = period
    }

    fun onTaskSelected(task: String) {
        selectedTaskFlow.value = if (task == "Усі задачі") null else task
    }

    fun deleteLog(logId: Long) {
        viewModelScope.launch {
            deleteLogUseCase(logId)
        }
    }

    fun updateLog(log: TimerLog) {
        viewModelScope.launch {
            updateLogUseCase(log)
        }
    }

    private fun filterLogsByPeriod(
        logs: List<TimerLog>,
        period: StatisticsPeriod
    ): List<TimerLog> {
        return when (period) {
            StatisticsPeriod.DAY -> logs.filter { isInCurrentDay(it.startTime) }
            StatisticsPeriod.WEEK -> logs.filter { isInCurrentWeek(it.startTime) }
            StatisticsPeriod.MONTH -> logs.filter { isInCurrentMonth(it.startTime) }
        }
    }

    private fun buildChartPoints(
        logs: List<TimerLog>,
        period: StatisticsPeriod
    ): List<ChartPoint> {
        return when (period) {
            StatisticsPeriod.DAY -> buildDayPoints(logs)
            StatisticsPeriod.WEEK -> buildWeekPoints(logs)
            StatisticsPeriod.MONTH -> buildMonthPoints(logs)
        }
    }

    /**
     * День = 24 столбца по часам: 00..23
     */
    private fun buildDayPoints(logs: List<TimerLog>): List<ChartPoint> {
        val minutesByHour = FloatArray(24) { 0f }

        logs.forEach { log ->
            val hour = getHourOfDay(log.startTime)
            minutesByHour[hour] += log.duration / 60000f
        }

        return (0..23).map { hour ->
            ChartPoint(
                label = hour.toString().padStart(2, '0'),
                value = minutesByHour[hour]
            )
        }
    }

    /**
     * Неделя = 7 столбцов: Пн..Вс
     */
    private fun buildWeekPoints(logs: List<TimerLog>): List<ChartPoint> {
        val labels = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
        val minutesByDay = FloatArray(7) { 0f }

        logs.forEach { log ->
            val dayIndex = getMondayBasedDayIndex(log.startTime)
            minutesByDay[dayIndex] += log.duration / 60000f
        }

        return labels.mapIndexed { index, label ->
            ChartPoint(
                label = label,
                value = minutesByDay[index]
            )
        }
    }

    /**
     * Месяц = столбцы по дням месяца: 1..N
     */
    private fun buildMonthPoints(logs: List<TimerLog>): List<ChartPoint> {
        val now = Calendar.getInstance()
        val daysInMonth = now.getActualMaximum(Calendar.DAY_OF_MONTH)
        val minutesByDay = FloatArray(daysInMonth) { 0f }

        logs.forEach { log ->
            val dayOfMonth = getDayOfMonth(log.startTime)
            val index = dayOfMonth - 1
            if (index in minutesByDay.indices) {
                minutesByDay[index] += log.duration / 60000f
            }
        }

        return (1..daysInMonth).map { day ->
            ChartPoint(
                label = day.toString(),
                value = minutesByDay[day - 1]
            )
        }
    }

    private fun isInCurrentDay(timeMillis: Long): Boolean {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = timeMillis }

        return now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    }

    private fun isInCurrentWeek(timeMillis: Long): Boolean {
        val now = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
        }

        val target = Calendar.getInstance().apply {
            this.timeInMillis = timeMillis
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
        }

        return now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                now.get(Calendar.WEEK_OF_YEAR) == target.get(Calendar.WEEK_OF_YEAR)
    }

    private fun isInCurrentMonth(timeMillis: Long): Boolean {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { this.timeInMillis = timeMillis }

        return now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                now.get(Calendar.MONTH) == target.get(Calendar.MONTH)
    }

    private fun getHourOfDay(timeMillis: Long): Int {
        return Calendar.getInstance().apply {
            this.timeInMillis = timeMillis
        }.get(Calendar.HOUR_OF_DAY)
    }

    /**
     * Пн = 0 ... Вс = 6
     */
    private fun getMondayBasedDayIndex(timeMillis: Long): Int {
        val day = Calendar.getInstance().apply {
            this.timeInMillis = timeMillis
        }.get(Calendar.DAY_OF_WEEK)

        return when (day) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    private fun getDayOfMonth(timeMillis: Long): Int {
        return Calendar.getInstance().apply {
            this.timeInMillis = timeMillis
        }.get(Calendar.DAY_OF_MONTH)
    }
}

data class MenuStatisticsUiState(
    val selectedPeriod: StatisticsPeriod = StatisticsPeriod.DAY,
    val selectedTask: String? = null,
    val availableTasks: List<String> = listOf("Усі задачі"),
    val filteredLogs: List<TimerLog> = emptyList(),
    val chartPoints: List<ChartPoint> = emptyList()
)