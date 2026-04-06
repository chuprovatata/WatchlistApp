package com.chuprovatata.watchlistapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.chuprovatata.watchlistapp.model.Movie
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "watchlist_prefs")

class PreferencesManager(
    private val context: Context,
    private val gson: Gson
) {
    companion object {
        private val MOVIES_KEY = stringPreferencesKey("movies_list")
    }

    val moviesFlow: Flow<List<Movie>> = context.dataStore.data
        .map { preferences ->
            val json = preferences[MOVIES_KEY] ?: return@map emptyList()
            val type = object : com.google.gson.reflect.TypeToken<List<Movie>>() {}.type
            gson.fromJson<List<Movie>>(json, type) ?: emptyList()
        }

    suspend fun saveMovies(movies: List<Movie>) {
        context.dataStore.edit { preferences ->
            val json = gson.toJson(movies)
            preferences[MOVIES_KEY] = json
        }
    }

    suspend fun addMovie(movie: Movie) {
        val currentMovies = moviesFlow.firstOrNull() ?: emptyList()
        val updatedMovies = currentMovies + movie
        saveMovies(updatedMovies)
    }

    suspend fun updateMovie(updatedMovie: Movie) {
        val currentMovies = moviesFlow.firstOrNull() ?: emptyList()
        val updatedMovies = currentMovies.map { movie ->
            if (movie.id == updatedMovie.id) updatedMovie else movie
        }
        saveMovies(updatedMovies)
    }

    suspend fun deleteMovie(movieId: String) {
        val currentMovies = moviesFlow.firstOrNull() ?: emptyList()
        val updatedMovies = currentMovies.filter { it.id != movieId }
        saveMovies(updatedMovies)
    }

    suspend fun toggleWatchedStatus(movieId: String) {
        val currentMovies = moviesFlow.firstOrNull() ?: emptyList()
        val updatedMovies = currentMovies.map { movie ->
            if (movie.id == movieId) {
                movie.copy(isWatched = !movie.isWatched)
            } else {
                movie
            }
        }
        saveMovies(updatedMovies)
    }

    suspend fun updateRating(movieId: String, rating: Int) {
        val currentMovies = moviesFlow.firstOrNull() ?: emptyList()
        val updatedMovies = currentMovies.map { movie ->
            if (movie.id == movieId) {
                movie.copy(rating = rating)
            } else {
                movie
            }
        }
        saveMovies(updatedMovies)
    }
}