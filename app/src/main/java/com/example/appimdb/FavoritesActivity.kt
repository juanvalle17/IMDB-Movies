package com.example.appimdb

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appimdb.adapter.MovieAdapter
import com.example.appimdb.databinding.ActivityFavoritesBinding
import com.example.appimdb.viewmodel.FavoritesViewModel

class FavoritesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFavoritesBinding
    private val viewModel: FavoritesViewModel by viewModels()
    private lateinit var adapter: MovieAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
        supportActionBar?.title = "Películas Favoritas"

        // Configurar el RecyclerView y el Adapter
        adapter = MovieAdapter(emptyList())
        // Le decimos al adaptador que muestre el botón de eliminar
        adapter.showDeleteButton = true
        binding.recyclerFavorites.layoutManager = LinearLayoutManager(this)
        binding.recyclerFavorites.adapter = adapter

        // Gestionar el clic en el botón de eliminar
        adapter.onDeleteClick = {
            viewModel.removeFavorite(it)
        }

        // Observar los cambios en la lista de favoritos
        viewModel.favoriteMovies.observe(this) {
            adapter.updateList(it)
        }

        // Cargar las películas favoritas
        viewModel.loadFavoriteMovies()
    }
}