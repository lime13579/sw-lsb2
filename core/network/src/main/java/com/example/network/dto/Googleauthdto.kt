package com.example.network.dto

import com.google.gson.annotations.SerializedName

/**
 * /me API 응답 DTO (서버 문서 기준)
 */
data class UserMeResponseDto(
    @SerializedName("authenticated")
    val authenticated: Boolean,

    @SerializedName("subject")
    val subject: String?,  // 이메일 또는 userId

    @SerializedName("userId")
    val userId: Long?,

    @SerializedName("name")
    val name: String?,

    @SerializedName("email")
    val email: String?,

    @SerializedName("userFound")
    val userFound: Boolean? = true
)

/**
 * 로그아웃 응답
 */
data class LogoutResponseDto(
    @SerializedName("message")
    val message: String
)