package com.example.appimdb

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appimdb.adapter.MovieAdapter
import com.example.appimdb.viewmodel.FavoritesViewModel

class FavoritesActivity : AppCompatActivity() {
    private val viewModel: FavoritesViewModel by viewModels()
    private lateinit var adapter: MovieAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        val recyclerFavorites = findViewById<RecyclerView>(R.id.recyclerFavorites)

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressed() }
        supportActionBar?.title = "Películas Favoritas"

        adapter = MovieAdapter(emptyList())
        adapter.showDeleteButton = true
        recyclerFavorites.layoutManager = LinearLayoutManager(this)
        recyclerFavorites.adapter = adapter

        adapter.onDeleteClick = {
            viewModel.removeFavorite(it)
        }

        viewModel.favoriteMovies.observe(this) {
            adapter.updateList(it)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadFavoriteMovies()
    }
}