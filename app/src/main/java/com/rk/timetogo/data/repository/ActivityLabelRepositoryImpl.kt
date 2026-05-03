package com.rk.timetogo.data.repository

import com.rk.timetogo.data.local.ActivityLabelDao
import com.rk.timetogo.data.local.ActivityLabelEntity
import com.rk.timetogo.data.mapper.toDomain
import com.rk.timetogo.data.mapper.toEntity
import com.rk.timetogo.domain.model.ActivityLabel
import com.rk.timetogo.domain.repository.ActivityLabelRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ActivityLabelRepositoryImpl(
    private val activityLabelDao: ActivityLabelDao
) : ActivityLabelRepository {

    override fun getAllActivityLabels(): Flow<List<ActivityLabel>> {
        return activityLabelDao.getAllActivityLabels().map { list ->
            list.map { entity -> entity.toDomain() }
        }
    }

    override suspend fun addActivityLabel(title: String): ActivityLabel {
        val cleanTitle = title.trim()

        val id = activityLabelDao.insertActivityLabel(
            ActivityLabelEntity(
                title = cleanTitle
            )
        )

        return ActivityLabel(
            id = id,
            title = cleanTitle
        )
    }

    override suspend fun updateActivityLabel(label: ActivityLabel) {
        activityLabelDao.updateActivityLabel(label.toEntity())
    }

    override suspend fun deleteActivityLabelById(id: Long) {
        activityLabelDao.deleteActivityLabelById(id)
    }

    override suspend fun ensureDefaultLabels() {
        val count = activityLabelDao.getActivityLabelsCount()

        if (count > 0) return

        val defaults = listOf(
            "Заняття спортом",
            "Читання",
            "Програмування"
        )

        defaults.forEach { title ->
            activityLabelDao.insertActivityLabel(
                ActivityLabelEntity(title = title)
            )
        }
    }
}