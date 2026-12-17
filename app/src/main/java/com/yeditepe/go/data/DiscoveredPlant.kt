package com.yeditepe.go.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "discovered_plants")
data class DiscoveredPlant(
    @PrimaryKey
    val plantId: Int,
    val discoveredAt: Long = System.currentTimeMillis(),
)
