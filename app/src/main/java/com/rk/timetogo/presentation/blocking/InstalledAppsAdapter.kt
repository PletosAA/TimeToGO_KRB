package com.rk.timetogo.presentation.blocking

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.rk.timetogo.R
import com.rk.timetogo.presentation.model.InstalledApp

class InstalledAppsAdapter(
    private val items: MutableList<InstalledApp>
) : RecyclerView.Adapter<InstalledAppsAdapter.AppViewHolder>() {

    inner class AppViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivAppIcon: ImageView = itemView.findViewById(R.id.iv_app_icon)
        private val tvAppName: TextView = itemView.findViewById(R.id.tv_app_name)
        private val tvPackageName: TextView = itemView.findViewById(R.id.tv_package_name)
        private val cbBlocked: CheckBox = itemView.findViewById(R.id.cb_blocked)

        fun bind(item: InstalledApp) {
            ivAppIcon.setImageDrawable(item.icon)
            tvAppName.text = item.appName
            tvPackageName.text = item.packageName

            cbBlocked.setOnCheckedChangeListener(null)
            cbBlocked.isChecked = item.isSelected

            cbBlocked.setOnCheckedChangeListener { _, checked ->
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    items[position] = items[position].copy(isSelected = checked)
                }
            }

            itemView.setOnClickListener {
                cbBlocked.isChecked = !cbBlocked.isChecked
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_installed_app, parent, false)
        return AppViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun getSelectedApps(): List<InstalledApp> = items.filter { it.isSelected }

    fun applySelectedPackages(selectedPackages: Set<String>) {
        for (index in items.indices) {
            val item = items[index]
            items[index] = item.copy(isSelected = selectedPackages.contains(item.packageName))
        }
        notifyDataSetChanged()
    }
}