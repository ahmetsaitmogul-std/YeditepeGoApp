package com.yeditepe.go.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DiscoveredPlantDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(plant: DiscoveredPlant): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(plants: List<DiscoveredPlant>)

    @Query("DELETE FROM discovered_plants")
    suspend fun deleteAll()

    @Query("SELECT plantId FROM discovered_plants")
    fun getAllPlantIds(): Flow<List<Int>>
}
