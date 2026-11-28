package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class DeliveryAddressResult(
    val streetAddress: String,
    val cityStateZip: String,
    val coordinatesLabel: String,
    val latitude: Double,
    val longitude: Double
)

object DeliveryLocationHelper {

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
    suspend fun fetchCurrentDeliveryAddress(context: Context): Result<DeliveryAddressResult> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("Location permission is required to auto-fill your delivery address."))
        }

        return try {
            val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)
            val cts = CancellationTokenSource()
            val location: Location? = try {
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token).await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            } ?: try {
                client.lastLocation.await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }

            if (location == null) {
                return Result.failure(
                    IllegalStateException("Could not acquire a GPS fix yet. Enable device location or enter your delivery address manually.")
                )
            }

            val coordsLabel = String.format(Locale.US, "%.5f, %.5f", location.latitude, location.longitude)
            val geocoded = reverseGeocode(context.applicationContext, location.latitude, location.longitude)

            val street = geocoded?.let { addr ->
                val line = listOfNotNull(
                    addr.subThoroughfare?.takeIf { it.isNotBlank() },
                    addr.thoroughfare?.takeIf { it.isNotBlank() }
                ).joinToString(" ").trim()
                line.ifBlank { addr.getAddressLine(0)?.substringBefore(",")?.trim().orEmpty() }
            }?.takeIf { it.length >= 5 }
                ?: "GPS Delivery Pin (${String.format(Locale.US, "%.4f, %.4f", location.latitude, location.longitude)})"

            val cityZip = geocoded?.let { addr ->
                val city = addr.locality ?: addr.subAdminArea ?: ""
                val state = addr.adminArea ?: ""
                val postal = addr.postalCode ?: ""
                listOf(city, state, postal)
                    .filter { it.isNotBlank() }
                    .joinToString(", ")
                    .trim()
            }?.takeIf { it.length >= 3 }
                ?: "Verified GPS Zone ($coordsLabel)"

            Result.success(
                DeliveryAddressResult(
                    streetAddress = street.take(200),
                    cityStateZip = cityZip.take(100),
                    coordinatesLabel = coordsLabel,
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun geocodeAddress(context: Context, fullAddress: String): Pair<Double, Double>? {
        if (fullAddress.isBlank() || !Geocoder.isPresent()) return null
        val geocoder = Geocoder(context.applicationContext, Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                try {
                    geocoder.getFromLocationName(fullAddress, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            val first = addresses.firstOrNull()
                            val coords = first?.let { it.latitude to it.longitude }
                            if (cont.isActive) cont.resume(coords)
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(null)
                        }
                    })
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    val first = geocoder.getFromLocationName(fullAddress, 1)?.firstOrNull()
                    first?.let { it.latitude to it.longitude }
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    private suspend fun reverseGeocode(context: Context, lat: Double, lon: Double): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                try {
                    geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(null)
                        }
                    })
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                } catch (_: Exception) {
                    null
                }
            }
        }
    }
}
