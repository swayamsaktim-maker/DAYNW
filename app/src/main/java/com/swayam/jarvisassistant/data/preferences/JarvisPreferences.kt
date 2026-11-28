package com.swayam.jarvisassistant.data.preferences

import android.content.Context
import android.content.SharedPreferences

class JarvisPreferences(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun isVoiceEnabled(): Boolean {
        return prefs.getBoolean(KEY_VOICE_ENABLED, true)
    }

    fun setVoiceEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VOICE_ENABLED, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "jarvis_user_preferences"
        private const val KEY_VOICE_ENABLED = "pref_voice_announcements_enabled"
    }
}
