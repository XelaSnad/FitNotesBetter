package com.fitnotesbetter.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.fitnotesbetter.core.settings.AppSettings
import com.fitnotesbetter.app.data.RoomWorkoutStore
import com.fitnotesbetter.app.data.db.AppDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = RoomWorkoutStore(AppDatabase.open(applicationContext).workoutDao())
        val settingsStore = com.fitnotesbetter.app.settings.SettingsStore(applicationContext)
        setContent {
            var settings by remember { mutableStateOf(settingsStore.load()) }
            FitNotesTheme(darkTheme = settings.theme.isDark(isSystemInDarkTheme())) {
                AppRoot(store, settingsStore, settings, onSettingsChange = { settings = it })
            }
        }
    }
}
