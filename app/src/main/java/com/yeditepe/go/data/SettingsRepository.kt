package com.yeditepe.go.data

import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.Language
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getSettingsStream(): Flow<UserSettings>

    suspend fun updateProfile(name: String, avatar: Avatar)

    suspend fun updateVibration(on: Boolean)

    suspend fun updateLanguage(language: Language)

    suspend fun setOnboardingDone()

    suspend fun setLocationAsked()

    suspend fun setGalleryAsked()

    suspend fun resetUserSettings()
}
