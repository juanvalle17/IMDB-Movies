package com.example.appimdb.adapter

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityOptionsCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.appimdb.MovieDetailActivity
import com.example.appimdb.R
import com.example.appimdb.databinding.ItemMovieBinding
import com.example.appimdb.databinding.ItemMovieGridBinding
import com.example.appimdb.models.Movie
import com.squareup.picasso.Picasso

class MovieAdapter(private var movieList: List<Movie>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var isGridView = false
    var showDeleteButton = false
    var onDeleteClick: ((Movie) -> Unit)? = null

    companion object {
        private const val VIEW_TYPE_LIST = 0
        private const val VIEW_TYPE_GRID = 1
    }

    class MovieViewHolder(val binding: ItemMovieBinding) : RecyclerView.ViewHolder(binding.root)
    class GridViewHolder(val binding: ItemMovieGridBinding) : RecyclerView.ViewHolder(binding.root)

    override fun getItemViewType(position: Int): Int {
        return if (isGridView) VIEW_TYPE_GRID else VIEW_TYPE_LIST
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_GRID) {
            val binding = ItemMovieGridBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            GridViewHolder(binding)
        } else {
            val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            MovieViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val movie = movieList[position]

        if (holder is GridViewHolder) {
            holder.binding.titleMovie.text = movie.title
            holder.binding.ratingMovie.text = "⭐ ${movie.rating}"
            Picasso.get().load(movie.image).into(holder.binding.imageMovie)

            holder.itemView.setOnClickListener {
                startDetailActivity(holder.itemView.context, movie, holder.binding.imageMovie)
            }
        } else if (holder is MovieViewHolder) {
            holder.binding.titleMovie.text = movie.title
            holder.binding.descriptionMovie.text = movie.description
            holder.binding.ratingMovie.text = "⭐ ${movie.rating}"
            Picasso.get().load(movie.image).into(holder.binding.imageMovie)

            holder.itemView.setOnClickListener {
                startDetailActivity(holder.itemView.context, movie, holder.binding.imageMovie)
            }

            if (showDeleteButton) {
                holder.binding.deleteFavoriteButton.visibility = View.VISIBLE
                holder.binding.deleteFavoriteButton.setOnClickListener {
                    onDeleteClick?.invoke(movie)
                }
            } else {
                holder.binding.deleteFavoriteButton.visibility = View.GONE
            }
        }
    }

    private fun startDetailActivity(context: android.content.Context, movie: Movie, imageView: android.widget.ImageView) {
        val intent = Intent(context, MovieDetailActivity::class.java).apply {
            putExtra("id", movie.id)
            putExtra("title", movie.title)
            putExtra("description", movie.description)
            putExtra("rating", movie.rating)
            putExtra("image", movie.image)
            movie.year?.let { putExtra("year", it) }
            movie.trailer?.let { putExtra("trailer", it) }
        }
        val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
            context as Activity, 
            imageView, 
            "movie_poster"
        )
        context.startActivity(intent, options.toBundle())
    }

    override fun getItemCount() = movieList.size

    fun updateList(newList: List<Movie>) {
        movieList = newList
        notifyDataSetChanged()
    }
}