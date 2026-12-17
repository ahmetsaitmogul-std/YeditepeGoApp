package com.yeditepe.go.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.yeditepe.go.model.Avatar
import com.yeditepe.go.model.Language

@Entity(tableName = "settings")
data class UserSettings(
    @PrimaryKey
    val id: Int = 1,
    val avatar: Avatar = Avatar.AVATAR_5,
    val vibration: Boolean = false,
    val language: Language = Language.EN,
    @ColumnInfo(defaultValue = "")
    val name: String = "",
    @ColumnInfo(defaultValue = "0")
    val onboardingDone: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val locationAsked: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val galleryAsked: Boolean = false,
)
