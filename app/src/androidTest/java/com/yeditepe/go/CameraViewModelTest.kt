package com.yeditepe.go

import android.net.Uri
import com.yeditepe.go.data.PlantIdentificationRepository
import com.yeditepe.go.data.UserSettings
import com.yeditepe.go.ui.camera.PhotoPlace
import com.yeditepe.go.data.DataSource
import com.yeditepe.go.data.UserLocation
import com.yeditepe.go.fake.FakeDataSource
import com.yeditepe.go.fake.FakeHaptics
import com.yeditepe.go.fake.FakePhotoRepository
import com.yeditepe.go.fake.FakePlantIdentificationRepository
import com.yeditepe.go.fake.FakePlantsRepository
import com.yeditepe.go.fake.FakeSettingsRepository
import com.yeditepe.go.model.Level
import com.yeditepe.go.rules.TestDispatcherRule
import com.yeditepe.go.ui.camera.CameraViewModel
import com.yeditepe.go.ui.camera.ScanMode
import com.yeditepe.go.ui.camera.ScanUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CameraViewModelTest {
    @get:Rule
    val testDispatcher = TestDispatcherRule()

    private val haptics = FakeHaptics()
    private val photo: Uri = Uri.parse("content://media/photo/1")
    private val settingsRepository = FakeSettingsRepository()

    private fun cameraViewModel(
        tagText: String = "",
        photoLocation: UserLocation? = null,
        identification: PlantIdentificationRepository = FakePlantIdentificationRepository(),
        vibration: Boolean = false,
        plantsRepository: FakePlantsRepository = FakePlantsRepository(),
    ) = CameraViewModel(
        plantsRepository = plantsRepository,
        settingsRepository = if (vibration) FakeSettingsRepository(UserSettings(vibration = true)) else settingsRepository,
        photoRepository = FakePhotoRepository(tagText, photoLocation),
        plantIdentificationRepository = identification,
        haptics = haptics,
    )

    @Test
    fun cameraViewModel_Initialization_PlantMode() {
        assertEquals(ScanMode.PLANT, cameraViewModel().cameraUiState.value.mode)
    }

    @Test
    fun cameraViewModel_TagRead_NewPlantFoundNotSavedYet() = runTest {
        val plantsRepository = FakePlantsRepository()
        val viewModel = cameraViewModel(tagText = FakeDataSource.bayTagText, vibration = true, plantsRepository = plantsRepository)
        viewModel.onModeChange(ScanMode.TAG)

        viewModel.onImageReady(photo)

        val state = viewModel.scanUiState.value as ScanUiState.Found
        assertEquals(FakeDataSource.bayId, state.plant.id)
        assertTrue(state.isNew)
        assertEquals(1, state.foundCount)
        assertEquals(1, haptics.buzzCount)
        assertTrue(plantsRepository.getDiscoveredIdsStream().first().isEmpty())
    }

    @Test
    fun cameraViewModel_AddToCollection_SavedAndCollectionOpened() = runTest {
        val plantsRepository = FakePlantsRepository()
        val viewModel = cameraViewModel(tagText = FakeDataSource.bayTagText, plantsRepository = plantsRepository)
        viewModel.onModeChange(ScanMode.TAG)
        viewModel.onImageReady(photo)

        viewModel.onAddToCollection()

        assertEquals(ScanUiState.Saved, viewModel.scanUiState.value)
        assertTrue(FakeDataSource.bayId in plantsRepository.getDiscoveredIdsStream().first())
    }

    @Test
    fun cameraViewModel_ThirdPlantAdded_LevelUp() = runTest {
        val plantsRepository = FakePlantsRepository(setOf(9, 10))
        val viewModel = cameraViewModel(tagText = FakeDataSource.bayTagText, plantsRepository = plantsRepository)
        viewModel.onModeChange(ScanMode.TAG)
        viewModel.onImageReady(photo)

        viewModel.onAddToCollection()
        assertEquals(ScanUiState.LevelUp(Level.PLANT_SEEKER), viewModel.scanUiState.value)

        viewModel.onLevelUpContinue()
        assertEquals(ScanUiState.Saved, viewModel.scanUiState.value)
    }

    @Test
    fun cameraViewModel_SameTagTwice_AlreadyFound() {
        val viewModel = cameraViewModel(
            tagText = FakeDataSource.bayTagText,
            plantsRepository = FakePlantsRepository(setOf(FakeDataSource.bayId)),
        )
        viewModel.onModeChange(ScanMode.TAG)

        viewModel.onImageReady(photo)

        assertFalse((viewModel.scanUiState.value as ScanUiState.Found).isNew)
        assertEquals(0, haptics.buzzCount)
    }

    @Test
    fun cameraViewModel_TagWithoutPlantName_NotRecognized() {
        val viewModel = cameraViewModel(tagText = "KEEP OFF THE GRASS")
        viewModel.onModeChange(ScanMode.TAG)

        viewModel.onImageReady(photo)

        assertEquals(
            ScanUiState.NotFound(R.string.not_recognized, R.string.not_recognized_tag),
            viewModel.scanUiState.value
        )
    }

    @Test
    fun cameraViewModel_PlantIdentified_PlantFound() {
        val viewModel = cameraViewModel(
            identification = FakePlantIdentificationRepository(listOf(FakeDataSource.unknownGuess, FakeDataSource.bayGuess))
        )

        viewModel.onImageReady(photo)

        assertEquals(FakeDataSource.bayId, (viewModel.scanUiState.value as ScanUiState.Found).plant.id)
    }

    @Test
    fun cameraViewModel_NoGuess_NotRecognized() {
        val viewModel = cameraViewModel(identification = FakePlantIdentificationRepository(listOf()))

        viewModel.onImageReady(photo)

        assertEquals(
            ScanUiState.NotFound(R.string.not_recognized, R.string.not_recognized_plant),
            viewModel.scanUiState.value
        )
    }

    @Test
    fun cameraViewModel_WeakGuessOnly_PlantNotAvailable() {
        val viewModel = cameraViewModel(
            identification = FakePlantIdentificationRepository(listOf(FakeDataSource.weakBayGuess))
        )

        viewModel.onImageReady(photo)

        val state = viewModel.scanUiState.value as ScanUiState.NotFound
        assertEquals(R.string.plant_not_available, state.title)
        assertEquals(R.string.scan_another, state.button)
    }

    @Test
    fun cameraViewModel_NoInternet_ErrorShown() {
        val viewModel = cameraViewModel(identification = FakePlantIdentificationRepository(noInternet = true))

        viewModel.onImageReady(photo)

        assertEquals(ScanUiState.NotFound(R.string.no_internet, R.string.no_internet_detail), viewModel.scanUiState.value)
    }

    @Test
    fun cameraViewModel_NoApiKey_ErrorShown() {
        val viewModel = cameraViewModel(identification = FakePlantIdentificationRepository(hasApiKey = false))

        viewModel.onImageReady(photo)

        assertEquals(R.string.no_plantnet_key, (viewModel.scanUiState.value as ScanUiState.NotFound).title)
    }

    @Test
    fun cameraViewModel_GalleryFirstTime_CardThenPicker() = runTest {
        val viewModel = cameraViewModel()
        var pickerOpened = 0

        viewModel.onGalleryClick { pickerOpened++ }
        assertTrue(viewModel.cameraUiState.value.showGalleryCard)
        assertEquals(0, pickerOpened)

        viewModel.onGalleryCardAllow { pickerOpened++ }
        assertFalse(viewModel.cameraUiState.value.showGalleryCard)
        assertEquals(1, pickerOpened)

        viewModel.onGalleryClick { pickerOpened++ }
        assertEquals(2, pickerOpened)
        assertTrue(settingsRepository.getSettingsStream().first().galleryAsked)
    }

    private val bay = DataSource.plants.first { it.id == FakeDataSource.bayId }

    @Test
    fun cameraViewModel_GalleryPhotoWithoutLocation_AskedBeforeAdding() = runTest {
        val plantsRepository = FakePlantsRepository()
        val viewModel = cameraViewModel(tagText = FakeDataSource.bayTagText, plantsRepository = plantsRepository)
        viewModel.onModeChange(ScanMode.TAG)
        viewModel.onImageReady(photo, fromGallery = true)

        viewModel.onAddToCollection()

        val state = viewModel.scanUiState.value as ScanUiState.AskToAdd
        assertEquals(PhotoPlace.Unknown, state.found.photoPlace)
        assertTrue(plantsRepository.getDiscoveredIdsStream().first().isEmpty())
    }

    @Test
    fun cameraViewModel_GalleryPhotoFarAway_DistanceShown() {
        val far = UserLocation(bay.spot.latitude + 0.001, bay.spot.longitude)
        val viewModel = cameraViewModel(tagText = FakeDataSource.bayTagText, photoLocation = far)
        viewModel.onModeChange(ScanMode.TAG)
        viewModel.onImageReady(photo, fromGallery = true)

        viewModel.onAddToCollection()

        val place = (viewModel.scanUiState.value as ScanUiState.AskToAdd).found.photoPlace as PhotoPlace.Distance
        assertEquals(111, place.metres)
    }

    @Test
    fun cameraViewModel_AskToAdd_AddAnywaySavesCancelGoesBack() = runTest {
        val plantsRepository = FakePlantsRepository()
        val viewModel = cameraViewModel(tagText = FakeDataSource.bayTagText, plantsRepository = plantsRepository)
        viewModel.onModeChange(ScanMode.TAG)
        viewModel.onImageReady(photo, fromGallery = true)

        viewModel.onAddToCollection()
        viewModel.onAskToAddCancel()
        assertTrue(viewModel.scanUiState.value is ScanUiState.Found)

        viewModel.onAddToCollection()
        viewModel.onAddAnyway()
        assertEquals(ScanUiState.Saved, viewModel.scanUiState.value)
        assertTrue(FakeDataSource.bayId in plantsRepository.getDiscoveredIdsStream().first())
    }

    @Test
    fun cameraViewModel_CameraPhoto_NoQuestion() {
        val viewModel = cameraViewModel(tagText = FakeDataSource.bayTagText)
        viewModel.onModeChange(ScanMode.TAG)
        viewModel.onImageReady(photo)

        viewModel.onAddToCollection()

        assertEquals(ScanUiState.Saved, viewModel.scanUiState.value)
    }
}
