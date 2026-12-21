package com.yeditepe.go.fake

import com.yeditepe.go.model.PlantNetResult
import com.yeditepe.go.model.PlantNetSpecies

object FakeDataSource {
    const val bayId = 16
    const val hollyId = 18

    const val userId = "user1"
    const val email = "student@std.yeditepe.edu.tr"

    val discoveredIds = setOf(bayId, hollyId)

    const val bayTagText = "DEFNE\nLAURUS NOBILIS\nAKDENIZ"

    val bayGuess = PlantNetResult(score = 0.83, species = PlantNetSpecies("Laurus nobilis"))
    val unknownGuess = PlantNetResult(score = 0.65, species = PlantNetSpecies("Rosa canina"))
    val weakBayGuess = PlantNetResult(score = 0.05, species = PlantNetSpecies("Laurus nobilis"))

    val photo = byteArrayOf(1, 2, 3)
}
