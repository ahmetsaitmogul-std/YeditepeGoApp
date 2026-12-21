package com.yeditepe.go.fake

import com.yeditepe.go.data.PlantIdentificationRepository
import com.yeditepe.go.model.PlantNetResult
import java.io.IOException

class FakePlantIdentificationRepository(
    private val guesses: List<PlantNetResult> = listOf(),
    override val hasApiKey: Boolean = true,
    private val noInternet: Boolean = false,
) : PlantIdentificationRepository {
    override suspend fun identify(photo: ByteArray): List<PlantNetResult> {
        if (noInternet) throw IOException()
        return guesses
    }
}
