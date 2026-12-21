package com.yeditepe.go

import com.yeditepe.go.data.NetworkPlantIdentificationRepository
import com.yeditepe.go.fake.FakeDataSource
import com.yeditepe.go.fake.FakePlantNetApiService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException

class NetworkPlantIdentificationRepositoryTest {
    @Test
    fun networkPlantIdentificationRepository_identify_verifyGuessList() = runTest {
        val apiService = FakePlantNetApiService()
        val repository = NetworkPlantIdentificationRepository(apiService, apiKey = "key")

        assertEquals(listOf(FakeDataSource.bayGuess), repository.identify(FakeDataSource.photo))
        assertEquals("key", apiService.usedApiKey)
    }

    @Test
    fun networkPlantIdentificationRepository_noPlantInPhoto_verifyEmptyList() = runTest {
        val repository = NetworkPlantIdentificationRepository(FakePlantNetApiService(responseCode = 404), "key")

        assertTrue(repository.identify(FakeDataSource.photo).isEmpty())
    }

    @Test(expected = HttpException::class)
    fun networkPlantIdentificationRepository_serverError_verifyException() = runTest {
        val repository = NetworkPlantIdentificationRepository(FakePlantNetApiService(responseCode = 500), "key")

        repository.identify(FakeDataSource.photo)
    }

    @Test
    fun networkPlantIdentificationRepository_noApiKey_verifyHasApiKeyFalse() {
        assertFalse(NetworkPlantIdentificationRepository(FakePlantNetApiService(), apiKey = "").hasApiKey)
    }
}
