package com.yeditepe.go.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException

interface PhotoRepository {
    suspend fun readText(photo: Uri): String

    suspend fun loadSmallJpeg(photo: Uri): ByteArray

    suspend fun readLocation(photo: Uri): UserLocation?
}

class DevicePhotoRepository(private val context: Context) : PhotoRepository {
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    override suspend fun readText(photo: Uri): String {
        val image = InputImage.fromFilePath(context, photo)
        return recognizer.process(image).await().text
    }

    override suspend fun loadSmallJpeg(photo: Uri): ByteArray = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(photo).use { BitmapFactory.decodeStream(it, null, bounds) }

        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1280) sample *= 2

        val bitmap = resolver.openInputStream(photo).use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: throw IOException("Could not read the image")

        ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            out.toByteArray()
        }
    }

    override suspend fun readLocation(photo: Uri): UserLocation? = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(photo)?.use { stream ->
                val latLong = FloatArray(2)
                val hasGps = ExifInterface(stream).getLatLong(latLong)
                if (hasGps && (latLong[0] != 0f || latLong[1] != 0f)) {
                    UserLocation(latLong[0].toDouble(), latLong[1].toDouble())
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}
