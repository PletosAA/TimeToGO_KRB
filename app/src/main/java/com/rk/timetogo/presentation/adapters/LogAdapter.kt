package com.rk.timetogo.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.rk.timetogo.R
import com.rk.timetogo.domain.model.TimerLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class LogAdapter(
    private val onLogClick: ((TimerLog) -> Unit)? = null
) : ListAdapter<TimerLog, LogAdapter.LogViewHolder>(DiffCallback()) {

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long {
        return getItem(position).id
    }

    fun getItemAt(position: Int): TimerLog? {
        return currentList.getOrNull(position)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_time_log, parent, false)
        return LogViewHolder(view)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(getItem(position), onLogClick)
    }

    class LogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvLogTitle: TextView = itemView.findViewById(R.id.tv_log_title)
        private val tvLogDate: TextView = itemView.findViewById(R.id.tv_log_date)
        private val tvLogTimeRange: TextView = itemView.findViewById(R.id.tv_log_time_range)
        private val tvLogDuration: TextView = itemView.findViewById(R.id.tv_log_duration)

        fun bind(
            item: TimerLog,
            onLogClick: ((TimerLog) -> Unit)?
        ) {
            tvLogTitle.text = item.title
            tvLogDate.text = formatDate(item.startTime)
            tvLogTimeRange.text = buildTimeRange(item.startTime, item.endTime)
            tvLogDuration.text = formatDuration(item.duration)

            itemView.setOnClickListener {
                onLogClick?.invoke(item)
            }
        }

        private fun formatDate(timeMillis: Long): String {
            val format = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            return format.format(Date(timeMillis))
        }

        private fun buildTimeRange(startMillis: Long, endMillis: Long): String {
            val format = SimpleDateFormat("HH:mm", Locale.getDefault())
            return "${format.format(Date(startMillis))} - ${format.format(Date(endMillis))}"
        }

        private fun formatDuration(durationMillis: Long): String {
            val hours = TimeUnit.MILLISECONDS.toHours(durationMillis)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMillis) % 60
            val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMillis) % 60

            return when {
                hours > 0 -> String.format("%d ч %02d м %02d с", hours, minutes, seconds)
                minutes > 0 -> String.format("%d м %02d с", minutes, seconds)
                else -> String.format("%d с", seconds)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<TimerLog>() {
        override fun areItemsTheSame(oldItem: TimerLog, newItem: TimerLog): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TimerLog, newItem: TimerLog): Boolean {
            return oldItem == newItem
        }
    }
}