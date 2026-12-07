package com.griffith.shakespeak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateListOf
import com.griffith.shakespeak.data.DatabaseManager
import com.griffith.shakespeak.data.Phrase
import com.griffith.shakespeak.data.SettingsStore
import com.griffith.shakespeak.ui.PhrasesScreen
import com.griffith.shakespeak.ui.theme.ShakeSpeakTheme

//opens the envelope home sent
class PhrasesActivity : ComponentActivity() {

    private lateinit var database: DatabaseManager
    // phrases holds the list from the database, and it is state so the screen redraws when the list changes.
    private val phrases = mutableStateListOf<Phrase>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //deals with null sends back 'no phrases'
        val phrase = intent.getStringExtra(EXTRA_PHRASE) ?: "No phrase"
        database = DatabaseManager(this)
        setContent {
            ShakeSpeakTheme {
                PhrasesScreen(
                    phrase,
                    phrases,
                    onAdd = { text ->
                        database.addPhrase(text)
                        loadPhrases()
                    },
                    onEdit = { id, text ->
                        database.updatePhrase(id, text)
                        loadPhrases()
                    },
                    onDelete = { id ->
                        database.deletePhrase(id)
                        loadPhrases()
                    },
                    onUsePhrase = { chosen ->
                        // Save the chosen phrase in the notebook under KEY_ACTIVE_PHRASE, because Home reads it in onResume.
                        SettingsStore(this).setActivePhrase(chosen)
                    }
                )
            }
        }
    }

    // Load the phrases in onResume, because it runs every time the screen comes back, so the list is always fresh.
    override fun onResume() {
        super.onResume()
        loadPhrases()
    }

    // loadPhrases refills the list from the database, because the database is the one place that holds the real data.
    private fun loadPhrases() {
        phrases.clear()
        phrases.addAll(database.getAllPhrases())
    }

    override fun onDestroy() {
        database.close()
        super.onDestroy()
    }
}