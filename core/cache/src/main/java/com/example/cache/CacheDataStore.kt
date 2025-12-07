package com.example.cache

import android.content.SharedPreferences
import androidx.core.content.edit

class CacheDataStore(
    private val sharedPreferences: SharedPreferences
) : Cache {
    companion object {
        private const val THEME_KEY = "THEME_KEY"
        private const val AMOUNT_KEY = "AMOUNT_KEY"
        private const val DURATION_KEY = "DURATION_KEY"
    }

    override fun loadTheme(): Int {
        return sharedPreferences.getInt(THEME_KEY, 0)
    }

    override fun getAmount(): Float {
        return sharedPreferences.getFloat(AMOUNT_KEY, 5000.0F)
    }

    override fun getDuration(): Int {
        return sharedPreferences.getInt(DURATION_KEY, 7)
    }

    override fun saveAmount(amount: Float) {
        sharedPreferences.edit { putFloat(AMOUNT_KEY, amount) }
    }

    override fun saveDuration(duration: Int) {
        sharedPreferences.edit { putInt(DURATION_KEY, duration) }
    }

    override fun saveTheme(theme: Int) {
        sharedPreferences.edit { putInt(THEME_KEY, theme) }
    }

}