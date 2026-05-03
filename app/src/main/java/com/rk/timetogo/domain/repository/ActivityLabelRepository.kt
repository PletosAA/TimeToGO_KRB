package com.rk.timetogo.domain.repository

import com.rk.timetogo.domain.model.ActivityLabel
import kotlinx.coroutines.flow.Flow

interface ActivityLabelRepository {

    fun getAllActivityLabels(): Flow<List<ActivityLabel>>

    suspend fun addActivityLabel(title: String): ActivityLabel

    suspend fun updateActivityLabel(label: ActivityLabel)

    suspend fun deleteActivityLabelById(id: Long)

    suspend fun ensureDefaultLabels()
}