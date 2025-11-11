package com.example.appimdb

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.squareup.picasso.Picasso

class MovieDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_detail)

        val image = findViewById<ImageView>(R.id.detailImage)
        val title = findViewById<TextView>(R.id.detailTitle)
        val year = findViewById<TextView>(R.id.detailYear)
        val description = findViewById<TextView>(R.id.detailDescription)
        val rating = findViewById<TextView>(R.id.detailRating)

        // Recibimos los datos del intent
        val movieTitle = intent.getStringExtra("title")
        val movieYear = intent.getIntExtra("year", 0)
        val movieDescription = intent.getStringExtra("description")
        val movieRating = intent.getStringExtra("rating")
        val movieImage = intent.getStringExtra("image")

        title.text = movieTitle
        year.text = "Año: $movieYear"
        description.text = movieDescription
        rating.text = "⭐ $movieRating"

        Picasso.get().load(movieImage).into(image)
    }
}
