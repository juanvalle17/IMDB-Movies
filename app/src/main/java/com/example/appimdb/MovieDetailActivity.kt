package com.example.appimdb

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.appimdb.databinding.ActivityMovieDetailBinding
import com.example.appimdb.viewmodel.MovieDetailViewModel
import com.google.android.material.snackbar.Snackbar
import com.squareup.picasso.Picasso

class MovieDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMovieDetailBinding
    private val viewModel: MovieDetailViewModel by viewModels()
    private var isCurrentlyFavorite = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMovieDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }

        val movieTitle = intent.getStringExtra("title")
        val movieDescription = intent.getStringExtra("description")
        val movieRating = intent.getStringExtra("rating")
        val movieImage = intent.getStringExtra("image")
        val movieYear = intent.getIntExtra("year", -1)
        val movieTrailer = intent.getStringExtra("trailer")
        val movieId = intent.getStringExtra("id") ?: return

        binding.collapsingToolbar.title = movieTitle
        binding.detailDescription.text = movieDescription
        binding.detailRating.text = "⭐ $movieRating"

        if (movieYear != -1) {
            binding.detailYear.text = "Año: $movieYear"
            binding.detailYear.visibility = View.VISIBLE
        } else {
            binding.detailYear.visibility = View.GONE
        }

        if (!movieImage.isNullOrEmpty()) {
            Picasso.get().load(movieImage).into(binding.detailImage)
        }

        if (!movieTrailer.isNullOrEmpty()) {
            binding.watchTrailerButton.visibility = View.VISIBLE
            binding.watchTrailerButton.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(movieTrailer))
                startActivity(intent)
            }
        } else {
            binding.watchTrailerButton.visibility = View.GONE
        }

        val popAnimation = AnimationUtils.loadAnimation(this, R.anim.favorite_pop)

        viewModel.isFavorite(movieId).observe(this) { isFavorite ->
            isCurrentlyFavorite = isFavorite
            if (isFavorite) {
                binding.fabFavorite.setImageResource(android.R.drawable.btn_star_big_on)
            } else {
                binding.fabFavorite.setImageResource(android.R.drawable.btn_star_big_off)
            }
        }

        binding.fabFavorite.setOnClickListener {
            it.startAnimation(popAnimation)
            viewModel.toggleFavorite(movieId, isCurrentlyFavorite)

            // Mostramos el Snackbar solo cuando se añade a favoritos
            if (!isCurrentlyFavorite) {
                Snackbar.make(binding.root, "'${movieTitle}' añadido a favoritos", Snackbar.LENGTH_SHORT).show()
            }
        }

        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.detailDescription.startAnimation(fadeIn)
    }
}