package com.chuprovatata.watchlistapp.data

import com.chuprovatata.watchlistapp.model.Movie
import kotlinx.coroutines.flow.Flow

class MovieRepository(
    private val preferencesManager: PreferencesManager
) {
    val getAllMovies: Flow<List<Movie>> = preferencesManager.moviesFlow

    suspend fun addMovie(movie: Movie) = preferencesManager.addMovie(movie)

    suspend fun updateMovie(movie: Movie) = preferencesManager.updateMovie(movie)

    suspend fun deleteMovie(movieId: String) = preferencesManager.deleteMovie(movieId)

    suspend fun toggleWatchedStatus(movieId: String) = preferencesManager.toggleWatchedStatus(movieId)

    suspend fun updateRating(movieId: String, rating: Int) = preferencesManager.updateRating(movieId, rating)
    suspend fun saveMovies(movies: List<Movie>) = preferencesManager.saveMovies(movies)
}