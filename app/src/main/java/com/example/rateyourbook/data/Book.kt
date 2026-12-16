package com.example.rateyourbook.data

data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val description: String,
    val imageUrl: String?,
    val avgRating: Double? = null
)
