package com.example.domain.repository

import com.example.domain.model.User
import com.example.domain.model.auth.UserInfo
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(userId: String, password: String): Result<String>
    suspend fun logout()
    suspend fun getToken(): String?
    suspend fun isLoggedIn(): Boolean
    suspend fun getCurrentUser(): User?
    fun getCurrentUserFlow(): Flow<User?>
    suspend fun saveUserToLocal(user: User)

    suspend fun getUserInfo(): Result<UserInfo>
    suspend fun logout(userId: Long): Result<String>

}
