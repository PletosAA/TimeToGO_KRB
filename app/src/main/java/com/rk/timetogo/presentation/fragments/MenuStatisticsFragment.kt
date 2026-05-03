package com.rk.timetogo.presentation.fragments

import android.graphics.Canvas
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.rk.timetogo.R
import com.rk.timetogo.domain.model.TimerLog
import com.rk.timetogo.presentation.adapters.LogAdapter
import com.rk.timetogo.presentation.statistics.ChartPoint
import com.rk.timetogo.presentation.statistics.LogDetailsBottomSheet
import com.rk.timetogo.presentation.statistics.MenuStatisticsViewModel
import com.rk.timetogo.presentation.statistics.MenuStatisticsViewModelFactory
import com.rk.timetogo.presentation.statistics.StatisticsPeriod
import kotlinx.coroutines.launch

class MenuStatisticsFragment : Fragment() {

    private lateinit var vm: MenuStatisticsViewModel

    private lateinit var barChart: BarChart
    private lateinit var rvLogs: RecyclerView
    private lateinit var spinnerPeriod: Spinner
    private lateinit var spinnerTask: Spinner
    private lateinit var logAdapter: LogAdapter

    private lateinit var taskAdapter: ArrayAdapter<String>

    private var ignoreTaskCallback = false
    private var ignorePeriodCallback = false
    private var taskSpinnerInitialized = false
    private var periodSpinnerInitialized = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_menu_statistics, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        vm = ViewModelProvider(
            this,
            MenuStatisticsViewModelFactory(requireContext())
        )[MenuStatisticsViewModel::class.java]

        barChart = view.findViewById(R.id.bar_chart_statistics)
        rvLogs = view.findViewById(R.id.rv_times_log_list)
        spinnerPeriod = view.findViewById(R.id.spinner_period)
        spinnerTask = view.findViewById(R.id.spinner_task)

