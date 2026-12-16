package com.yeditepe.go.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class CampusPlant(
    val id: Int,
    val latinName: String,
    val turkishName: String,
    @StringRes val name: Int,
    @StringRes val description: Int,
    val traits: List<PlantTrait>,
    val spot: PlantSpot,
    @DrawableRes val drawing: Int,
    val cardColor: CardColor = CardColor.forTraits(traits),
)

data class PlantSpot(
    val latitude: Double,
    val longitude: Double,
    val x: Float,
    val y: Float,
)
