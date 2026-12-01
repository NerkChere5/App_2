package com.example.imagegallery.data

data class DogResponse(
    val message: List<String>,
    val status: String
)

// Для удобства будем хранить так:
data class DogImage(
    val id: String,
    val url: String
)