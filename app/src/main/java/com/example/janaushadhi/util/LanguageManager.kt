package com.example.janaushadhi.util

import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.*

object LanguageManager {
    private const val TAG = "LanguageManager"
    private const val PREFS_NAME = "janaushadhi_settings"
    private const val KEY_LANG = "selected_language"

    /**
     * Set the app's locale using AppCompatDelegate.
     * Recommended way to handle per-app language selection.
     */
    fun setLocale(languageCode: String) {
        try {
            if (languageCode.isBlank()) return
            
            Log.d(TAG, "setLocale: Requesting $languageCode")
            
            // Apply language via AppCompatDelegate for UI components
            val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(languageCode)
            
            // Only set if different to avoid recreation loops
            if (AppCompatDelegate.getApplicationLocales().toLanguageTags() != languageCode) {
                AppCompatDelegate.setApplicationLocales(appLocale)
            }
            
            // Also update default locale for non-UI components and legacy support
            val locale = Locale(languageCode)
            Locale.setDefault(locale)
        } catch (e: Exception) {
            Log.e(TAG, "setLocale: Failed for $languageCode", e)
        }
    }

    /**
     * Get the saved language code from SharedPreferences.
     */
    fun getSavedLanguage(context: Context): String {
        return try {
            // First check shared prefs as it is our manual source of truth
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val saved = prefs.getString(KEY_LANG, null)
            if (saved != null) return saved

            // Then check AppCompatDelegate
            val currentLocales = AppCompatDelegate.getApplicationLocales()
            if (!currentLocales.isEmpty) {
                return currentLocales.toLanguageTags().split(",")[0]
            }
            
            // Default to system locale if it matches our supported list, else English
            val systemLocale = Locale.getDefault().language
            val supported = listOf("en", "hi", "kn", "te", "ta")
            if (supported.contains(systemLocale)) systemLocale else "en"
        } catch (e: Exception) {
            Log.e(TAG, "getSavedLanguage error", e)
            "en"
        }
    }

    /**
     * Save choice to SharedPreferences for fallback and initial load.
     */
    fun saveLanguage(context: Context, languageCode: String) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_LANG, languageCode).apply()
        } catch (e: Exception) {
            Log.e(TAG, "saveLanguage error", e)
        }
    }
}
