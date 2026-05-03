package com.rk.timetogo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activity_labels")
data class ActivityLabelEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String
)