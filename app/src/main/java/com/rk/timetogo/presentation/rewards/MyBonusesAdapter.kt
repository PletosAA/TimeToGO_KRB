package com.rk.timetogo.presentation.rewards

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.rk.timetogo.R
import com.rk.timetogo.domain.model.OwnedReward

class MyBonusesAdapter(
    private val onUseClicked: (OwnedReward) -> Unit
) : ListAdapter<OwnedReward, MyBonusesAdapter.BonusViewHolder>(DiffCallback()) {

    fun getItemAt(position: Int): OwnedReward? = currentList.getOrNull(position)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BonusViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_owned_bonus, parent, false)
        return BonusViewHolder(view)
    }

    override fun onBindViewHolder(holder: BonusViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BonusViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_bonus_item_title)
        private val tvPrice: TextView = itemView.findViewById(R.id.tv_bonus_item_price)
        private val btnUse: MaterialButton = itemView.findViewById(R.id.btn_bonus_use)

        fun bind(item: OwnedReward) {
            tvTitle.text = item.title
            tvPrice.text = "Куплено за: ${item.priceMinutes} хв"
            btnUse.setOnClickListener { onUseClicked(item) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<OwnedReward>() {
        override fun areItemsTheSame(oldItem: OwnedReward, newItem: OwnedReward): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: OwnedReward, newItem: OwnedReward): Boolean {
            return oldItem == newItem
        }
    }
}