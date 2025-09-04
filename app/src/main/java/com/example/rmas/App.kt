package com.example.rmas

import android.app.Application
import com.example.rmas.model.service.UserRepository
import com.google.firebase.FirebaseApp

class App : Application() {
    companion object {
        lateinit var userRepository: UserRepository
            private set
    }

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        userRepository = UserRepository()
    }
}