package com.yeditepe.go.fake

import com.yeditepe.go.data.LocationRepository
import com.yeditepe.go.data.UserLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull

class FakeLocationRepository(
    var permission: Boolean = true,
    location: UserLocation? = null,
) : LocationRepository {
    val location = MutableStateFlow(location)

    override fun hasPermission(): Boolean = permission

    override fun getLocationStream(): Flow<UserLocation> = location.filterNotNull()
}
