package com.example.appimdb.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.appimdb.R
import com.example.appimdb.models.Movie
import com.example.appimdb.MovieDetailActivity
import com.squareup.picasso.Picasso

class MovieAdapter(private var movieList: List<Movie>) :
    RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    fun updateList(newList: List<Movie>) {
        movieList = newList
        notifyDataSetChanged()
    }

    class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageMovie: ImageView = itemView.findViewById(R.id.imageMovie)
        val titleMovie: TextView = itemView.findViewById(R.id.titleMovie)
        val descriptionMovie: TextView = itemView.findViewById(R.id.descriptionMovie)
        val ratingMovie: TextView = itemView.findViewById(R.id.ratingMovie)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movieList[position]

        holder.titleMovie.text = movie.title
        holder.descriptionMovie.text = movie.description
        holder.ratingMovie.text = "⭐ ${movie.rating}"
        Picasso.get().load(movie.image).into(holder.imageMovie)

        // 👇 Click en la tarjeta para abrir la pantalla de detalle
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, MovieDetailActivity::class.java).apply {
                putExtra("title", movie.title)
                putExtra("description", movie.description)
                putExtra("rating", movie.rating)
                putExtra("image", movie.image)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = movieList.size
}