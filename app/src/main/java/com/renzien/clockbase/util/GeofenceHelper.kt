package com.renzien.clockbase.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.location.Geocoder
import android.location.Location
import android.media.ExifInterface
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class LocationCheckResult(
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val distanceMeters: Double,
    val isWithinRadius: Boolean,
    val isMockLocation: Boolean
)

object GeofenceHelper {
    private const val EARTH_RADIUS_METERS = 6371000.0

    fun distanceMeters(
        lat1: Double,
        lng1: Double,
        lat2: Double,
        lng2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_METERS * c
    }

    @Suppress("DEPRECATION")
    fun isMockLocation(location: Location): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            location.isMock
        } else {
            location.isFromMockProvider
        }
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    @SuppressLint("MissingPermission")
    suspend fun checkCurrentLocation(
        context: Context,
        officeLat: Double,
        officeLng: Double,
        maxRadiusMeters: Double
    ): Result<LocationCheckResult> = runCatching {
        if (!hasLocationPermission(context)) {
            error("Izin lokasi belum diaktifkan. Aktifkan izin lokasi untuk melanjutkan.")
        }

        val client = LocationServices.getFusedLocationProviderClient(context)
        val tokenSource = CancellationTokenSource()

        val location = runCatching {
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token).await()
        }.getOrNull() ?: runCatching {
            client.lastLocation.await()
        }.getOrNull()

        if (location == null) {
            error("Lokasi GPS belum terdeteksi. Pastikan GPS perangkat aktif dan coba lagi.")
        }

        val mockDetected = isMockLocation(location)
        val distance = distanceMeters(location.latitude, location.longitude, officeLat, officeLng)
        val withinRadius = !mockDetected && distance <= maxRadiusMeters
        val address = reverseGeocodeAddress(context, location.latitude, location.longitude)

        LocationCheckResult(
            latitude = location.latitude,
            longitude = location.longitude,
            address = address,
            distanceMeters = distance,
            isWithinRadius = withinRadius,
            isMockLocation = mockDetected
        )
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeAddress(
        context: Context,
        lat: Double,
        lng: Double
    ): String = withContext(Dispatchers.IO) {
        val fallback = String.format(Locale.US, "Lat %.5f, Lng %.5f", lat, lng)
        if (!Geocoder.isPresent()) return@withContext fallback

        runCatching {
            val geocoder = Geocoder(context, Locale.forLanguageTag("id-ID"))
            val results = geocoder.getFromLocation(lat, lng, 1)
            val addr = results?.firstOrNull()
            if (addr != null) {
                val line = addr.getAddressLine(0)
                if (!line.isNullOrBlank()) {
                    line
                } else {
                    listOfNotNull(
                        addr.thoroughfare,
                        addr.subLocality,
                        addr.locality,
                        addr.adminArea
                    ).joinToString(", ").ifBlank { fallback }
                }
            } else {
                fallback
            }
        }.getOrDefault(fallback)
    }

    fun formatDistance(meters: Double): String {
        val localeId = Locale.forLanguageTag("id-ID")
        return if (meters < 1000.0) {
            "${meters.toInt()} m"
        } else {
            String.format(localeId, "%.1f km", meters / 1000.0)
        }
    }

    fun compressAndOrientJpeg(
        sourceFile: File,
        maxDimension: Int = 1080,
        quality: Int = 82
    ): File {
        val exif = runCatching { ExifInterface(sourceFile.absolutePath) }.getOrNull()
        val orientation = exif?.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        ) ?: ExifInterface.ORIENTATION_NORMAL

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(sourceFile.absolutePath, bounds)
        val rawMax = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
        var sampleSize = 1
        while (rawMax / sampleSize > maxDimension * 2) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeFile(sourceFile.absolutePath, decodeOpts)
            ?: return sourceFile

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
        }

        val currentMax = maxOf(decoded.width, decoded.height).coerceAtLeast(1)
        if (currentMax > maxDimension) {
            val scale = maxDimension.toFloat() / currentMax.toFloat()
            matrix.postScale(scale, scale)
        }

        val finalBitmap = if (!matrix.isIdentity) {
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        } else {
            decoded
        }

        FileOutputStream(sourceFile).use { out ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }

        if (finalBitmap !== decoded) decoded.recycle()
        finalBitmap.recycle()

        return sourceFile
    }
}
