package com.rk.timetogo.domain.repository

import com.rk.timetogo.domain.model.BlockedApp
import kotlinx.coroutines.flow.Flow

interface BlockedAppRepository {

    fun getAllBlockedApps(): Flow<List<BlockedApp>>

    suspend fun getBlockedPackageNames(): Set<String>

    suspend fun saveBlockedApps(apps: List<BlockedApp>)

    suspend fun clearBlockedApps()
}