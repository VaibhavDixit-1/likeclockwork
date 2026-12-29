package com.likeclockwork.shared.sync.ticktick

import com.likeclockwork.shared.sync.RateLimitException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

internal class TickTickApi {

    private val baseUrl = "https://api.ticktick.com/open/v1"
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        explicitNulls = false
    }

    suspend fun getProjects(token: String): List<TickTickProjectDto> {
        val body = request("GET", "/project", token)
        return json.decodeFromString(body)
    }

    suspend fun getProjectData(token: String, projectId: String): TickTickProjectDataDto {
        val body = request("GET", "/project/$projectId/data", token)
        return json.decodeFromString(body)
    }

    suspend fun getTaskOrNull(token: String, projectId: String, taskId: String): TickTickTaskDto? {
        return try {
            val body = request("GET", "/project/$projectId/task/$taskId", token)
            json.decodeFromString<TickTickTaskDto>(body)
        } catch (e: HttpNotFoundException) {
            null
        }
    }

    suspend fun createTask(token: String, dto: TickTickTaskDto): TickTickTaskDto {
        val body = request("POST", "/task", token, json.encodeToString(dto))
        return json.decodeFromString(body)
    }

    suspend fun updateTask(token: String, taskId: String, dto: TickTickTaskDto): TickTickTaskDto {
        val body = request("POST", "/task/$taskId", token, json.encodeToString(dto))
        return json.decodeFromString(body)
    }

    suspend fun completeTask(token: String, projectId: String, taskId: String) {
        request("POST", "/project/$projectId/task/$taskId/complete", token, "")
    }

    suspend fun deleteTask(token: String, projectId: String, taskId: String) {
        request("DELETE", "/project/$projectId/task/$taskId", token)
    }

    private suspend fun request(
        method: String,
        path: String,
        token: String,
        jsonBody: String? = null,
    ): String = withContext(Dispatchers.IO) {
        val conn = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/json")
            if (jsonBody != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
        }
        if (jsonBody != null) {
            conn.outputStream.use { it.write(jsonBody.toByteArray(Charsets.UTF_8)) }
        }
        val status = conn.responseCode
        if (status == 429) {
            val retryAfter = conn.getHeaderField("Retry-After")?.toIntOrNull() ?: 60
            throw RateLimitException(retryAfter)
        }
        if (status == 404) {
            throw HttpNotFoundException(path)
        }
        val response = (if (status in 200..299) conn.inputStream else conn.errorStream)
            ?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (status !in 200..299) {
            error("TickTick API $method $path failed ($status): $response")
        }
        response
    }

    private class HttpNotFoundException(path: String) : Exception("404: $path")
}
