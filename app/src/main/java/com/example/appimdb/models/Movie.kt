package com.example.appimdb.models

// Los campos que no vienen en la respuesta original de la API se marcan como nulables (?)
// para evitar errores durante la deserialización con Gson.
data class Movie(
    val id: String,
    val rank: Int,
    val title: String,
    val description: String,
    val image: String,
    val big_image: String?,
    val genre: List<String>?,
    val rating: String,
    val year: Int?,
    val director: List<String>?,
    val trailer: String?
)
