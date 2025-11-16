package com.example.data.repository

import com.example.domain.model.User
import com.example.domain.model.auth.UserInfo
import com.example.domain.repository.AuthRepository
import com.example.network.api.AuthApiService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * AuthRepository 구현체
 *
 * 서버의 /me, /logout API를 호출합니다.
 */
class AuthRepositoryImpl @Inject constructor(
    private val apiService: AuthApiService
) : AuthRepository {
    override suspend fun login(
        userId: String,
        password: String,
    ): Result<String> {
        TODO("Not yet implemented")
    }

    override suspend fun logout() {
        TODO("Not yet implemented")
    }

    override suspend fun getToken(): String? {
        TODO("Not yet implemented")
    }

    override suspend fun isLoggedIn(): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun getCurrentUser(): User? {
        TODO("Not yet implemented")
    }

    override fun getCurrentUserFlow(): Flow<User?> {
        TODO("Not yet implemented")
    }

    override suspend fun saveUserToLocal(user: User) {
        TODO("Not yet implemented")
    }

    override suspend fun getUserInfo(): Result<UserInfo> {
        return try {
            val response = apiService.getCurrentUser()

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!

                // 인증 성공 + 사용자 정보 있음
                if (body.authenticated && body.userId != null) {
                    Result.success(
                        UserInfo(
                            userId = body.userId!!,
                            email = body.email,
                            name = body.name
                        )
                    )
                } else {
                    Result.failure(Exception("Not authenticated"))
                }
            } else {
                Result.failure(Exception("Failed to get user info: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.message}", e))
        }
    }

    override suspend fun logout(userId: Long): Result<String> {
        return try {
            val response = apiService.logout(userId)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.message)
            } else {
                Result.failure(Exception("Logout failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.message}", e))
        }
    }
}