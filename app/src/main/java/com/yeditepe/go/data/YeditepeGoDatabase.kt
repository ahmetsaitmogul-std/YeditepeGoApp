package com.yeditepe.go.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [DiscoveredPlant::class, UserSettings::class], version = 2, exportSchema = false)
abstract class YeditepeGoDatabase : RoomDatabase() {
    abstract fun discoveredPlantDao(): DiscoveredPlantDao
    abstract fun userSettingsDao(): UserSettingsDao

    companion object {
        @Volatile
        private var Instance: YeditepeGoDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE settings ADD COLUMN name TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE settings ADD COLUMN onboardingDone INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE settings ADD COLUMN locationAsked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE settings ADD COLUMN galleryAsked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE settings SET avatar = 'AVATAR_5'")
            }
        }

        fun getDatabase(context: Context): YeditepeGoDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, YeditepeGoDatabase::class.java, "yeditepe_go.db")
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
