package com.example.janaushadhi.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.janaushadhi.domain.model.User
import com.example.janaushadhi.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val TAG = "AuthViewModel"
    private val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing: StateFlow<Boolean> = _isInitializing

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        Log.d(TAG, "Initializing AuthViewModel")
        repository.currentUser
            .onEach { user -> 
                Log.d(TAG, "Current user updated: ${user?.uid ?: "null"}")
                _currentUser.value = user
                _isInitializing.value = false
                if (user != null) {
                    cacheUserData(user)
                }
            }
            .catch { e ->
                Log.e(TAG, "Error in auth flow", e)
                _isInitializing.value = false
            }
            .launchIn(viewModelScope)
    }

    private fun cacheUserData(user: User) {
        try {
            prefs.edit().apply {
                putString("user_name", user.name)
                putString("user_email", user.email)
                putString("user_role", user.role)
                apply()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to cache user data", e)
        }
    }

    fun login(email: String, pass: String) {
        if (_authState.value is AuthState.Loading) return
        
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            repository.login(email.trim(), pass.trim())
                .onSuccess { user ->
                    Log.d(TAG, "Login success: ${user.uid}")
                    _currentUser.value = user
                    cacheUserData(user)
                    _authState.value = AuthState.Success
                }
                .onFailure { 
                    Log.e(TAG, "Login failure", it)
                    _authState.value = AuthState.Error(it.localizedMessage ?: "Login failed") 
                }
        }
    }

    fun register(name: String, email: String, pass: String, role: String) {
        if (_authState.value is AuthState.Loading) return
        
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            repository.register(name, email, pass, role)
                .onSuccess { user ->
                    Log.d(TAG, "Register success in VM")
                    _authState.value = AuthState.Success
                }
                .onFailure { 
                    Log.e(TAG, "Register failure in VM", it)
                    _authState.value = AuthState.Error(it.localizedMessage ?: "Registration failed") 
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            Log.d(TAG, "Logout initiated")
            repository.logout()
            _currentUser.value = null
            prefs.edit().clear().apply()
        }
    }

    fun resetState() {
        Log.d(TAG, "Resetting auth state to Idle")
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}
