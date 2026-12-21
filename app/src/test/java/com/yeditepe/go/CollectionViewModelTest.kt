package com.yeditepe.go

import com.yeditepe.go.data.DataSource
import com.yeditepe.go.fake.FakeDataSource
import com.yeditepe.go.fake.FakePlantsRepository
import com.yeditepe.go.rules.TestDispatcherRule
import com.yeditepe.go.ui.collection.CollectionUiState
import com.yeditepe.go.ui.collection.CollectionViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CollectionViewModelTest {
    @get:Rule
    val testDispatcher = TestDispatcherRule()

    private lateinit var viewModel: CollectionViewModel

    @Before
    fun setupViewModel() {
        viewModel = CollectionViewModel(FakePlantsRepository(FakeDataSource.discoveredIds))
    }

    @Test
    fun collectionViewModel_Initialization_DiscoveredPlantsLoaded() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.collectionUiState.collect() }

        assertEquals(
            CollectionUiState(discoveredIds = FakeDataSource.discoveredIds, isLoaded = true),
            viewModel.collectionUiState.value
        )
    }

    @Test
    fun collectionViewModel_AllPlants_InCardNumberOrder() {
        assertEquals(40, viewModel.plants.size)
        assertEquals(DataSource.plants, viewModel.plants)
    }

    @Test
    fun collectionViewModel_LockedCardClicked_NoPopup() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.collectionUiState.collect() }
        val locked = DataSource.plants.first { it.id !in FakeDataSource.discoveredIds }

        viewModel.onCardClick(locked)

        assertNull(viewModel.openedPlant.value)
    }

    @Test
    fun collectionViewModel_DiscoveredCardClicked_PopupOpenedAndClosed() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher()) { viewModel.collectionUiState.collect() }
        val bay = DataSource.plants.first { it.id == FakeDataSource.bayId }

        viewModel.onCardClick(bay)
        assertEquals(bay, viewModel.openedPlant.value)

        viewModel.onPopupDismiss()
        assertNull(viewModel.openedPlant.value)
    }
}
