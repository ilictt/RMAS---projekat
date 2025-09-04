package com.example.rmas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rmas.model.data.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ProfileViewModel() : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val usersCollection = firestore.collection("users")

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users

    init {
        fetchUsers()
    }

    public fun fetchUsers() {
        viewModelScope.launch {
            try {
                val querySnapshot = usersCollection.get().await()
                val usersList = querySnapshot.documents.mapNotNull { document ->
                    document.toObject(User::class.java)
                }
                // Sortiranje
                val sortedUsers = usersList.sortedByDescending { it.points }
                _users.value = sortedUsers
            } catch (e: Exception) {
                println("Error fetching users: ${e.message}")
            }
        }
    }
}

