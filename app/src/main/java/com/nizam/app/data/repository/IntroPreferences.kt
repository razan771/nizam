package com.nizam.app.data.repository

import android.content.Context

class IntroPreferences(context: Context) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun hasSeenIntro(): Boolean = preferences.getBoolean(KEY_HAS_SEEN_INTRO, false)

    fun markIntroSeen() {
        preferences.edit().putBoolean(KEY_HAS_SEEN_INTRO, true).apply()
    }

    companion object {
        private const val PREFERENCES_NAME = "nizam_preferences"
        private const val KEY_HAS_SEEN_INTRO = "has_seen_intro"
    }
}
