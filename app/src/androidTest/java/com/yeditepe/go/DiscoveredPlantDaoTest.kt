package com.yeditepe.go

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yeditepe.go.data.DiscoveredPlant
import com.yeditepe.go.data.DiscoveredPlantDao
import com.yeditepe.go.data.YeditepeGoDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class DiscoveredPlantDaoTest {
    private lateinit var discoveredPlantDao: DiscoveredPlantDao
    private lateinit var yeditepeGoDatabase: YeditepeGoDatabase
    private val plant1 = DiscoveredPlant(plantId = 1, discoveredAt = 100L)
    private val plant2 = DiscoveredPlant(plantId = 2, discoveredAt = 200L)

    @Before
    fun createDb() {
        val context: Context = ApplicationProvider.getApplicationContext()
        yeditepeGoDatabase = Room.inMemoryDatabaseBuilder(context, YeditepeGoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        discoveredPlantDao = yeditepeGoDatabase.discoveredPlantDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        yeditepeGoDatabase.close()
    }

    @Test
    @Throws(Exception::class)
    fun daoInsert_insertsPlantIntoDB() = runBlocking {
        addOnePlantToDb()
        val allIds = discoveredPlantDao.getAllPlantIds().first()
        assertEquals(listOf(1), allIds)
    }

    @Test
    @Throws(Exception::class)
    fun daoInsertSamePlantTwice_secondInsertIgnored() = runBlocking {
        val firstRow = discoveredPlantDao.insert(plant1)
        val secondRow = discoveredPlantDao.insert(plant1.copy(discoveredAt = 999L))
        assertTrue(firstRow > 0)
        assertEquals(-1L, secondRow)
        assertEquals(listOf(1), discoveredPlantDao.getAllPlantIds().first())
    }

    @Test
    @Throws(Exception::class)
    fun daoInsertAll_insertsAllPlantsIntoDB() = runBlocking {
        addOnePlantToDb()
        discoveredPlantDao.insertAll(listOf(plant1, plant2))
        val allIds = discoveredPlantDao.getAllPlantIds().first()
        assertEquals(setOf(1, 2), allIds.toSet())
    }

    @Test
    @Throws(Exception::class)
    fun daoDeleteAll_deletesAllPlantsFromDB() = runBlocking {
        addTwoPlantsToDb()
        discoveredPlantDao.deleteAll()
        val allIds = discoveredPlantDao.getAllPlantIds().first()
        assertTrue(allIds.isEmpty())
    }

    private suspend fun addOnePlantToDb() {
        discoveredPlantDao.insert(plant1)
    }

    private suspend fun addTwoPlantsToDb() {
        discoveredPlantDao.insert(plant1)
        discoveredPlantDao.insert(plant2)
    }
}
