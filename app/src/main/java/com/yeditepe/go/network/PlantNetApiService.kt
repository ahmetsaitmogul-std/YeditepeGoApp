package com.yeditepe.go.network

import com.yeditepe.go.model.PlantNetResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface PlantNetApiService {
    @Multipart
    @POST("v2/identify/all")
    suspend fun identify(
        @Query("api-key") apiKey: String,
        @Part("organs") organs: RequestBody,
        @Part image: MultipartBody.Part,
        @Query("nb-results") results: Int = 5,
        @Query("lang") language: String = "en",
    ): PlantNetResponse
}
