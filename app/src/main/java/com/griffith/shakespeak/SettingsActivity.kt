package com.griffith.shakespeak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateListOf
import com.griffith.shakespeak.data.DatabaseManager
import com.griffith.shakespeak.data.HistoryItem
import com.griffith.shakespeak.data.SettingsStore
import com.griffith.shakespeak.ui.SettingsScreen
import com.griffith.shakespeak.ui.theme.ShakeSpeakTheme

class SettingsActivity : ComponentActivity() {

    private lateinit var database: DatabaseManager
    private val history = mutableStateListOf<HistoryItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val phrase = intent.getStringExtra(EXTRA_PHRASE) ?: "No phrase"
        database = DatabaseManager(this)
        // Open the notebook where the settings are saved.
        val settings = SettingsStore(this)
        // Read the saved sensitivity once, before the screen is drawn, because reading storage should not happen inside a composable.
        val saved = settings.getSensitivity()
        val savedKeepHistory = settings.getKeepHistory()
        setContent {
            ShakeSpeakTheme {
                SettingsScreen(
                    phrase = phrase,
                    savedSensitivity = saved,
                    onSensitivitySaved = { value ->
                        // When the screen gives a new value,write it in the notebook with edit, putFloat and apply.
                        settings.setSensitivity(value)
                    },
                    savedKeepHistory = savedKeepHistory,
                    onKeepHistoryChange = { settings.setKeepHistory(it) },
                    history = history,
                    onClearHistory = {
                        database.clearHistory()
                        loadHistory()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    private fun loadHistory() {
        history.clear()
        history.addAll(database.getLastHistory())
    }

    override fun onDestroy() {
        database.close()
        super.onDestroy()
    }
}