package com.example.appimdb.api
import com.example.appimdb.models.Movie
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Headers

interface MoviesApiService {
    @Headers(
        "x-rapidapi-key: 0d5317a062msh12e39eb753c2f79p17a915jsnab079ac5961c",
        "x-rapidapi-host: imdb-top-100-movies.p.rapidapi.com"
    )
    @GET("/")
    fun getTopMovies(): Call<List<Movie>>
}