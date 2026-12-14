package com.fitnotesbetter.app.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.fitnotesbetter.core.settings.AppSettings
import com.fitnotesbetter.app.data.RoomWorkoutStore
import com.fitnotesbetter.app.data.db.AppDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15 draws edge to edge, so content must stay clear of the status bar and gesture bar.
        enableEdgeToEdge()
        val store = RoomWorkoutStore(AppDatabase.open(applicationContext).workoutDao())
        val settingsStore = com.fitnotesbetter.app.settings.SettingsStore(applicationContext)
        setContent {
            var settings by remember { mutableStateOf(settingsStore.load()) }
            FitNotesTheme(darkTheme = settings.theme.isDark(isSystemInDarkTheme())) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    AppRoot(store, settingsStore, settings, onSettingsChange = { settings = it })
                }
            }
        }
    }
}
