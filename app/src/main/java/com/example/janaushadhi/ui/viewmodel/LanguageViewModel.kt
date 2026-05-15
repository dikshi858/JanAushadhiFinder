package com.example.janaushadhi.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.janaushadhi.util.LanguageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {
    
    private val _currentLanguage = MutableStateFlow(LanguageManager.getSavedLanguage(context))
    val currentLanguage: StateFlow<String> = _currentLanguage

    fun changeLanguage(languageCode: String) {
        if (_currentLanguage.value != languageCode) {
            _currentLanguage.value = languageCode
            // Save to shared prefs for persistence
            LanguageManager.saveLanguage(context, languageCode)
            // Apply globally via AppCompatDelegate
            LanguageManager.setLocale(languageCode)
        }
    }
}
