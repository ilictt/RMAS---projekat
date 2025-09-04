package com.example.rmas.viewmodel

import android.graphics.Bitmap
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rmas.model.service.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

class RegistrationViewModel(private val userRepository: UserRepository) : ViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var firstName by mutableStateOf("")
    var lastName by mutableStateOf("")
    var phoneNumber by mutableStateOf("")
    var profileImageBitmap: Bitmap? by mutableStateOf(null)
    var errorMessage by mutableStateOf("")
    var showSuccessDialog by mutableStateOf(false)

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun isPasswordValid(password: String): Boolean {
        val passwordPattern = "^(?=.*[!@#\$%^&*(),.?\":{}|<>]).{6,}$"
        return password.matches(passwordPattern.toRegex())
    }
    fun isEmailValid(email: String): Boolean {
        val isValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
        println("Email validation for $email: $isValid")
        return isValid
    }

    fun areFieldsValid(): Boolean {
        println("firstName: ${firstName.isNotBlank()}")
        println("lastName: ${lastName.isNotBlank()}")
        println("email: ${email.isNotBlank()}")
        println("emailValid: ${isEmailValid(email)}")
        println("phone: ${phoneNumber.isNotBlank()}")
        println("password: ${password.isNotBlank()}")
        println("passwordValid: ${isPasswordValid(password)}")

        return firstName.isNotBlank() &&
                lastName.isNotBlank() &&
                email.isNotBlank() &&
                isEmailValid(email) &&
                phoneNumber.isNotBlank() &&
                password.isNotBlank() &&
                isPasswordValid(password)
    }
    fun getValidationError(): String {
        return when {
            firstName.isBlank() -> "Ime je obavezno"
            lastName.isBlank() -> "Prezime je obavezno"
            email.isBlank() -> "Email je obavezan"
            !isEmailValid(email) -> "Email format nije ispravan"
            phoneNumber.isBlank() -> "Broj telefona je obavezan"
            password.isBlank() -> "Lozinka je obavezna"
            !isPasswordValid(password) -> "Lozinka mora imati minimum 6 karaktera i jedan specijalni karakter"
            else -> ""
        }
    }

    fun registerUser(onError: (String) -> Unit, onSuccess: () -> Unit) {
        if (!areFieldsValid()) {
            errorMessage = getValidationError()
            return
        }

        viewModelScope.launch {
            val result = userRepository.registerUser(
                email,
                password,
                firstName,
                lastName,
                phoneNumber,
                profileImageBitmap
            )

            result.fold(
                onSuccess = {
                    showSuccessDialog = true
                    email = ""
                    password = ""
                    phoneNumber = ""
                    firstName = ""
                    lastName = ""
                    onSuccess()
                },
                onFailure = { exception ->
                    onError(exception.message ?: "Registracija neuspešna")
                }
            )
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }
}
