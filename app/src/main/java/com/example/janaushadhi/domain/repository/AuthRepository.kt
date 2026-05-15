package com.example.janaushadhi.domain.repository

import com.example.janaushadhi.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<User?>
    suspend fun login(email: String, pass: String): Result<User>
    suspend fun register(name: String, email: String, pass: String, role: String): Result<User>
    suspend fun logout()
    suspend fun resetPassword(email: String): Result<Unit>
}
