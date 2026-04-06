package com.chuprovatata.watchlistapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chuprovatata.watchlistapp.R
import com.chuprovatata.watchlistapp.model.Genre
import com.chuprovatata.watchlistapp.model.Movie
import com.chuprovatata.watchlistapp.ui.components.AddEditMovieDialog
import com.chuprovatata.watchlistapp.ui.components.MovieItem
import com.chuprovatata.watchlistapp.ui.theme.ThemeMode
import kotlinx.coroutines.launch

enum class SortType { ALPHABET, WATCHED_FIRST, UNWATCHED_FIRST }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieScreen(
    viewModel: MovieViewModel,
    currentThemeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeChange: (ThemeMode) -> Unit = {}
) {
    val movies by viewModel.movies.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var movieToEdit by remember { mutableStateOf<Movie?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var sortType by remember { mutableStateOf(SortType.UNWATCHED_FIRST) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var selectedGenreFilter by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var isFirstLoad by remember { mutableStateOf(true) }

    val displayedMovies = remember(movies, searchQuery, selectedGenreFilter) {
        var list = movies

        if (searchQuery.isNotBlank()) {
            list = list.filter { it.title.lowercase().contains(searchQuery.lowercase()) }
        }

        if (selectedGenreFilter != null) {
            list = list.filter { it.genre == selectedGenreFilter }
        }

        list
    }

    LaunchedEffect(Unit) {
        if (isFirstLoad) {
            when (sortType) {
                SortType.ALPHABET -> viewModel.sortMoviesByAlphabet()
                SortType.WATCHED_FIRST -> viewModel.sortMoviesByWatchedFirst()
                SortType.UNWATCHED_FIRST -> viewModel.sortMoviesByUnwatchedFirst()
            }
            isFirstLoad = false
        }
    }

    LaunchedEffect(sortType) {
        if (!isFirstLoad) {
            when (sortType) {
                SortType.ALPHABET -> viewModel.sortMoviesByAlphabet()
                SortType.WATCHED_FIRST -> viewModel.sortMoviesByWatchedFirst()
                SortType.UNWATCHED_FIRST -> viewModel.sortMoviesByUnwatchedFirst()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Список фильмов",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF3F3D56),
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { showSortDialog = true }) {
                        Icon(
                            Icons.Default.Sort,
                            contentDescription = "Сортировка",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { showThemeDialog = true }) {
                        Icon(
                            imageVector = when (currentThemeMode) {
                                ThemeMode.LIGHT -> Icons.Default.Brightness7
                                ThemeMode.DARK -> Icons.Default.Brightness4
                                ThemeMode.SYSTEM -> Icons.Default.SettingsBrightness
                            },
                            contentDescription = "Сменить тему",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF3F3D56),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Добавить фильм",
                    tint = Color.White
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        "Поиск по названию",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(40.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    cursorColor = MaterialTheme.colorScheme.onSurface
                )
            )

            if (movies.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            onClick = { selectedGenreFilter = null },
                            label = { Text("Все") },
                            selected = selectedGenreFilter == null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                    items(Genre.values()) { genre ->
                        FilterChip(
                            onClick = { selectedGenreFilter = genre.displayName },
                            label = { Text(genre.displayName) },
                            selected = selectedGenreFilter == genre.displayName,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            if (displayedMovies.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (searchQuery.isNotBlank() || selectedGenreFilter != null) {
                        Image(
                            painter = painterResource(id = R.drawable.searching),
                            contentDescription = "Ничего не найдено",
                            modifier = Modifier.size(200.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Такого фильма в вашем списке нет(",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Попробуйте изменить параметры поиска или фильтра",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.home_cinema),
                            contentDescription = "Пустой список",
                            modifier = Modifier.size(200.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "У вас пока нет фильмов в списке(",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Добавьте фильмы, которые хотите посмотреть или уже посмотрели!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(
                        items = displayedMovies,
                        key = { it.id }
                    ) { movie ->
                        MovieItem(
                            movie = movie,
                            onToggleWatched = {
                                viewModel.toggleWatchedStatus(movie.id)
                            },
                            onEdit = {
                                movieToEdit = movie
                            },
                            onDelete = {
                                viewModel.deleteMovie(movie.id)
                            },
                            onRatingChanged = { rating ->
                                viewModel.updateRating(movie.id, rating)
                            },
                            onShowSnackbar = { message ->
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(message)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddEditMovieDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { newMovie ->
                viewModel.addMovie(newMovie)
                showAddDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("\"${newMovie.title}\" добавлен в список")
                }
            }
        )
    }

    if (movieToEdit != null) {
        AddEditMovieDialog(
            movie = movieToEdit,
            onDismiss = { movieToEdit = null },
            onConfirm = { updatedMovie ->
                viewModel.updateMovie(updatedMovie)
                movieToEdit = null
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("\"${updatedMovie.title}\" обновлён")
                }
            }
        )
    }

    if (showSortDialog) {
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            title = {
                Text(
                    text = "Сортировка",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        "По алфавиту" to SortType.ALPHABET,
                        "Сначала просмотренные" to SortType.WATCHED_FIRST,
                        "Сначала непросмотренные" to SortType.UNWATCHED_FIRST
                    ).forEach { (label, type) ->
                        TextButton(
                            onClick = {
                                sortType = type
                                showSortDialog = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = if (sortType == type) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label)
                                if (sortType == type) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showSortDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Закрыть")
                }
            },
            dismissButton = {},
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = {
                Text(
                    text = "Выберите тему",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(
                        "Светлая" to ThemeMode.LIGHT,
                        "Тёмная" to ThemeMode.DARK,
                        "Как в системе" to ThemeMode.SYSTEM
                    ).forEach { (label, mode) ->
                        TextButton(
                            onClick = {
                                onThemeChange(mode)
                                showThemeDialog = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = if (currentThemeMode == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label)
                                if (currentThemeMode == mode) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showThemeDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Закрыть")
                }
            },
            dismissButton = {},
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }
}