package com.yeditepe.go.model

import kotlinx.serialization.Serializable

@Serializable
data class PlantNetResponse(
    val results: List<PlantNetResult> = emptyList(),
)

@Serializable
data class PlantNetResult(
    val score: Double,
    val species: PlantNetSpecies,
)

@Serializable
data class PlantNetSpecies(
    val scientificNameWithoutAuthor: String,
)
