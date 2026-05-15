package com.example.janaushadhi

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.janaushadhi.ui.MainApp
import com.example.janaushadhi.ui.theme.JanAushadhiTheme
import com.example.janaushadhi.ui.viewmodel.LanguageViewModel
import com.example.janaushadhi.ui.viewmodel.ThemeViewModel
import com.example.janaushadhi.util.LocaleHelper
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private val themeViewModel: ThemeViewModel by viewModels()
    private val languageViewModel: LanguageViewModel by viewModels()

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun attachBaseContext(newBase: Context) {
        // Ensure LocaleHelper correctly wraps the context with the saved locale
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: START")
        
        try {
            setContent {
                val isDarkMode by themeViewModel.isDarkMode.collectAsState()
                
                JanAushadhiTheme(darkTheme = isDarkMode) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        MainApp(themeViewModel, languageViewModel)
                    }
                }
            }
            Log.d(TAG, "onCreate: setContent complete")
        } catch (e: Exception) {
            Log.e(TAG, "FATAL error in MainActivity.onCreate", e)
        }
    }
}
