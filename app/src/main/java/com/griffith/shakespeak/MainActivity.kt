package com.griffith.shakespeak

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import com.griffith.shakespeak.data.DatabaseManager
import com.griffith.shakespeak.data.SettingsStore
import com.griffith.shakespeak.sensor.ShakeDetector
import com.griffith.shakespeak.speech.Speaker
import com.griffith.shakespeak.ui.HomeScreen
import com.griffith.shakespeak.ui.theme.ShakeSpeakTheme

// MainActivity is the home screen, and it connects the helper files together, because it owns the state.
class MainActivity : ComponentActivity() {

    // lateinit means these three get their value later in onCreate, because they need the Activity to exist first.
    private lateinit var speaker: Speaker
    private lateinit var shakeDetector: ShakeDetector
    private lateinit var database: DatabaseManager

    // x, y and z hold the sensor readings, because the screen redraws when they change.
    private val x = mutableStateOf(0f)
    private val y = mutableStateOf(0f)
    private val z = mutableStateOf(0f)
    // sensorAvailable is true if the phone has an accelerometer, because otherwise the app shows a message.
    private val sensorAvailable = mutableStateOf(true)
    // shakeOn is true when the switch is on, because shakes are ignored when it is off.
    private val shakeOn = mutableStateOf(true)
    private val shakeDetected = mutableStateOf(false)
    // activePhrase is the phrase to say, and it is state so the screen updates when it changes.
    private val activePhrase = mutableStateOf("I need help")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        speaker = Speaker(this)
        database = DatabaseManager(this)

        shakeDetector = ShakeDetector(
            this,
            onShake = {
                shakeDetected.value = true
                speakPhrase()
                // After 1 second, hide the message again, without freezing the screen.
                Handler(Looper.getMainLooper()).postDelayed({ shakeDetected.value = false }, 1000)
            },
            onReading = { newX, newY, newZ ->
                x.value = newX
                y.value = newY
                z.value = newZ
            }
        )
        // If the phone has none, set sensorAvailable to false, because the screen then shows a message instead of numbers.
        sensorAvailable.value = shakeDetector.available

        // Read the saved switch position, because rotating the phone rebuilds the screen and it would reset to on.
        shakeOn.value = SettingsStore(this).getShakeOn()
        shakeDetector.enabled = shakeOn.value

        setContent {
            // Draw the Home screen inside the theme, so every screen shares the same colours.
            ShakeSpeakTheme {
                // Pass in the current values and two actions, because the activity owns the state and the screen only shows it.
                HomeScreen(
                    x.value, y.value, z.value, sensorAvailable.value,
                    shakeOn.value,
                    // When the switch changes, update the screen, the detector and the saved setting, because all three must agree.
                    { on ->
                        shakeOn.value = on
                        shakeDetector.enabled = on
                        SettingsStore(this).setShakeOn(on)
                    },
                    shakeDetected.value,
                    activePhrase.value, { speakPhrase() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()

        // Read the saved settings here, because onResume runs every time the screen comes back, so changes are picked up.
        val settings = SettingsStore(this)
        // Higher sensitivity makes the threshold lower, so a lighter shake counts.
        shakeDetector.threshold = 28f - 1.6f * settings.getSensitivity()
        // Read the saved phrase, and use "I need help" if nothing is saved yet.
        activePhrase.value = settings.getActivePhrase()

        shakeDetector.start(batteryIsLow())
    }

    override fun onPause() {
        super.onPause()
        // Stop listening when the user leaves the screen, so the sensor stops using power.
        shakeDetector.stop()
    }

    // batteryIsLow reads the battery level, and below 20 percent the app uses the slower sensor speed, because it saves power.
    private fun batteryIsLow(): Boolean {
        val intent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        if (level < 0 || scale <= 0) {
            return false
        }
        val percent = level * 100 / scale
        Log.d("ShakeSpeak", "Battery $percent%, low = ${percent < 20}")
        return percent < 20
    }

    // speakPhrase says the phrase and adds a history row only if the checkbox is ticked, because the user must choose to keep a history.
    private fun speakPhrase() {
        speaker.speak(activePhrase.value)
        if (SettingsStore(this).getKeepHistory()) {
            database.addHistory(activePhrase.value)
        }
    }

    // When the screen is closed, stop the speech and free the engine, so it does not keep using memory.
    override fun onDestroy() {
        speaker.shutdown()
        database.close()
        super.onDestroy()
    }
}