        setupRecycler()
        setupSwipeToDelete()
        setupChartBase()
        setupPeriodSpinner()
        setupTaskSpinner()
        observeUiState()
    }

    private fun setupRecycler() {
        logAdapter = LogAdapter(
            onLogClick = { log ->
                showLogDetails(log)
            }
        )

        rvLogs.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = logAdapter
            setHasFixedSize(false)
            itemAnimator = null
        }
    }

    private fun showLogDetails(log: TimerLog) {
        val sheet = LogDetailsBottomSheet(
            log = log,
            onSaveClicked = { updatedLog ->
                vm.updateLog(updatedLog)
            }
        )

        sheet.show(childFragmentManager, "LogDetailsBottomSheet")
    }

    private fun setupSwipeToDelete() {
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val item = logAdapter.getItemAt(viewHolder.bindingAdapterPosition)
                if (item != null) {
                    vm.deleteLog(item.id)
                } else {
                    logAdapter.notifyItemChanged(viewHolder.bindingAdapterPosition)
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView

                if (dX > 0) {
                    val background = ContextCompat.getDrawable(
                        requireContext(),
                        R.drawable.bg_swipe_delete
                    )
                    background?.setBounds(
                        itemView.left,
                        itemView.top,
                        itemView.left + dX.toInt(),
                        itemView.bottom
                    )
                    background?.draw(c)
                }

                super.onChildDraw(
                    c,
                    recyclerView,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
            }
        }

        ItemTouchHelper(swipeCallback).attachToRecyclerView(rvLogs)
    }

    private fun setupChartBase() {
        barChart.description.isEnabled = false
        barChart.legend.isEnabled = false
        barChart.setFitBars(true)
        barChart.setDrawGridBackground(false)
        barChart.setNoDataText("Немає даних")
        barChart.setScaleEnabled(false)
        barChart.setPinchZoom(false)
        barChart.axisRight.isEnabled = false

        barChart.axisLeft.apply {
            axisMinimum = 0f
            textColor = Color.LTGRAY
            gridColor = Color.DKGRAY
            axisLineColor = Color.LTGRAY
        }

        barChart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            granularity = 1f
            textColor = Color.LTGRAY
            gridColor = Color.DKGRAY
            axisLineColor = Color.LTGRAY
            setDrawGridLines(false)
            labelRotationAngle = -45f
        }
    }

    private fun setupPeriodSpinner() {
        val titles = StatisticsPeriod.entries.map { it.title }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            titles
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPeriod.adapter = adapter

        spinnerPeriod.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                if (ignorePeriodCallback) return

                if (!periodSpinnerInitialized) {
                    periodSpinnerInitialized = true
                    return
                }

                vm.onPeriodSelected(StatisticsPeriod.entries[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun setupTaskSpinner() {
        taskAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            mutableListOf("Усі задачі")
        )
        taskAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTask.adapter = taskAdapter

        spinnerTask.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                if (ignoreTaskCallback) return

                if (!taskSpinnerInitialized) {
                    taskSpinnerInitialized = true
                    return
                }

                val selected = parent?.getItemAtPosition(position)?.toString() ?: "Усі задачі"
                vm.onTaskSelected(selected)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.uiState.collect { state ->
                    syncPeriodSpinner(state.selectedPeriod)
                    syncTaskSpinner(state.availableTasks, state.selectedTask)
                    logAdapter.submitList(state.filteredLogs)
                    renderChart(state.chartPoints, state.selectedPeriod)
                }
            }
        }
    }

    private fun syncPeriodSpinner(selectedPeriod: StatisticsPeriod) {
        val index = StatisticsPeriod.entries.indexOf(selectedPeriod)
        if (spinnerPeriod.selectedItemPosition != index) {
            ignorePeriodCallback = true
            spinnerPeriod.setSelection(index, false)
            ignorePeriodCallback = false
        }
    }

    private fun syncTaskSpinner(tasks: List<String>, selectedTask: String?) {
        val currentItems = (0 until taskAdapter.count).map { taskAdapter.getItem(it) ?: "" }

        if (currentItems != tasks) {
            ignoreTaskCallback = true
            taskAdapter.clear()
            taskAdapter.addAll(tasks)
            taskAdapter.notifyDataSetChanged()
            ignoreTaskCallback = false
        }

        val selectedIndex = if (selectedTask == null) {
            0
        } else {
            tasks.indexOf(selectedTask).takeIf { it >= 0 } ?: 0
        }

        if (spinnerTask.selectedItemPosition != selectedIndex) {
            ignoreTaskCallback = true
            spinnerTask.setSelection(selectedIndex, false)
            ignoreTaskCallback = false
        }
    }

    private fun renderChart(points: List<ChartPoint>, period: StatisticsPeriod) {
        val safePoints = if (points.isEmpty()) {
            listOf(ChartPoint("Немає даних", 0f))
        } else {
            points
        }

        val labels = safePoints.map { it.label }
        val entries = safePoints.mapIndexed { index, point ->
            BarEntry(index.toFloat(), point.value)
        }

        val dataSet = BarDataSet(entries, "Статистика").apply {
            color = Color.rgb(100, 181, 246)
            valueTextColor = Color.WHITE
            valueTextSize = 10f

            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return if (value == 0f) "" else value.toInt().toString()
                }
            }
        }

        val barData = BarData(dataSet).apply {
            barWidth = 0.6f
        }

        barChart.data = barData
        barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        barChart.xAxis.labelCount = labels.size.coerceAtMost(7)
        barChart.xAxis.axisMinimum = -0.5f
        barChart.xAxis.axisMaximum = labels.size - 0.5f
        barChart.axisLeft.axisMinimum = 0f

        when (period) {
            StatisticsPeriod.DAY -> barChart.xAxis.labelRotationAngle = -45f
            StatisticsPeriod.WEEK -> barChart.xAxis.labelRotationAngle = 0f
            StatisticsPeriod.MONTH -> barChart.xAxis.labelRotationAngle = -60f
        }

        barChart.invalidate()
    }
}