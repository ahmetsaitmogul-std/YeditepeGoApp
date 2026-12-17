package com.yeditepe.go.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface UserSettingsDao {
    @Upsert
    suspend fun upsert(settings: UserSettings)

    @Query("SELECT * FROM settings WHERE id = 1")
    fun getSettings(): Flow<UserSettings?>
}
