package com.rk.timetogo.presentation.fragments

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.rk.timetogo.R
import com.rk.timetogo.domain.model.ActivityLabel
import com.rk.timetogo.presentation.adapters.ActivityPickerAdapter

class ActivityPickerBottomSheet(
    private val activities: List<ActivityLabel>,
    private val onActivitySelected: (ActivityLabel) -> Unit,
    private val onAddActivityClicked: (String) -> Unit
) : BottomSheetDialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = BottomSheetDialog(requireContext())
        val view = LayoutInflater.from(requireContext())
            .inflate(R.layout.bottom_sheet_activity_picker, null, false)

        val recyclerView: RecyclerView = view.findViewById(R.id.rv_activities)
        val btnAddActivity: MaterialButton = view.findViewById(R.id.btn_add_activity)

        val adapter = ActivityPickerAdapter(activities) { activity ->
            onActivitySelected(activity)
            dismiss()
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        btnAddActivity.setOnClickListener {
            showAddActivityDialog()
        }

        dialog.setContentView(view)
        return dialog
    }

    private fun showAddActivityDialog() {
        val editText = EditText(requireContext())
        editText.hint = "Введіть назву активності"

        AlertDialog.Builder(requireContext())
            .setTitle("Нова активність")
            .setView(editText)
            .setPositiveButton("Додати") { _, _ ->
                val title = editText.text.toString().trim()
                if (title.isNotEmpty()) {
                    onAddActivityClicked(title)
                    dismiss()
                }
            }
            .setNegativeButton("Скасування", null)
            .show()
    }
}