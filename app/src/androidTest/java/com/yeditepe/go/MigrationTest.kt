package com.yeditepe.go

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yeditepe.go.data.YeditepeGoDatabase
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.Language
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val dbName = "migration_test.db"

    @Before
    @After
    fun deleteDb() {
        context.deleteDatabase(dbName)
    }

    @Test
    fun migrate1To2_foundPlantsAndLanguageKept() = runBlocking {
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE discovered_plants (plantId INTEGER NOT NULL, discoveredAt INTEGER NOT NULL, PRIMARY KEY(plantId))")
                        db.execSQL("CREATE TABLE settings (id INTEGER NOT NULL, avatar TEXT NOT NULL, vibration INTEGER NOT NULL, language TEXT NOT NULL, PRIMARY KEY(id))")
                        db.execSQL("INSERT INTO discovered_plants VALUES (1, 0), (16, 0)")
                        db.execSQL("INSERT INTO settings VALUES (1, 'FROG', 1, 'TR')")
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )
        helper.writableDatabase.close()

        val database = Room.databaseBuilder(context, YeditepeGoDatabase::class.java, dbName)
            .addMigrations(YeditepeGoDatabase.MIGRATION_1_2)
            .build()
        val settings = database.userSettingsDao().getSettings().first()!!
        val plantIds = database.discoveredPlantDao().getAllPlantIds().first()
        database.close()

        assertEquals(setOf(1, 16), plantIds.toSet())
        assertEquals(Avatar.AVATAR_5, settings.avatar)
        assertEquals(Language.TR, settings.language)
        assertEquals(true, settings.vibration)
        assertEquals("", settings.name)
        assertFalse(settings.onboardingDone)
    }
}
