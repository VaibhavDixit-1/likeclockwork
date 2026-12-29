package com.likeclockwork.shared.sync.ticktick

import kotlinx.serialization.Serializable

@Serializable
data class TickTickConfig(
    val clientId: String,
    val clientSecret: String,
    val redirectUri: String = "likeclockwork://ticktick-oauth",
)

@Serializable
data class TickTickTokenResponse(
    val access_token: String,
    val token_type: String? = null,
    val expires_in: Long? = null,
    val scope: String? = null,
)

@Serializable
data class TickTickProjectDto(
    val id: String,
    val name: String,
    val color: String? = null,
    val sortOrder: Long? = null,
    val closed: Boolean? = null,
    val kind: String? = null,
)

@Serializable
data class TickTickColumnDto(
    val id: String,
    val projectId: String? = null,
    val name: String,
    val sortOrder: Long? = null,
)

@Serializable
data class TickTickProjectDataDto(
    val project: TickTickProjectDto? = null,
    val tasks: List<TickTickTaskDto> = emptyList(),
    val columns: List<TickTickColumnDto> = emptyList(),
)

@Serializable
data class TickTickChecklistItemDto(
    val id: String? = null,
    val title: String,
    val status: Int? = null, // 0 = normal, 1 = completed
    val sortOrder: Long? = null,
)

@Serializable
data class TickTickTaskDto(
    val id: String? = null,
    val projectId: String,
    val title: String,
    val content: String? = null,
    val desc: String? = null,
    val isAllDay: Boolean? = null,
    val startDate: String? = null,
    val dueDate: String? = null,
    val timeZone: String? = null,
    val reminders: List<String>? = null,
    val repeatFlag: String? = null,
    val priority: Int? = null, // 0, 1, 3, 5
    val status: Int? = null, // 0 = normal, 2 = completed, -1 = won't do
    val completedTime: String? = null,
    val sortOrder: Long? = null,
    val items: List<TickTickChecklistItemDto>? = null,
    val parentId: String? = null,
    val columnId: String? = null,
    val etag: String? = null,
    val tags: List<String>? = null,
    val modifiedTime: String? = null,
    val createdTime: String? = null,
)
