package com.rk.timetogo.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.rk.timetogo.R
import com.rk.timetogo.domain.model.ActivityLabel

class ActivityPickerAdapter(
    private var items: List<ActivityLabel>,
    private val onItemClick: (ActivityLabel) -> Unit
) : RecyclerView.Adapter<ActivityPickerAdapter.ActivityViewHolder>() {

    inner class ActivityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_activity_title)

        fun bind(item: ActivityLabel) {
            tvTitle.text = item.title
            itemView.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_activity_picker, parent, false)
        return ActivityViewHolder(view)
    }

    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<ActivityLabel>) {
        items = newItems
        notifyDataSetChanged()
    }
}