package com.yeditepe.go.fake

import android.net.Uri
import com.yeditepe.go.data.PhotoRepository
import com.yeditepe.go.data.UserLocation

class FakePhotoRepository(
    private val tagText: String = "",
    private val location: UserLocation? = null,
) : PhotoRepository {
    override suspend fun readText(photo: Uri): String = tagText

    override suspend fun loadSmallJpeg(photo: Uri): ByteArray = FakeDataSource.photo

    override suspend fun readLocation(photo: Uri): UserLocation? = location
}
