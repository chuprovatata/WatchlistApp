package com.chuprovatata.watchlistapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chuprovatata.watchlistapp.data.MovieRepository
import com.chuprovatata.watchlistapp.model.Movie
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieViewModel(
    private val repository: MovieRepository
) : ViewModel() {

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllMovies.collect { movieList ->
                _movies.value = movieList
            }
        }
    }

    fun addMovie(movie: Movie) {
        viewModelScope.launch {
            repository.addMovie(movie)
        }
    }

    fun updateMovie(movie: Movie) {
        viewModelScope.launch {
            repository.updateMovie(movie)
        }
    }

    fun deleteMovie(movieId: String) {
        viewModelScope.launch {
            repository.deleteMovie(movieId)
        }
    }

    fun toggleWatchedStatus(movieId: String) {
        viewModelScope.launch {
            repository.toggleWatchedStatus(movieId)
        }
    }

    fun updateRating(movieId: String, rating: Int) {
        viewModelScope.launch {
            repository.updateRating(movieId, rating)
        }
    }

    fun sortMoviesByAlphabet() {
        viewModelScope.launch {
            val sorted = _movies.value.sortedBy { it.title.lowercase() }
            _movies.value = sorted
            repository.saveMovies(sorted)
        }
    }

    fun sortMoviesByWatchedFirst() {
        viewModelScope.launch {
            val sorted = _movies.value.sortedByDescending { it.isWatched }
            _movies.value = sorted
            repository.saveMovies(sorted)
        }
    }

    fun sortMoviesByUnwatchedFirst() {
        viewModelScope.launch {
            val sorted = _movies.value.sortedBy { it.isWatched }
            _movies.value = sorted
            repository.saveMovies(sorted)
        }
    }
}