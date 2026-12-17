package com.yeditepe.go.data

import kotlinx.coroutines.flow.Flow

interface PlantsRepository {
    fun getDiscoveredIdsStream(): Flow<Set<Int>>

    suspend fun discoverPlant(plantId: Int): Boolean

    suspend fun addDiscoveredPlants(plantIds: Set<Int>)

    suspend fun deleteAllDiscoveredPlants()
}
