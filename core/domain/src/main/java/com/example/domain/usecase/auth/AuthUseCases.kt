package com.example.domain.usecase.auth

import com.example.domain.manager.TokenManager
import com.example.domain.model.auth.UserInfo
import com.example.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * 로그인 상태 확인 UseCase
 *
 * 앱 시작 시 토큰이 있으면 사용자 정보를 조회합니다.
 */
class CheckLoginStatusUseCase @Inject constructor(
    private val tokenManager: TokenManager,
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): Result<UserInfo?> {
        return if (tokenManager.isLoggedIn()) {
            repository.getUserInfo()
        } else {
            Result.success(null)
        }
    }
}

/**
 * 로그아웃 UseCase
 *
 * 서버에 로그아웃 요청을 보내고 로컬 토큰을 삭제합니다.
 */
class LogoutUseCase @Inject constructor(
    private val repository: AuthRepository,
    private val tokenManager: TokenManager
) {
    suspend operator fun invoke(userId: Long): Result<String> {
        return repository.logout(userId).also {
            // 성공 여부와 관계없이 로컬 토큰 삭제
            tokenManager.clearToken()
        }
    }
}

/**
 * JWT 토큰 저장 UseCase
 *
 * Deep Link로부터 받은 JWT를 저장합니다.
 */
class SaveTokenUseCase @Inject constructor(
    private val tokenManager: TokenManager
) {
    suspend operator fun invoke(token: String) {
        tokenManager.saveToken(token)
    }
}