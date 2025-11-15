package com.example.network.dto

import com.google.gson.annotations.SerializedName

/**
 * AWS User Response DTO
 * 사용자 응답 데이터
 */
data class AwsUserResponseDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("name")
    val name: String,

    @SerializedName("userId")
    val userId: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("interlockEmail")
    val interlockEmail: String?
)

/**
 * AWS User Create Request DTO
 * 사용자 생성 요청 데이터
 */
data class AwsUserCreateRequestDto(
    @SerializedName("name")
    val name: String,

    @SerializedName("userId")
    val userId: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("interlockEmail")
    val interlockEmail: String?
)