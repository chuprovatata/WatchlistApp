package com.chuprovatata.watchlistapp.model

import java.util.UUID

data class Movie(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val genre: String,
    val year: Int,
    val isWatched: Boolean = false,
    val rating: Int = 0
)

data class MovieInput(
    val title: String = "",
    val genre: String = "",
    val year: Int = 2024,
    val rating: Int = 0
)

enum class Genre(val displayName: String) {
    ACTION("Боевик"),
    COMEDY("Комедия"),
    DRAMA("Драма"),
    HORROR("Ужасы"),
    SCI_FI("Фантастика"),
    THRILLER("Триллер"),
    ROMANCE("Мелодрама"),
    DOCUMENTARY("Документальный"),
    ANIMATION("Анимация"),
    SERIES("Сериал");

    companion object {
        fun fromDisplayName(displayName: String): Genre? {
            return values().find { it.displayName == displayName }
        }
    }
}