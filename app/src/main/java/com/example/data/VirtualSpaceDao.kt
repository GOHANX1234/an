package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VirtualSpaceDao {
    @Query("SELECT * FROM cloned_apps ORDER BY createdTimestamp DESC")
    fun getAllClonedApps(): Flow<List<ClonedApp>>

    @Query("SELECT * FROM cloned_apps WHERE id = :id")
    suspend fun getClonedAppById(id: Int): ClonedApp?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClonedApp(app: ClonedApp): Long

    @Delete
    suspend fun deleteClonedApp(app: ClonedApp)

    @Query("DELETE FROM cloned_apps WHERE id = :id")
    suspend fun deleteClonedAppById(id: Int)

    @Query("SELECT * FROM space_config WHERE configKey = :key")
    suspend fun getConfig(key: String): SpaceConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveConfig(config: SpaceConfig)
}
