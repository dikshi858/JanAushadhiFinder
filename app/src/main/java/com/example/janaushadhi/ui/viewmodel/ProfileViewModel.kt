package com.example.janaushadhi.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    
    private val _userName = MutableStateFlow(prefs.getString("user_name", "User") ?: "User")
    val userName: StateFlow<String> = _userName

    private val _userEmail = MutableStateFlow(prefs.getString("user_email", "user@example.com") ?: "user@example.com")
    val userEmail: StateFlow<String> = _userEmail

    fun updateProfile(name: String, email: String) {
        _userName.value = name
        _userEmail.value = email
        prefs.edit().putString("user_name", name).putString("user_email", email).apply()
    }
}
