package com.fitnotesbetter.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.fitnotesbetter.app.data.RoomWorkoutStore
import com.fitnotesbetter.app.data.db.AppDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = RoomWorkoutStore(AppDatabase.open(applicationContext).workoutDao())
        val settingsStore = com.fitnotesbetter.app.settings.SettingsStore(applicationContext)
        setContent {
            FitNotesTheme { AppRoot(store, settingsStore) }
        }
    }
}
