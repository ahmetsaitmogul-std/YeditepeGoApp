package com.yeditepe.go.fake

import com.yeditepe.go.data.SettingsRepository
import com.yeditepe.go.data.UserSettings
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.Language
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeSettingsRepository(settings: UserSettings = UserSettings()) : SettingsRepository {
    private val settings = MutableStateFlow(settings)

    override fun getSettingsStream(): Flow<UserSettings> = settings

    override suspend fun updateProfile(name: String, avatar: Avatar) =
        settings.update { it.copy(name = name, avatar = avatar) }

    override suspend fun updateVibration(on: Boolean) = settings.update { it.copy(vibration = on) }

    override suspend fun updateLanguage(language: Language) = settings.update { it.copy(language = language) }

    override suspend fun setOnboardingDone() = settings.update { it.copy(onboardingDone = true) }

    override suspend fun setLocationAsked() = settings.update { it.copy(locationAsked = true) }

    override suspend fun setGalleryAsked() = settings.update { it.copy(galleryAsked = true) }

    override suspend fun resetUserSettings() = settings.update {
        UserSettings(
            language = it.language,
            onboardingDone = it.onboardingDone,
            locationAsked = it.locationAsked,
            galleryAsked = it.galleryAsked,
        )
    }
}
