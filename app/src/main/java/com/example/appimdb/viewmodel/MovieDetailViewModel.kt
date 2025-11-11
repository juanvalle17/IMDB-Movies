package com.example.appimdb.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.appimdb.database.AppDatabase
import com.example.appimdb.database.FavoriteMovieDao
import com.example.appimdb.models.FavoriteMovie
import kotlinx.coroutines.launch

class MovieDetailViewModel(application: Application) : AndroidViewModel(application) {
    private val favoriteMovieDao: FavoriteMovieDao

    init {
        val database = AppDatabase.getDatabase(application)
        favoriteMovieDao = database.favoriteMovieDao()
    }

    fun isFavorite(movieId: String): LiveData<Boolean> {
        // Se corrige el error de sintaxis en el 'map'
        return favoriteMovieDao.getFavoriteMovies()
            .asLiveData()
            .map { favoriteMovies ->
                favoriteMovies.any { it.id == movieId }
            }
    }

    fun toggleFavorite(movieId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            if (isFavorite) {
                favoriteMovieDao.delete(FavoriteMovie(movieId))
            } else {
                favoriteMovieDao.insert(FavoriteMovie(movieId))
            }
        }
    }
}