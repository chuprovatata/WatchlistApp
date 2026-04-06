package com.chuprovatata.watchlistapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.datastore.preferences.preferencesDataStore
import com.chuprovatata.watchlistapp.data.MovieRepository
import com.chuprovatata.watchlistapp.data.PreferencesManager
import com.chuprovatata.watchlistapp.ui.MovieScreen
import com.chuprovatata.watchlistapp.ui.MovieViewModel
import com.chuprovatata.watchlistapp.ui.theme.ThemeMode
import com.chuprovatata.watchlistapp.ui.theme.ThemePreferences
import com.chuprovatata.watchlistapp.ui.theme.WatchlistAppTheme
import com.google.gson.Gson
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "theme_prefs")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val preferencesManager = PreferencesManager(applicationContext, Gson())
        val repository = MovieRepository(preferencesManager)
        val viewModel = MovieViewModel(repository)

        val themePrefs = ThemePreferences(applicationContext.dataStore)

        setContent {
            val scope = rememberCoroutineScope()
            var themeMode by remember { mutableStateOf(ThemeMode.SYSTEM) }

            LaunchedEffect(Unit) {
                themeMode = themePrefs.getThemeMode()
            }

            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            WatchlistAppTheme(
                darkTheme = darkTheme
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MovieScreen(
                        viewModel = viewModel,
                        currentThemeMode = themeMode,
                        onThemeChange = { newMode ->
                            scope.launch {
                                themePrefs.saveThemeMode(newMode)
                                themeMode = newMode
                            }
                        }
                    )
                }
            }
        }
    }
}