package com.griffith.shakespeak.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import android.util.Log
import kotlin.math.sqrt

// ShakeDetector listens to the sensor and tells MainActivity when a shake happens, because MainActivity should not do the maths.
// onShake and onReading are two actions that MainActivity gives us, because the detector should not know about the screen.
class ShakeDetector(
    context: Context,
    private val onShake: () -> Unit,
    private val onReading: (Float, Float, Float) -> Unit
) : SensorEventListener {

    // Ask Android for the sensor manager, because it is the way to reach the phone's sensors.
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    // Get the accelerometer from the manager, because it measures how the phone is moving.
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    // available is true if the phone has the sensor, and enabled follows the switch, because shakes are ignored when it is off.
    val available = accelerometer != null
    var enabled = true
    // threshold is how hard a shake must be, and it is a var because the slider changes it.
    var threshold = 20f
    private var lastShakeTime = 0L
    // cooldownMs is how long to wait between shakes, because one shake should not speak many times.
    private val cooldownMs = 2000L
    private var lastReadingTime = 0L
    private val readingIntervalMs = 200L

    fun start(batterySaver: Boolean) {
        // Listen only if the sensor exists, because not every phone has one.
        accelerometer?.let {
            // When the battery is low, use the slower speed, because slower readings use less power.
            val delay = if (batterySaver) SensorManager.SENSOR_DELAY_NORMAL else SensorManager.SENSOR_DELAY_UI
            sensorManager.registerListener(this, it, delay)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        // Android calls this for every new reading, and we only use it if it came from the accelerometer.
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Get the time since the phone started, so the cooldown can measure the gap between shakes.
            val now = SystemClock.elapsedRealtime()

            // Send the numbers to the screen only every 200 ms, so it redraws about 5 times a second instead of about 15.
            if (now - lastReadingTime >= readingIntervalMs) {
                lastReadingTime = now
                onReading(x, y, z)
            }

            // Strength is one number for how hard the phone is pushed, and it is about 9.8 at rest because of gravity.
            val strength = sqrt(x * x + y * y + z * z)

            // The shake only counts if all three checks are true: switch on, strong enough, cooldown over.
            if (enabled && strength > threshold && now - lastShakeTime > cooldownMs) {
                // Save the time of this shake, so the cooldown can start counting.
                lastShakeTime = now
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        Log.d("ShakeSpeak", "Accuracy: $accuracy")
    }
}