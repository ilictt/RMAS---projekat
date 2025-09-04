package com.example.rmas.viewmodel

import android.annotation.SuppressLint
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.rmas.model.data.User
import com.example.rmas.model.service.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@SuppressLint("StaticFieldLeak")
class LoginViewModel ( private val userRepository: UserRepository) : ViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var errorMessage by mutableStateOf("")

    fun onEmailChange(newEmail: String) {
        email = newEmail
    }

    fun onPasswordChange(newPassword: String) {
        password = newPassword
    }

    @SuppressLint("RestrictedApi")
    suspend fun login(): Result<User> = withContext(Dispatchers.IO) {
        println("DEBUG: Attempting login with email: '$email'")

        val trimmedEmail = email.trim()
        //validacija
        if (trimmedEmail.isEmpty() || password.isEmpty()) {
            return@withContext Result.failure(Exception("Unesite sve podatke"))
        }
        //pokusaj logovaranja
        return@withContext try {
            userRepository.login(trimmedEmail, password).also { result ->
                println("DEBUG: Login result: ${if (result.isSuccess) "Success" else "Failure"}")
                if (result.isSuccess) {
                    email = ""
                    password = ""
                }
            }
        } catch (e: Exception) {
            println("DEBUG: Login error: ${e.message}")
            Result.failure(e)
        }
    }


}

