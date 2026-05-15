package com.example.janaushadhi.data.repository

import android.util.Log
import com.example.janaushadhi.domain.model.User
import com.example.janaushadhi.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    private val TAG = "AuthRepositoryImpl"

    override val currentUser: Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser == null) {
                Log.d(TAG, "AuthState: No user")
                trySend(null)
            } else {
                Log.d(TAG, "AuthState: User signed in, fetching Firestore profile: ${firebaseUser.uid}")
                // Fetch user document with extreme fallback safety
                firestore.collection("users").document(firebaseUser.uid)
                    .get()
                    .addOnSuccessListener { doc ->
                        try {
                            val user = if (doc.exists()) {
                                doc.toObject(UserDto::class.java)?.toUser(firebaseUser.uid, firebaseUser.email ?: "")
                            } else {
                                Log.w(TAG, "Firestore document does not exist for UID: ${firebaseUser.uid}")
                                User(firebaseUser.uid, firebaseUser.displayName ?: "User", firebaseUser.email ?: "")
                            }
                            Log.d(TAG, "AuthFlow: Emitting user profile")
                            trySend(user)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing UserDto, using fallback", e)
                            trySend(User(firebaseUser.uid, firebaseUser.displayName ?: "User", firebaseUser.email ?: ""))
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Firestore fetch failed (Check if Firestore is enabled in console)", e)
                        // Fallback: Use basic firebase info so app can continue
                        trySend(User(firebaseUser.uid, firebaseUser.displayName ?: "User", firebaseUser.email ?: ""))
                    }
            }
        }
        auth.addAuthStateListener(listener)
        awaitClose { 
            Log.d(TAG, "AuthFlow: Closing listener")
            auth.removeAuthStateListener(listener) 
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun login(email: String, pass: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Login attempt: $email")
            val result = auth.signInWithEmailAndPassword(email, pass).await()
            val firebaseUser = result.user ?: throw Exception("Auth failed: Firebase user is null")
            
            // Wait for firestore data
            val doc = firestore.collection("users").document(firebaseUser.uid).get().await()
            val user = if (doc.exists()) {
                doc.toObject(UserDto::class.java)?.toUser(firebaseUser.uid, email)
                    ?: User(firebaseUser.uid, firebaseUser.displayName ?: "User", email)
            } else {
                User(firebaseUser.uid, firebaseUser.displayName ?: "User", email)
            }
            
            Log.d(TAG, "Login success: ${user.uid}")
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Login failure", e)
            Result.failure(e)
        }
    }

    override suspend fun register(name: String, email: String, pass: String, role: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Register attempt: $email")
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            val firebaseUser = result.user ?: throw Exception("Registration failed: User creation null")

            val userDto = UserDto(name = name, role = role)
            firestore.collection("users").document(firebaseUser.uid).set(userDto).await()
            
            val user = User(firebaseUser.uid, name, email, role)
            Log.d(TAG, "Register success: ${user.uid}")
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Register failure", e)
            Result.failure(e)
        }
    }

    override suspend fun logout() = withContext(Dispatchers.IO) {
        Log.d(TAG, "Logging out user")
        auth.signOut()
    }

    override suspend fun resetPassword(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

data class UserDto(
    val name: String = "",
    val role: String = "USER",
    val profileImage: String? = null
) {
    fun toUser(uid: String, email: String) = User(uid, name, email, role, profileImage)
}
