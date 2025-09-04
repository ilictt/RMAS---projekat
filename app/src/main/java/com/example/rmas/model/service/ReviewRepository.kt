package com.example.rmas.model.service

import android.util.Log
import com.example.rmas.model.data.Review
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ReviewRepository(private val firestore: FirebaseFirestore) {

    suspend fun submitReview(review: Review) : Result<String> = withContext(Dispatchers.IO) {
        try {

            val reviewRef = firestore.collection("reviews")
                .add(review)
                .await()
            Result.success("Uspešno dodat review")
        }
        catch (e:Exception)
        {
            Log.d("Exception","Evem")
            Result.failure(e)
        }
    }

    suspend fun getReviewsForSalon(salonId: String): List<Review> {
        return try {
            val querySnapshot = firestore.collection("reviews")
                .whereEqualTo("salonId", salonId)
                .get()
                .await()

            // mapiram dokumente u Review objekte i uklanjam null vrednosti, tj konverzija firebase obj u review obj
            querySnapshot.documents.mapNotNull { document ->
                document.toObject(Review::class.java)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAverageMark( salonId: String) : Result<Double> = withContext(Dispatchers.IO)
    {
        try {
            val querySnapshot = firestore.collection("reviews")
                .whereEqualTo("salonId", salonId)
                .get()
                .await()

            val reviews = querySnapshot.documents.mapNotNull { document ->
                document.toObject(Review::class.java)
            }

            if (reviews.isNotEmpty()) {
                val totalMarks = reviews.sumOf { it.mark }
                val averageMark: Double = totalMarks.toDouble() / reviews.size
                Result.success(averageMark)
            } else {
                // Ako nema ocena, vrati nulu kao default vrednost
                Result.success(0.0)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


}