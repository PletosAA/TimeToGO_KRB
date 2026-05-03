package com.rk.timetogo.data.mapper

import com.rk.timetogo.data.local.BlockedAppEntity
import com.rk.timetogo.domain.model.BlockedApp

fun BlockedAppEntity.toDomain(): BlockedApp {
    return BlockedApp(
        packageName = packageName,
        appName = appName
    )
}

fun BlockedApp.toEntity(): BlockedAppEntity {
    return BlockedAppEntity(
        packageName = packageName,
        appName = appName
    )
}