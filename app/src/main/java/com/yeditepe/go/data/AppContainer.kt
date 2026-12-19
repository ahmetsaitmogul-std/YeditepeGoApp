package com.yeditepe.go.data

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.yeditepe.go.BuildConfig
import com.yeditepe.go.network.PlantNetApiService
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface AppContainer {
    val plantsRepository: PlantsRepository
    val settingsRepository: SettingsRepository
    val authRepository: AuthRepository
    val syncRepository: SyncRepository
    val photoRepository: PhotoRepository
    val plantIdentificationRepository: PlantIdentificationRepository
    val locationRepository: LocationRepository
    val haptics: Haptics
}

class AppDataContainer(private val context: Context) : AppContainer {
    private val baseUrl = "https://my-api.plantnet.org/"

    private val retrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
        .client(OkHttpClient.Builder().callTimeout(40, TimeUnit.SECONDS).build())
        .baseUrl(baseUrl)
        .build()

    private val retrofitService: PlantNetApiService by lazy {
        retrofit.create(PlantNetApiService::class.java)
    }

    override val plantsRepository: PlantsRepository by lazy {
        OfflinePlantsRepository(YeditepeGoDatabase.getDatabase(context).discoveredPlantDao())
    }

    override val settingsRepository: SettingsRepository by lazy {
        OfflineSettingsRepository(YeditepeGoDatabase.getDatabase(context).userSettingsDao())
    }

    override val authRepository: AuthRepository by lazy {
        FirebaseAuthRepository(FirebaseAuth.getInstance())
    }

    override val syncRepository: SyncRepository by lazy {
        FirestoreSyncRepository(plantsRepository, settingsRepository, FirebaseFirestore.getInstance())
    }

    override val photoRepository: PhotoRepository by lazy {
        DevicePhotoRepository(context)
    }

    override val plantIdentificationRepository: PlantIdentificationRepository by lazy {
        NetworkPlantIdentificationRepository(retrofitService, BuildConfig.PLANTNET_API_KEY)
    }

    override val locationRepository: LocationRepository by lazy {
        DeviceLocationRepository(context)
    }

    override val haptics: Haptics by lazy { PhoneHaptics(context) }
}
