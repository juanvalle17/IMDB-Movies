package com.example.appimdb.api
import com.example.appimdb.models.Movie
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Headers

interface MoviesApiService {
    @Headers(
        "x-rapidapi-key: 700539a07bmshd33265b662ea7acp100962jsn2437d236cd4e",
        "x-rapidapi-host: imdb-top-100-movies.p.rapidapi.com"
    )
    @GET("/")
    fun getTopMovies(): Call<List<Movie>>
}