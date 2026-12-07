package com.griffith.shakespeak.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.griffith.shakespeak.EXTRA_PHRASE
import com.griffith.shakespeak.PhrasesActivity
import com.griffith.shakespeak.R
import com.griffith.shakespeak.SettingsActivity
import com.griffith.shakespeak.ui.components.ScreenTitle

@Composable
fun HomeScreen(
    x: Float, y: Float, z: Float, sensorAvailable: Boolean,
    shakeOn: Boolean, onShakeOnChange: (Boolean) -> Unit, shakeDetected: Boolean,
    activePhrase: String, onSpeak: () -> Unit
)  {
    // the Switch state now lives in MainActivity
    val context = LocalContext.current // this is to open another screen
    val switchDescription = stringResource(R.string.shake_detection_switch)

    //background styling
    Surface(modifier = Modifier.fillMaxSize()) {
        //top to bottom styling
        Column(
            modifier = Modifier

                .fillMaxSize()
                .statusBarsPadding() //keeps the content below the clock and battery bar
                .padding(24.dp), //space around the edges
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            ScreenTitle(stringResource(R.string.home_title))
            Text(stringResource(R.string.active_phrase_label))
            Text("\"$activePhrase\"", fontSize = 32.sp, fontWeight = FontWeight.Medium)

            //this puts the label and on and off switch side by side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.shake_detection))
                Switch(
                    checked = shakeOn,
                    onCheckedChange = onShakeOnChange,
                    modifier = Modifier.semantics { contentDescription = switchDescription }
                )
            }
            //Speak now button
            Button(
                onClick = onSpeak,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
            ) {
                Text(stringResource(R.string.speak_now), fontSize = 24.sp)
            }
            // live sensor readout (shows the accelerometer working)
            if (sensorAvailable) {
                Text("x: ${"%.2f".format(x)}  y: ${"%.2f".format(y)}  z: ${"%.2f".format(z)}")
            } else {
                Text(stringResource(R.string.no_accelerometer))
            }
            if (shakeDetected) {
                Text(stringResource(R.string.shake_detected))
            }
            //  Phrases  button
            Button(onClick = {
                //  explicit intent names the exact screen to open
                val intent = Intent(context, PhrasesActivity::class.java)
                intent.putExtra(EXTRA_PHRASE, activePhrase)  // put the phrase in the envelope
                context.startActivity(intent)
            }) {
                Text(stringResource(R.string.phrases))
            }

            //Settings button
            Button(onClick = {
                //  explicit intent names the exact screen to open
                val intent = Intent(context, SettingsActivity::class.java)
                intent.putExtra(EXTRA_PHRASE, activePhrase)
                context.startActivity(intent)
            }) {
                Text(stringResource(R.string.settings))
            }
        }
    }
}

@Preview(showBackground = true) // allows to show screen in the design view tab without the emulator
@Composable
fun HomeScreenPreview() {
    HomeScreen(0f, 9.8f, 0f, true, true, {}, false, "I need help", {})
}