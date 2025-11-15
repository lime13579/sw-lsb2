package com.example.network.dto

import com.google.gson.annotations.SerializedName

/**
 * AWS Issue Response DTO
 * 이슈 응답 데이터
 */
data class AwsIssueResponseDto(
    @SerializedName("id")
    val id: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("type")
    val type: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("priority")
    val priority: String,

    @SerializedName("importance")
    val importance: String,

    @SerializedName("assigneeId")
    val assigneeId: String,

    @SerializedName("assigneeName")
    val assigneeName: String,

    @SerializedName("reporterId")
    val reporterId: String,

    @SerializedName("reporterName")
    val reporterName: String,

    @SerializedName("createdDate")
    val createdDate: String,

    @SerializedName("dueDate")
    val dueDate: String,

    @SerializedName("updateDate")
    val updateDate: String?,

    @SerializedName("repository")
    val repository: String,

    @SerializedName("projectNo")
    val projectNo: String
)

/**
 * AWS Issue Create Request DTO
 * 이슈 생성 요청 데이터
 */
data class AwsIssueCreateRequestDto(
    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("type")
    val type: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("priority")
    val priority: String,

    @SerializedName("importance")
    val importance: String,

    @SerializedName("assigneeId")
    val assigneeId: String,

    @SerializedName("assigneeName")
    val assigneeName: String,

    @SerializedName("reporterId")
    val reporterId: String,

    @SerializedName("reporterName")
    val reporterName: String,

    @SerializedName("dueDate")
    val dueDate: String,

    @SerializedName("repository")
    val repository: String,

    @SerializedName("projectNo")
    val projectNo: String
)