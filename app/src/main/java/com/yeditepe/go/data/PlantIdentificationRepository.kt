package com.yeditepe.go.data

import com.yeditepe.go.model.PlantNetResult
import com.yeditepe.go.network.PlantNetApiService
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException

interface PlantIdentificationRepository {
    val hasApiKey: Boolean

    suspend fun identify(photo: ByteArray): List<PlantNetResult>
}

class NetworkPlantIdentificationRepository(
    private val plantNetApiService: PlantNetApiService,
    private val apiKey: String,
) : PlantIdentificationRepository {
    override val hasApiKey: Boolean
        get() = apiKey.isNotBlank()

    override suspend fun identify(photo: ByteArray): List<PlantNetResult> {
        val organs = "auto".toRequestBody()
        val image = MultipartBody.Part.createFormData(
            "images", "photo.jpg", photo.toRequestBody("image/jpeg".toMediaType())
        )
        return try {
            plantNetApiService.identify(apiKey, organs, image).results
        } catch (e: HttpException) {
            if (e.code() == 404) emptyList() else throw e
        }
    }
}
