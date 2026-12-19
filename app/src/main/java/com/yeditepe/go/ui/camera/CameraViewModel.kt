package com.yeditepe.go.ui.camera

import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.common.MlKitException
import com.yeditepe.go.R
import com.yeditepe.go.data.Haptics
import com.yeditepe.go.data.PhotoRepository
import com.yeditepe.go.data.PlantIdentificationRepository
import com.yeditepe.go.data.PlantMatcher
import com.yeditepe.go.data.PlantsRepository
import com.yeditepe.go.data.SettingsRepository
import com.yeditepe.go.model.CampusMap
import com.yeditepe.go.model.CampusPlant
import com.yeditepe.go.model.Level
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import kotlin.math.roundToInt

enum class ScanMode { PLANT, TAG }

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data class Working(@StringRes val message: Int) : ScanUiState

    data class Found(
        val plant: CampusPlant,
        val isNew: Boolean,
        val foundCount: Int,
        val photoPlace: PhotoPlace? = null,
    ) : ScanUiState

    data class AskToAdd(val found: Found) : ScanUiState

    data class LevelUp(val level: Level) : ScanUiState

    data object Saved : ScanUiState

    data class NotFound(
        @StringRes val title: Int,
        @StringRes val detail: Int,
        val detailArg: String = "",
        @StringRes val button: Int = R.string.try_again,
    ) : ScanUiState
}

sealed interface PhotoPlace {
    data object Unknown : PhotoPlace

    data class Distance(val metres: Int) : PhotoPlace
}

data class CameraUiState(
    val mode: ScanMode = ScanMode.PLANT,
    val showGalleryCard: Boolean = false,
)

class CameraViewModel(
    private val plantsRepository: PlantsRepository,
    private val settingsRepository: SettingsRepository,
    private val photoRepository: PhotoRepository,
    private val plantIdentificationRepository: PlantIdentificationRepository,
    private val haptics: Haptics,
) : ViewModel() {
    private val _cameraUiState = MutableStateFlow(CameraUiState())
    val cameraUiState: StateFlow<CameraUiState> = _cameraUiState.asStateFlow()

    private val _scanUiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanUiState: StateFlow<ScanUiState> = _scanUiState.asStateFlow()

    fun onModeChange(newMode: ScanMode) {
        _cameraUiState.update { it.copy(mode = newMode) }
    }

    fun onGalleryClick(openPicker: () -> Unit) {
        viewModelScope.launch {
            if (settingsRepository.getSettingsStream().first().galleryAsked) {
                openPicker()
            } else {
                _cameraUiState.update { it.copy(showGalleryCard = true) }
            }
        }
    }

    fun onGalleryCardAllow(openPicker: () -> Unit) {
        _cameraUiState.update { it.copy(showGalleryCard = false) }
        viewModelScope.launch { settingsRepository.setGalleryAsked() }
        openPicker()
    }

    fun onGalleryCardDismiss() {
        _cameraUiState.update { it.copy(showGalleryCard = false) }
    }

    fun onImageReady(imageUri: Uri, fromGallery: Boolean = false) {
        if (_scanUiState.value is ScanUiState.Working) return
        viewModelScope.launch {
            _scanUiState.value = try {
                val result = when (_cameraUiState.value.mode) {
                    ScanMode.PLANT -> identifyPlant(imageUri)
                    ScanMode.TAG -> scanTag(imageUri)
                }
                if (fromGallery && result is ScanUiState.Found) {
                    result.copy(photoPlace = photoPlace(imageUri, result.plant))
                } else {
                    result
                }
            } catch (e: IOException) {
                ScanUiState.NotFound(R.string.no_internet, R.string.no_internet_detail)
            } catch (e: HttpException) {
                ScanUiState.NotFound(R.string.something_went_wrong, R.string.try_again_detail)
            } catch (e: MlKitException) {
                ScanUiState.NotFound(R.string.something_went_wrong, R.string.try_again_detail)
            }
        }
    }

    fun onResultDismiss() {
        _scanUiState.value = ScanUiState.Idle
    }

    fun onCaptureError() {
        _scanUiState.value = ScanUiState.NotFound(R.string.camera_error, R.string.photo_failed)
    }

    fun onAddToCollection() {
        val state = _scanUiState.value as? ScanUiState.Found ?: return
        if (state.isNew && state.photoPlace != null) {
            _scanUiState.value = ScanUiState.AskToAdd(state)
        } else {
            save(state)
        }
    }

    fun onAddAnyway() {
        val state = _scanUiState.value as? ScanUiState.AskToAdd ?: return
        save(state.found)
    }

    fun onAskToAddCancel() {
        val state = _scanUiState.value as? ScanUiState.AskToAdd ?: return
        _scanUiState.value = state.found
    }

    private fun save(state: ScanUiState.Found) {
        viewModelScope.launch {
            val before = plantsRepository.getDiscoveredIdsStream().first().size
            plantsRepository.discoverPlant(state.plant.id)
            val after = plantsRepository.getDiscoveredIdsStream().first().size
            val newLevel = Level.forPlants(after)
            _scanUiState.value = if (newLevel != Level.forPlants(before)) {
                ScanUiState.LevelUp(newLevel)
            } else {
                ScanUiState.Saved
            }
        }
    }

    fun onLevelUpContinue() {
        _scanUiState.value = ScanUiState.Saved
    }

    private suspend fun scanTag(imageUri: Uri): ScanUiState {
        _scanUiState.value = ScanUiState.Working(R.string.reading_tag)
        val text = photoRepository.readText(imageUri)
        val plant = PlantMatcher.findInTagText(text)
        return if (plant != null) {
            found(plant)
        } else {
            ScanUiState.NotFound(R.string.not_recognized, R.string.not_recognized_tag)
        }
    }

    private suspend fun identifyPlant(imageUri: Uri): ScanUiState {
        if (!plantIdentificationRepository.hasApiKey) {
            return ScanUiState.NotFound(R.string.no_plantnet_key, R.string.no_plantnet_key_detail)
        }
        _scanUiState.value = ScanUiState.Working(R.string.identifying)
        val photo = photoRepository.loadSmallJpeg(imageUri)
        val guesses = plantIdentificationRepository.identify(photo)
        if (guesses.isEmpty()) return ScanUiState.NotFound(R.string.not_recognized, R.string.not_recognized_plant)

        for (guess in guesses) {
            val plant = PlantMatcher.findByScientificName(guess.species.scientificNameWithoutAuthor)
            if (plant != null && guess.score >= MIN_SCORE) {
                return found(plant)
            }
        }
        return ScanUiState.NotFound(
            title = R.string.plant_not_available,
            detail = R.string.plant_not_available_text,
            button = R.string.scan_another,
        )
    }

    private suspend fun photoPlace(imageUri: Uri, plant: CampusPlant): PhotoPlace {
        val location = photoRepository.readLocation(imageUri) ?: return PhotoPlace.Unknown
        val metres = CampusMap.distance(location.latitude, location.longitude, plant.spot.latitude, plant.spot.longitude)
        return PhotoPlace.Distance(metres.roundToInt())
    }

    private suspend fun found(plant: CampusPlant): ScanUiState.Found {
        val discoveredIds = plantsRepository.getDiscoveredIdsStream().first()
        val isNew = plant.id !in discoveredIds
        if (settingsRepository.getSettingsStream().first().vibration) haptics.buzz()
        return ScanUiState.Found(
            plant = plant,
            isNew = isNew,
            foundCount = discoveredIds.size + if (isNew) 1 else 0,
        )
    }

    companion object {
        private const val MIN_SCORE = 0.15
    }
}
