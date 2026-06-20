package com.example.data

import kotlinx.coroutines.flow.Flow

class SpaceRepository(private val dao: VirtualSpaceDao) {
    val allClonedApps: Flow<List<ClonedApp>> = dao.getAllClonedApps()

    suspend fun getClonedAppById(id: Int): ClonedApp? = dao.getClonedAppById(id)

    suspend fun insertClonedApp(app: ClonedApp): Long = dao.insertClonedApp(app)

    suspend fun deleteClonedApp(app: ClonedApp) = dao.deleteClonedApp(app)

    suspend fun deleteClonedAppById(id: Int) = dao.deleteClonedAppById(id)

    suspend fun getConfig(key: String): String? = dao.getConfig(key)?.configValue

    suspend fun saveConfig(key: String, value: String) {
        dao.saveConfig(SpaceConfig(configKey = key, configValue = value))
    }
}
