package com.griffith.shakespeak.data

import android.content.Context
import com.griffith.shakespeak.KEY_ACTIVE_PHRASE
import com.griffith.shakespeak.KEY_KEEP_HISTORY
import com.griffith.shakespeak.KEY_SENSITIVITY
import com.griffith.shakespeak.KEY_SHAKE_ON
import com.griffith.shakespeak.PREFS_NAME

// SettingsStore wraps the notebook, because the three screens can then ask it instead of repeating the same code.
class SettingsStore(context: Context) {

    // prefs opens the notebook, and MODE_PRIVATE means only this app can read it, because other apps should not see the settings.
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSensitivity(): Float {
        return prefs.getFloat(KEY_SENSITIVITY, 5f)
    }

    fun setSensitivity(value: Float) {
        prefs.edit().putFloat(KEY_SENSITIVITY, value).apply()
    }

    fun getActivePhrase(): String {
        return prefs.getString(KEY_ACTIVE_PHRASE, "I need help") ?: "I need help"
    }

    fun setActivePhrase(phrase: String) {
        prefs.edit().putString(KEY_ACTIVE_PHRASE, phrase).apply()
    }

    fun getKeepHistory(): Boolean {
        return prefs.getBoolean(KEY_KEEP_HISTORY, false)
    }

    fun setKeepHistory(value: Boolean) {
        prefs.edit().putBoolean(KEY_KEEP_HISTORY, value).apply()
    }

    fun getShakeOn(): Boolean {
        return prefs.getBoolean(KEY_SHAKE_ON, true)
    }

    fun setShakeOn(value: Boolean) {
        prefs.edit().putBoolean(KEY_SHAKE_ON, value).apply()
    }
}