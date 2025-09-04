package com.example.rmas.model.data

import android.os.Build
import androidx.annotation.RequiresApi
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint

@RequiresApi(Build.VERSION_CODES.O)
data class KozmetickiSalon  (
    val name: String = "",
    val location: GeoPoint = GeoPoint(0.0, 0.0),
    val address: String = "",
    val phoneNumber: String = "",
    val cosmeticBrands: List<String> = listOf(),
    val workingHours: List<String> = listOf(),
    val reviews: List<String>? = null,
    val services: List<String>? = null,
    val addedByUser: String? = "",
    val createdOn: Timestamp = Timestamp.now()
)
{
    fun GeoPoint.toLatLng(): LatLng {
        return LatLng(this.latitude, this.longitude)
    }

    fun LatLng.toGeoPoint(): GeoPoint {
        return GeoPoint(this.latitude, this.longitude)
    }
}