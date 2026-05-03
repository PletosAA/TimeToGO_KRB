package com.rk.timetogo.presentation.statistics

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rk.timetogo.R
import com.rk.timetogo.domain.model.TimerLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class LogDetailsBottomSheet(
    private val log: TimerLog,
    private val onSaveClicked: (TimerLog) -> Unit
) : BottomSheetDialogFragment() {

    private lateinit var tvLogDate: TextView
    private lateinit var tvLogTimeRange: TextView
    private lateinit var etActivityTitle: EditText
    private lateinit var etHours: EditText
    private lateinit var etMinutes: EditText
    private lateinit var etSeconds: EditText
    private lateinit var btnEdit: Button
    private lateinit var btnSave: Button
    private lateinit var btnClose: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.bottom_sheet_log_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvLogDate = view.findViewById(R.id.tv_log_date)
        tvLogTimeRange = view.findViewById(R.id.tv_log_time_range)
        etActivityTitle = view.findViewById(R.id.et_activity_title)
        etHours = view.findViewById(R.id.et_duration_hours)
        etMinutes = view.findViewById(R.id.et_duration_minutes)
        etSeconds = view.findViewById(R.id.et_duration_seconds)
        btnEdit = view.findViewById(R.id.btn_edit_log)
        btnSave = view.findViewById(R.id.btn_save_log)
        btnClose = view.findViewById(R.id.btn_close_log)

        bindLogData()
        setEditMode(false)

        btnEdit.setOnClickListener {
            setEditMode(true)
        }

        btnSave.setOnClickListener {
            saveChanges()
        }

        btnClose.setOnClickListener {
            dismiss()
        }
    }

    private fun bindLogData() {
        val dateFormatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

        tvLogDate.text = "Дата: ${dateFormatter.format(Date(log.startTime))}"
        tvLogTimeRange.text =
            "Час: ${timeFormatter.format(Date(log.startTime))} - ${timeFormatter.format(Date(log.endTime))}"

        etActivityTitle.setText(log.title)

        val hours = TimeUnit.MILLISECONDS.toHours(log.duration)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(log.duration) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(log.duration) % 60

        etHours.setText(hours.toString())
        etMinutes.setText(minutes.toString())
        etSeconds.setText(seconds.toString())
    }

    private fun setEditMode(enabled: Boolean) {
        etActivityTitle.isEnabled = enabled
        etHours.isEnabled = enabled
        etMinutes.isEnabled = enabled
        etSeconds.isEnabled = enabled

        btnEdit.visibility = if (enabled) View.GONE else View.VISIBLE
        btnSave.visibility = if (enabled) View.VISIBLE else View.GONE
    }

    private fun saveChanges() {
        val newTitle = etActivityTitle.text.toString().trim()
            .ifBlank { "Без названия" }

        val hours = etHours.text.toString().toLongOrNull() ?: 0L
        val minutes = etMinutes.text.toString().toLongOrNull() ?: 0L
        val seconds = etSeconds.text.toString().toLongOrNull() ?: 0L

        val newDuration =
            hours * 60L * 60L * 1000L +
                    minutes * 60L * 1000L +
                    seconds * 1000L

        if (newDuration <= 0L) {
            Toast.makeText(
                requireContext(),
                "Длительность должна быть больше 0",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val updatedLog = log.copy(
            title = newTitle,
            duration = newDuration,
            endTime = log.startTime + newDuration
        )

        onSaveClicked(updatedLog)
        dismiss()
    }
}