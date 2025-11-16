package com.example.domain.model.auth

/**
 * 로그인 사용자 정보 도메인 모델
 */
data class UserInfo(
    val userId: Long,
    val email: String?,
    val name: String?
)

/**
 * 로그인 상태
 */
data class AuthState(
    val isLoggedIn: Boolean,
    val userInfo: UserInfo? = null
)