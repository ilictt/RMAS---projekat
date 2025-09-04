package com.example.rmas.model.service

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.example.rmas.model.data.BeautyService
import com.example.rmas.model.data.KozmetickiSalon
import com.example.rmas.model.data.Review
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class SalonRepository(private val firestore: FirebaseFirestore) {

    suspend fun addSalon(salon: KozmetickiSalon): Result<String> = withContext(Dispatchers.IO) {
        try {
            val docRef = firestore.collection("salons")
                .add(salon)
                .await()
            Result.success("Salon je uspešno dodat.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getSalons(): List<KozmetickiSalon> = withContext(Dispatchers.IO) {
        try {
            val querySnapshot = firestore.collection("salons").get().await()
            querySnapshot.toObjects(KozmetickiSalon::class.java)
        } catch (e: Exception) {
            Log.e("SalonRepository", "Greška pri preuzimanju salona", e)
            emptyList()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun getSalonsPagination(lastSalon: KozmetickiSalon? = null): Result<List<KozmetickiSalon>> = withContext(Dispatchers.IO) {
        try {
            var query = firestore.collection("salons")
                .orderBy("name")
                .limit(5)  // Firestore limit prihvata Int direktno u Kotlinu

            lastSalon?.let { salon ->
                query = query.startAfter(salon.name)
            }

            val querySnapshot = query.get().await()
            val salons = querySnapshot.documents.mapNotNull { document ->
                document.toObject(KozmetickiSalon::class.java)
            }
            Result.success(salons)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addBeautyService(service: BeautyService): Result<String> = withContext(Dispatchers.IO) {
        try {
            val docRef = firestore.collection("beauty_services")
                .add(service)
                .await()
            Result.success("Usluga je uspešno dodata.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBeautyServices(): Result<List<BeautyService>> = withContext(Dispatchers.IO) {
        val result = CompletableDeferred<Result<List<BeautyService>>>()

        firestore.collection("beauty_services")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val services = querySnapshot.documents.mapNotNull { document ->
                    document.toObject(BeautyService::class.java)
                }
                result.complete(Result.success(services))
            }
            .addOnFailureListener { exception ->
                result.complete(Result.failure(exception))
            }

        return@withContext result.await()
    }

    suspend fun getBeautyServiceId(name: String, price: Double): Result<String> = withContext(Dispatchers.IO) {
        try {
            val querySnapshot = firestore.collection("beauty_services")
                .whereEqualTo("name", name)
                .whereEqualTo("price", price)
                .get()
                .await()

            if (querySnapshot.documents.isNotEmpty()) {
                val serviceId = querySnapshot.documents.first().id
                Result.success(serviceId)
            } else {
                Result.failure(Exception("Nije pronađena usluga sa nazivom: $name i cenom: $price"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBeautyServicesByIds(serviceIds: List<String>): List<BeautyService> {
        return serviceIds.mapNotNull { serviceId ->
            try {
                val documentSnapshot = firestore.collection("beauty_services").document(serviceId).get().await()
                if (documentSnapshot.exists()) {
                    val service = documentSnapshot.toObject(BeautyService::class.java)
                    Log.d("SalonRepository", "Preuzeta usluga: ${service?.name}, ${service?.price}")
                    service
                } else {
                    null
                }
            } catch (e: Exception) {
                Log.e("SalonRepository", "Greška pri preuzimanju usluge $serviceId: ${e.message}")
                null
            }
        }
    }


}