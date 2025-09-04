package com.example.rmas.viewmodel

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rmas.model.data.Review
import com.example.rmas.model.service.ReviewRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class ReviewViewModel(private val repository: ReviewRepository, private val storage: FirebaseStorage = FirebaseStorage.getInstance() ) : ViewModel() {

    var comment by mutableStateOf("")

    var mark by mutableStateOf(0)
    var photos by mutableStateOf<List<String>>(emptyList())

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    private val _averageMark = MutableStateFlow(0.0)
    val averageMark: StateFlow<Double> = _averageMark.asStateFlow()


    fun addPhoto(base64Photo: String) {
        photos = photos + base64Photo
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    fun submitReview(userEmail: String, salonName: String, salonAddress: String) {
        println("submitReview called with: $userEmail, $salonName, $salonAddress")

        viewModelScope.launch {
            var userId= fetchUserDataByEmail(userEmail)
            Log.d("Submit review", "userId")
            var salonId= fetchSalon(salonName,salonAddress)
            Log.d("Submit review", "salonId")
            if (userId == null || salonId == null) {
                Log.e("ReviewViewModel", "userId or salonId is null")
                return@launch
            }

            //val photoUrls = uploadPhotos()

            val review = Review(
                comment = comment,
                userId = userId!!,
                salonId = salonId!!,
                mark = mark,
                photos = photos
            )
            repository.submitReview(review).onSuccess {
                setUserPoints(userId)
                loadReviewsForSalon(salonName, salonAddress)
                getAverageMarkForSalon(salonName, salonAddress)
                clearAddReview()
            }.onFailure { e->
                Log.e("ReviewViewModel", "Error adding salon", e)
            }
        }
    }

    private suspend fun fetchUserDataByEmail(email: String): String? = withContext(Dispatchers.IO) {
        try {
            val db = FirebaseFirestore.getInstance()
            val querySnapshot = db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .await()

            if (!querySnapshot.isEmpty) {
                val id=querySnapshot.documents.first().id

                return@withContext id
            }
            return@withContext null
        } catch (e: Exception) {
            println("Error fetching user data: ${e.message}")
            return@withContext null
        }
    }

    private fun setUserPoints(userId: String) {
        viewModelScope.launch {
            try {
                val pointsToAdd=7
                val db = FirebaseFirestore.getInstance()
                val userRef = db.collection("users").document(userId)

                db.runTransaction { transaction ->
                    val snapshot = transaction.get(userRef)
                    val currentPoints = snapshot.getLong("points") ?: 0
                    val newPoints = currentPoints + pointsToAdd
                    transaction.update(userRef, "points", newPoints)
                }.await()

            } catch (e: Exception) {
                Log.e("ReviewViewModel", "Error updating user points", e)

            }
        }
    }
    private suspend fun uploadPhotos(): List<String> {
        return withContext(Dispatchers.IO) {
            photos.mapIndexed { index, base64Photo ->
                try {
                    val imageBytes = Base64.decode(base64Photo, Base64.DEFAULT)
                    val timestamp = System.currentTimeMillis()
                    val ref = FirebaseStorage.getInstance().reference
                        .child("review_photos")  // Promenjena putanja
                        .child("$timestamp-$index.jpg")

                    ref.putBytes(imageBytes).await()
                    val url = ref.downloadUrl.await().toString()
                    Log.d("ReviewViewModel", "Successfully uploaded photo, URL: $url")
                    url
                } catch (e: Exception) {
                    Log.e("ReviewViewModel", "Error uploading photo", e)
                    ""
                }
            }.filter { it.isNotEmpty() }
        }
    }

    private suspend fun fetchSalon(name:String, address:String): String? = withContext(Dispatchers.IO){
        try {
            val db = FirebaseFirestore.getInstance()
            val querySnapshot = db.collection("salons")
                .whereEqualTo("name", name)
                .whereEqualTo("address",address)
                .get()
                .await()

            if (!querySnapshot.isEmpty) {
                val id=querySnapshot.documents.first().id

                return@withContext id
            }
            return@withContext null
        } catch (e: Exception) {
            println("Error fetching user data: ${e.message}")
            return@withContext null
        }
    }

    public fun loadReviewsForSalon(name:String, address:String){
        viewModelScope.launch {
            try{
                var salonId= fetchSalon(name,address)
                salonId?.let {
                    _reviews.value = repository.getReviewsForSalon(it)
                }
            } catch (e: Exception) {
                // Handle the error, e.g., show a message to the user
            }
        }
    }

    fun getAverageMarkForSalon(name:String, address:String){
        viewModelScope.launch {
            try{
                var salonId= fetchSalon(name,address)
                val result = repository.getAverageMark(salonId!!)
                result.onSuccess { mark ->
                    _averageMark.value = mark
                }
            } catch (e: Exception) {
                // Handle the error, e.g., show a message to the user
            }
        }
    }
    private fun clearAddReview() {
        comment = ""
        mark = 0
        photos= mutableListOf()
    }
}