package com.yeditepe.go.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflinePlantsRepository(private val discoveredPlantDao: DiscoveredPlantDao) : PlantsRepository {
    override fun getDiscoveredIdsStream(): Flow<Set<Int>> =
        discoveredPlantDao.getAllPlantIds().map { ids -> ids.filter { it in DataSource.plantIds }.toSet() }

    override suspend fun discoverPlant(plantId: Int): Boolean =
        discoveredPlantDao.insert(DiscoveredPlant(plantId)) != -1L

    override suspend fun addDiscoveredPlants(plantIds: Set<Int>) =
        discoveredPlantDao.insertAll(plantIds.map { DiscoveredPlant(it) })

    override suspend fun deleteAllDiscoveredPlants() = discoveredPlantDao.deleteAll()
}
