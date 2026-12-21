package com.yeditepe.go.fake

import com.yeditepe.go.model.PlantNetResponse
import com.yeditepe.go.network.PlantNetApiService
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

class FakePlantNetApiService(private val responseCode: Int = 200) : PlantNetApiService {
    var usedApiKey: String? = null
        private set

    override suspend fun identify(
        apiKey: String,
        organs: RequestBody,
        image: MultipartBody.Part,
        results: Int,
        language: String,
    ): PlantNetResponse {
        usedApiKey = apiKey
        if (responseCode != 200) {
            throw HttpException(Response.error<PlantNetResponse>(responseCode, "".toResponseBody()))
        }
        return PlantNetResponse(results = listOf(FakeDataSource.bayGuess))
    }
}
