package com.example.rmas.model.data

data class Review(
                    val salonId: String="",
                    val comment: String="",
                    val userId: String="",
                    val mark: Int= 0,
                    val photos: List<String> = emptyList())

