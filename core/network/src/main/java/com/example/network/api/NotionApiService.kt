package com.example.network.api

import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Header
import retrofit2.http.Body
import com.google.gson.annotations.SerializedName

interface NotionApiService {

    @POST("v1/databases/{database_id}/query")
    suspend fun queryDatabase(
        @Path("database_id") databaseId: String,
        @Header("Authorization") token: String,
        @Header("Notion-Version") version: String = "2024-05-17",
        @Body body: QueryRequest = QueryRequest()  // 🆕 구체적인 클래스로 변경
    ): NotionQueryResponse
}

// 🆕 QueryRequest 클래스 추가
data class QueryRequest(
    @SerializedName("page_size")
    val pageSize: Int = 100
)

data class NotionQueryResponse(
    @SerializedName("results")
    val results: List<NotionPage> = emptyList()
)

data class NotionPage(
    @SerializedName("id")
    val id: String,
    @SerializedName("properties")
    val properties: Map<String, NotionProperty> = emptyMap()
)

data class NotionProperty(
    @SerializedName("type")
    val type: String,
    @SerializedName("title")
    val title: List<TextContent>? = null,
    @SerializedName("date")
    val date: NotionDate? = null
)

data class TextContent(
    @SerializedName("plain_text")
    val plainText: String
)

data class NotionDate(
    @SerializedName("start")
    val start: String,
    @SerializedName("end")
    val end: String? = null
)
