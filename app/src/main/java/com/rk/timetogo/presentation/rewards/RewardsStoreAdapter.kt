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
import com.rk.timetogo.domain.model.Reward

class RewardsStoreAdapter(
    private val onBuyClicked: (Reward) -> Unit
) : ListAdapter<Reward, RewardsStoreAdapter.RewardViewHolder>(DiffCallback()) {

    fun getItemAt(position: Int): Reward? = currentList.getOrNull(position)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RewardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reward_store, parent, false)
        return RewardViewHolder(view)
    }

    override fun onBindViewHolder(holder: RewardViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RewardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_reward_item_title)
        private val tvPrice: TextView = itemView.findViewById(R.id.tv_reward_item_price)
        private val btnBuy: MaterialButton = itemView.findViewById(R.id.btn_reward_buy)

        fun bind(item: Reward) {
            tvTitle.text = item.title
            tvPrice.text = "Ціна: ${item.priceMinutes} хв"
            btnBuy.setOnClickListener { onBuyClicked(item) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Reward>() {
        override fun areItemsTheSame(oldItem: Reward, newItem: Reward): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Reward, newItem: Reward): Boolean {
            return oldItem == newItem
        }
    }
}