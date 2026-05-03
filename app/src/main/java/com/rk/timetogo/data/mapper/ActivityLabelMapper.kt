package com.rk.timetogo.data.mapper

import com.rk.timetogo.data.local.ActivityLabelEntity
import com.rk.timetogo.domain.model.ActivityLabel

fun ActivityLabelEntity.toDomain(): ActivityLabel {
    return ActivityLabel(
        id = id,
        title = title
    )
}

fun ActivityLabel.toEntity(): ActivityLabelEntity {
    return ActivityLabelEntity(
        id = id,
        title = title
    )
}