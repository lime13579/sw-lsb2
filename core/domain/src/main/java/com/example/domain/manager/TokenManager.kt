package com.example.domain.manager

/**
 * 토큰 관리 인터페이스
 *
 * JWT Access Token을 저장하고 관리합니다.
 */
interface TokenManager {
    /**
     * JWT 토큰 저장
     *
     * @param token JWT Access Token
     */
    suspend fun saveToken(token: String)

    /**
     * 저장된 JWT 토큰 조회
     *
     * @return JWT Access Token (없으면 null)
     */
    suspend fun getAccessToken(): String?

    /**
     * 저장된 토큰 삭제 (로그아웃 시)
     */
    suspend fun clearToken()

    /**
     * 로그인 상태 확인
     *
     * @return 토큰이 있으면 true
     */
    suspend fun isLoggedIn(): Boolean
}