package com.yeditepe.go.model

enum class CardColor {
    PINK, GREEN, BLUE;

    companion object {
        fun forTraits(traits: List<PlantTrait>): CardColor = when {
            PlantTrait.EVERGREEN in traits -> GREEN
            PlantTrait.AUTUMN_COLOUR in traits || PlantTrait.FRAGRANT in traits -> PINK
            else -> BLUE
        }
    }
}
