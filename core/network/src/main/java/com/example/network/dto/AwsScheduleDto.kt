package com.example.network.dto

import com.google.gson.annotations.SerializedName

/**
 * AWS Schedule Response DTO
 * 일정 응답 데이터
 */
data class AwsScheduleResponseDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("userId")
    val userId: Long,

    @SerializedName("priority")
    val priority: String,

    @SerializedName("schedulePurpose")
    val schedulePurpose: String,

    @SerializedName("scheduleContent")
    val scheduleContent: String,

    @SerializedName("scheduleStart")
    val scheduleStart: String,

    @SerializedName("scheduleEnd")
    val scheduleEnd: String,

    @SerializedName("issueId")
    val issueId: Long,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("updatedAt")
    val updatedAt: String
)

/**
 * AWS Schedule Create Request DTO
 * 일정 생성 요청 데이터
 */
data class AwsScheduleCreateRequestDto(
    @SerializedName("userId")
    val userId: Long,

    @SerializedName("priority")
    val priority: String,

    @SerializedName("schedulePurpose")
    val schedulePurpose: String,

    @SerializedName("scheduleContent")
    val scheduleContent: String,

    @SerializedName("scheduleStart")
    val scheduleStart: String,

    @SerializedName("scheduleEnd")
    val scheduleEnd: String,

    @SerializedName("issueId")
    val issueId: Long
)