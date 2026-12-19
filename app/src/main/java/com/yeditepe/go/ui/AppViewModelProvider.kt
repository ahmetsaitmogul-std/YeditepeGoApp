package com.yeditepe.go.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.yeditepe.go.YeditepeGoApplication
import com.yeditepe.go.ui.camera.CameraViewModel
import com.yeditepe.go.ui.collection.CollectionViewModel
import com.yeditepe.go.ui.login.LoginViewModel
import com.yeditepe.go.ui.map.MapViewModel
import com.yeditepe.go.ui.onboarding.OnboardingViewModel
import com.yeditepe.go.ui.profile.AchievementsViewModel
import com.yeditepe.go.ui.profile.EditProfileViewModel
import com.yeditepe.go.ui.profile.ProfileViewModel
import com.yeditepe.go.ui.profile.SettingsViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            AppViewModel(
                yeditepeGoApplication().container.settingsRepository,
                yeditepeGoApplication().container.authRepository,
            )
        }
        initializer {
            LoginViewModel(
                yeditepeGoApplication().container.authRepository,
                yeditepeGoApplication().container.syncRepository,
                yeditepeGoApplication().container.settingsRepository,
            )
        }
        initializer {
            OnboardingViewModel(yeditepeGoApplication().container.settingsRepository)
        }
        initializer {
            MapViewModel(
                yeditepeGoApplication().container.plantsRepository,
                yeditepeGoApplication().container.settingsRepository,
                yeditepeGoApplication().container.locationRepository,
            )
        }
        initializer {
            CameraViewModel(
                yeditepeGoApplication().container.plantsRepository,
                yeditepeGoApplication().container.settingsRepository,
                yeditepeGoApplication().container.photoRepository,
                yeditepeGoApplication().container.plantIdentificationRepository,
                yeditepeGoApplication().container.haptics,
            )
        }
        initializer {
            CollectionViewModel(yeditepeGoApplication().container.plantsRepository)
        }
        initializer {
            ProfileViewModel(
                yeditepeGoApplication().container.plantsRepository,
                yeditepeGoApplication().container.settingsRepository,
                yeditepeGoApplication().container.authRepository,
            )
        }
        initializer {
            EditProfileViewModel(yeditepeGoApplication().container.settingsRepository)
        }
        initializer {
            AchievementsViewModel(yeditepeGoApplication().container.plantsRepository)
        }
        initializer {
            SettingsViewModel(
                yeditepeGoApplication().container.settingsRepository,
                yeditepeGoApplication().container.authRepository,
                yeditepeGoApplication().container.syncRepository,
            )
        }
    }
}

fun CreationExtras.yeditepeGoApplication(): YeditepeGoApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as YeditepeGoApplication)
