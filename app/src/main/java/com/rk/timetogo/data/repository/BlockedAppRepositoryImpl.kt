package com.rk.timetogo.data.repository

import com.rk.timetogo.data.local.BlockedAppDao
import com.rk.timetogo.data.mapper.toDomain
import com.rk.timetogo.data.mapper.toEntity
import com.rk.timetogo.domain.model.BlockedApp
import com.rk.timetogo.domain.repository.BlockedAppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BlockedAppRepositoryImpl(
    private val blockedAppDao: BlockedAppDao
) : BlockedAppRepository {

    override fun getAllBlockedApps(): Flow<List<BlockedApp>> {
        return blockedAppDao.getAllBlockedApps().map { list ->
            list.map { entity ->
                entity.toDomain()
            }
        }
    }

    override suspend fun getBlockedPackageNames(): Set<String> {
        return blockedAppDao.getAllBlockedPackageNames().toSet()
    }

    override suspend fun saveBlockedApps(apps: List<BlockedApp>) {
        blockedAppDao.clearAll()

        apps.forEach { app ->
            blockedAppDao.insertBlockedApp(app.toEntity())
        }
    }

    override suspend fun clearBlockedApps() {
        blockedAppDao.clearAll()
    }
}