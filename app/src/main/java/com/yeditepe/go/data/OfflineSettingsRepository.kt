package com.yeditepe.go.data

import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.Language
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class OfflineSettingsRepository(private val userSettingsDao: UserSettingsDao) : SettingsRepository {
    override fun getSettingsStream(): Flow<UserSettings> =
        userSettingsDao.getSettings().map { it ?: UserSettings() }

    override suspend fun updateProfile(name: String, avatar: Avatar) =
        update { it.copy(name = name, avatar = avatar) }

    override suspend fun updateVibration(on: Boolean) = update { it.copy(vibration = on) }

    override suspend fun updateLanguage(language: Language) = update { it.copy(language = language) }

    override suspend fun setOnboardingDone() = update { it.copy(onboardingDone = true) }

    override suspend fun setLocationAsked() = update { it.copy(locationAsked = true) }

    override suspend fun setGalleryAsked() = update { it.copy(galleryAsked = true) }

    override suspend fun resetUserSettings() = update {
        UserSettings(
            language = it.language,
            onboardingDone = it.onboardingDone,
            locationAsked = it.locationAsked,
            galleryAsked = it.galleryAsked,
        )
    }

    private suspend fun update(change: (UserSettings) -> UserSettings) {
        userSettingsDao.upsert(change(getSettingsStream().first()))
    }
}
