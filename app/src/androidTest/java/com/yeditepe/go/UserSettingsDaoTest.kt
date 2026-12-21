package com.yeditepe.go

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yeditepe.go.data.UserSettings
import com.yeditepe.go.data.UserSettingsDao
import com.yeditepe.go.data.YeditepeGoDatabase
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.Language
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class UserSettingsDaoTest {
    private lateinit var userSettingsDao: UserSettingsDao
    private lateinit var yeditepeGoDatabase: YeditepeGoDatabase

    @Before
    fun createDb() {
        val context: Context = ApplicationProvider.getApplicationContext()
        yeditepeGoDatabase = Room.inMemoryDatabaseBuilder(context, YeditepeGoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        userSettingsDao = yeditepeGoDatabase.userSettingsDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        yeditepeGoDatabase.close()
    }

    @Test
    @Throws(Exception::class)
    fun daoGetSettings_emptyDB_returnsNull() = runBlocking {
        assertNull(userSettingsDao.getSettings().first())
    }

    @Test
    @Throws(Exception::class)
    fun daoUpsert_insertsSettingsIntoDB() = runBlocking {
        val settings = UserSettings(
            avatar = Avatar.AVATAR_3,
            vibration = true,
            language = Language.TR,
            name = "Ayşe",
            onboardingDone = true,
            locationAsked = true,
        )
        userSettingsDao.upsert(settings)
        assertEquals(settings, userSettingsDao.getSettings().first())
    }

    @Test
    @Throws(Exception::class)
    fun daoUpsertTwice_updatesTheOnlyRow() = runBlocking {
        userSettingsDao.upsert(UserSettings(avatar = Avatar.AVATAR_3))
        userSettingsDao.upsert(UserSettings(avatar = Avatar.AVATAR_9, language = Language.TR))
        assertEquals(UserSettings(avatar = Avatar.AVATAR_9, language = Language.TR), userSettingsDao.getSettings().first())
    }
}
