package com.griffith.shakespeak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.griffith.shakespeak.data.SettingsStore
import com.griffith.shakespeak.ui.PhrasesScreen
import com.griffith.shakespeak.ui.theme.ShakeSpeakTheme

//opens the envelope home sent
class PhrasesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //deals with null sends back 'no phrases'
        val phrase = intent.getStringExtra(EXTRA_PHRASE) ?: "No phrase"
        setContent {
            ShakeSpeakTheme {
                PhrasesScreen(phrase) { chosen ->
                    // Save the chosen phrase in the notebook under KEY_ACTIVE_PHRASE, because Home reads it in onResume.
                    SettingsStore(this).setActivePhrase(chosen)
                }
            }
        }
    }
}