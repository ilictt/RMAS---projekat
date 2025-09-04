    package com.example.rmas.model.service
    
    import android.graphics.Bitmap
    import android.util.Base64
    import com.example.rmas.model.data.User
    import com.google.firebase.auth.FirebaseAuth
    import com.google.firebase.auth.FirebaseAuthUserCollisionException
    import com.google.firebase.firestore.FirebaseFirestore
    import kotlinx.coroutines.tasks.await
    import java.io.ByteArrayOutputStream
    
    
    class UserRepository {
        private val auth: FirebaseAuth = FirebaseAuth.getInstance()
        private val firestore = FirebaseFirestore.getInstance()
    
        suspend fun registerUser(
            email: String,
            password: String,
            firstName: String,
            lastName: String,
            phoneNumber: String,
            profileImageBitmap: Bitmap?
        ): Result<Unit> {
            return try {
                val existingUser = firestore.collection("users").whereEqualTo("email", email).get().await()
                if (!existingUser.isEmpty) {
                    return Result.failure(Exception("Korisnik sa unetim emailom već postoji"))
                }
    
                val authResult = auth.createUserWithEmailAndPassword(email, password).await()
                val userMap = hashMapOf(
                    "firstName" to firstName,
                    "lastName" to lastName,
                    "phoneNumber" to phoneNumber,
                    "email" to email
                )
                profileImageBitmap?.let {
                    userMap["profileImage"] = bitmapToBase64(it)
                }
                firestore.collection("users").document(authResult.user!!.uid).set(userMap).await()
                Result.success(Unit)
            } catch (e: FirebaseAuthUserCollisionException) {
                Result.failure(Exception("Korisnik već postoji"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    
        suspend fun login(email: String, password: String): Result<User> {
            return try {
                // autentifikacija
                val authResult = FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password).await()
                val firebaseUser = authResult.user
                    ?: return Result.failure(Exception("Nije moguće dohvatiti podatke o korisniku"))
    
                //dohvatam podatke iz Firestore-a
                val querySnapshot = FirebaseFirestore.getInstance()
                    .collection("users")
                    .whereEqualTo("email", email)
                    .get()
                    .await()
    
                if (querySnapshot.isEmpty) {
                    return Result.failure(Exception("Korisnički podaci nisu pronađeni"))
                }
    
                val document = querySnapshot.documents[0]
                val user = User(
                    firstName = document.getString("firstName") ?: "",
                    lastName = document.getString("lastName") ?: "",
                    phoneNumber = document.getString("phoneNumber") ?: "",
                    email = email,
                    profileImage = document.getString("profileImage")
                )
    
                Result.success(user)
            } catch (e: Exception) {
                println("DEBUG: Login error: ${e.message}")
                Result.failure(e)
            }
        }
    
        private suspend fun fetchUserDataByEmail(email: String): User? {
            return try {
                val querySnapshot = firestore.collection("users")
                    .whereEqualTo("email", email)
                    .get()
                    .await()
    
                if (!querySnapshot.isEmpty) {
                    val document = querySnapshot.documents[0]
                    User(
                        firstName = document.getString("firstName") ?: "",
                        lastName = document.getString("lastName") ?: "",
                        phoneNumber = document.getString("phoneNumber") ?: "",
                        email = email,
                        profileImage = document.getString("profileImage")
                    )
                } else {
                    null
                }
            } catch (e: Exception) {
                println("Error fetching user data: ${e.message}")
                null
            }
        }
    //konvertuje profilnu sliku u Base64 string za čuvanje u Firestore-u
        private fun bitmapToBase64(bitmap: Bitmap): String {
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()
            return Base64.encodeToString(byteArray, Base64.DEFAULT)
        }
    }