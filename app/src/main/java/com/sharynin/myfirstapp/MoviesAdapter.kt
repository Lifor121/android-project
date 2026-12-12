package com.sharynin.myfirstapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class MoviesAdapter : ListAdapter<MovieModel, MoviesAdapter.MovieViewHolder>(DIFF_CALLBACK) {

    fun setupMovies(list: List<MovieModel>, fromRating: Double? = null, toRating: Double? = null): Int {
        val filtered = list.filter { movie ->
            val matchFrom = fromRating?.let { movie.rating >= it } ?: true
            val matchTo = toRating?.let { movie.rating <= it } ?: true
            matchFrom && matchTo
        }
        submitList(filtered)
        return filtered.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.recyclerview_item, parent, false)
        return MovieViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_movie_title)
        private val tvGenre: TextView = itemView.findViewById(R.id.tv_movie_genre)
        private val tvDirector: TextView = itemView.findViewById(R.id.tv_movie_director)
        private val tvYear: TextView = itemView.findViewById(R.id.tv_movie_year)
        private val tvRating: TextView = itemView.findViewById(R.id.tv_movie_rating)

        fun bind(movie: MovieModel) {
            tvTitle.text = movie.title
            tvGenre.text = movie.genre
            tvDirector.text = itemView.context.getString(R.string.movie_director, movie.director)
            tvYear.text = String.format(Locale.getDefault(), "%d", movie.year)
            tvRating.text = String.format(Locale.US, "%.1f", movie.rating)
            val ratingBg = when {
                movie.rating >= 7.0 -> R.drawable.bg_badge_rating_high
                movie.rating >= 5.0 -> R.drawable.bg_badge_rating_mid
                else -> R.drawable.bg_badge_rating_low
            }
            tvRating.setBackgroundResource(ratingBg)
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<MovieModel>() {
            override fun areItemsTheSame(oldItem: MovieModel, newItem: MovieModel): Boolean =
                oldItem.title == newItem.title && oldItem.year == newItem.year

            override fun areContentsTheSame(oldItem: MovieModel, newItem: MovieModel): Boolean =
                oldItem == newItem
        }
    }
}
