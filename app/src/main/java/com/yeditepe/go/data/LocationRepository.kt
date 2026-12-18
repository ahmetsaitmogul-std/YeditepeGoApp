package com.yeditepe.go.data

import kotlinx.coroutines.flow.Flow

data class UserLocation(val latitude: Double, val longitude: Double)

interface LocationRepository {
    fun hasPermission(): Boolean

    fun getLocationStream(): Flow<UserLocation>
}
