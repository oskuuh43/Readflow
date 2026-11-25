package com.oskuuh43.readflow

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import com.oskuuh43.readflow.data.preferences.ReadingPreferences
import com.oskuuh43.readflow.data.preferences.ReadingPreferencesRepository
import com.oskuuh43.readflow.ui.theme.ReadflowTheme

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            // Used for saving reading preferences so changes are reflected in the UI
            val preferencesRepository = remember {
                ReadingPreferencesRepository(applicationContext)
            }

            val readingPreferences by preferencesRepository.preferences
                .collectAsState(initial = ReadingPreferences())

            // Apply selected theme to the app
            ReadflowTheme(theme = readingPreferences.theme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ReadflowApp()
                }
            }
        }
    }
}
