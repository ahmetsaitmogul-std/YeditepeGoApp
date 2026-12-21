package com.yeditepe.go.fake

import com.yeditepe.go.data.PlantsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakePlantsRepository(discoveredIds: Set<Int> = setOf()) : PlantsRepository {
    private val ids = MutableStateFlow(discoveredIds)

    override fun getDiscoveredIdsStream(): Flow<Set<Int>> = ids

    override suspend fun discoverPlant(plantId: Int): Boolean {
        val isNew = plantId !in ids.value
        ids.update { it + plantId }
        return isNew
    }

    override suspend fun addDiscoveredPlants(plantIds: Set<Int>) {
        ids.update { it + plantIds }
    }

    override suspend fun deleteAllDiscoveredPlants() {
        ids.value = setOf()
    }
}
