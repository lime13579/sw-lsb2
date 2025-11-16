package com.example.network.interceptor

import com.example.domain.manager.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * JWT 토큰 자동 주입 Interceptor
 *
 * 모든 API 요청에 자동으로 Authorization 헤더를 추가합니다.
 */
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // 토큰이 필요 없는 요청 (OAuth2 시작 등)
        if (request.url.encodedPath.contains("/oauth2/")) {
            return chain.proceed(request)
        }

        // 토큰 가져오기
        val token = runBlocking {
            tokenManager.getAccessToken()
        }

        // 토큰이 있으면 Authorization 헤더 추가
        val newRequest = if (token != null) {
            request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }

        return chain.proceed(newRequest)
    }
}