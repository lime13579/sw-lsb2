package com.example.network.dto

import com.google.gson.annotations.SerializedName

/**
 * AWS Notification Response DTO
 * 알림 응답 데이터
 */
data class AwsNotificationResponseDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("userId")
    val userId: Long,

    @SerializedName("userName")
    val userName: String,

    @SerializedName("ownScheduleId")
    val ownScheduleId: Long,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("updatedAt")
    val updatedAt: String
)

/**
 * AWS Notification Create Request DTO
 * 알림 생성 요청 데이터
 */
data class AwsNotificationCreateRequestDto(
    @SerializedName("userId")
    val userId: Long,

    @SerializedName("ownScheduleId")
    val ownScheduleId: Long
)