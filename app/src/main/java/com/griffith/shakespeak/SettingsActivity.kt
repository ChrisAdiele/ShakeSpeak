package com.griffith.shakespeak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.griffith.shakespeak.data.SettingsStore
import com.griffith.shakespeak.ui.SettingsScreen
import com.griffith.shakespeak.ui.theme.ShakeSpeakTheme

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val phrase = intent.getStringExtra(EXTRA_PHRASE) ?: "No phrase"
        // Open the notebook where the settings are saved.
        val settings = SettingsStore(this)
        // Read the saved sensitivity once, before the screen is drawn, because reading storage should not happen inside a composable.
        val saved = settings.getSensitivity()
        setContent {
            ShakeSpeakTheme {
                SettingsScreen(phrase, saved) { value ->
                    // When the screen gives a new value,write it in the notebook with edit, putFloat and apply.
                    settings.setSensitivity(value)
                }
            }
        }
    }
}