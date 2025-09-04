package com.example.rmas.viewmodel

import androidx.lifecycle.ViewModel
import com.example.rmas.model.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthUserViewModel : ViewModel() {
    private val _user = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _user
    fun setUser(user: User) {
        _user.value = user
    }

    fun getUser(): User? {
        return _user.value
    }

    fun clearUser() {
        _user.value = null
    }
}