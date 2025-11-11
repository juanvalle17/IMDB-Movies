package com.example.appimdb.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.appimdb.api.RetroFitClient
import com.example.appimdb.database.AppDatabase
import com.example.appimdb.models.FavoriteMovie
import com.example.appimdb.models.Movie
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {
    private val _favoriteMovies = MutableLiveData<List<Movie>>()
    val favoriteMovies: LiveData<List<Movie>> = _favoriteMovies

    private val favoriteMovieDao = AppDatabase.getDatabase(application).favoriteMovieDao()

    fun loadFavoriteMovies() {
        viewModelScope.launch {
            val favoriteIds = favoriteMovieDao.getFavoriteMovies().first().map { it.id }.toSet()

            RetroFitClient.instance.getTopMovies().enqueue(object : Callback<List<Movie>> {
                override fun onResponse(call: Call<List<Movie>>, response: Response<List<Movie>>) {
                    if (response.isSuccessful) {
                        val allMovies = response.body() ?: emptyList()
                        val favorites = allMovies.filter { it.id in favoriteIds }
                        _favoriteMovies.postValue(favorites)
                    }
                }

                override fun onFailure(call: Call<List<Movie>>, t: Throwable) {
                    t.printStackTrace()
                }
            })
        }
    }

    fun removeFavorite(movie: Movie) {
        viewModelScope.launch {
            favoriteMovieDao.delete(FavoriteMovie(movie.id))
            // Recargamos la lista para que se actualice la interfaz
            loadFavoriteMovies()
        }
    }
}