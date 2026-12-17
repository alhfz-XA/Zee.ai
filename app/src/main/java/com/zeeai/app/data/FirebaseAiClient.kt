package com.zeeai.app.data

import com.google.firebase.auth.FirebaseAuth
import com.zeeai.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class FirebaseAiClient(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    private suspend fun fetchIdToken(forceRefresh: Boolean = false): String {
        val user = auth.currentUser ?: throw IllegalStateException("User not signed in")
        val result = user.getIdToken(forceRefresh).await()
        return result.token ?: throw IllegalStateException("Failed to obtain Firebase ID token")
    }

    suspend fun fetchAvailableModels(): List<AiModelOption> = withContext(Dispatchers.IO) {
        val body = executeAuthedRequest(
            endpoint = "/listModels",
            method = "GET",
            jsonBody = null
        )
        json.decodeFromString<List<AiModelOption>>(body)
    }

    suspend fun sendChat(requestPayload: AiChatRequest): AiChatResponse = withContext(Dispatchers.IO) {
        val body = executeAuthedRequest(
            endpoint = "/chat",
            method = "POST",
            jsonBody = json.encodeToString(requestPayload)
        )
        json.decodeFromString<AiChatResponse>(body)
    }

    private suspend fun executeAuthedRequest(
        endpoint: String,
        method: String,
        jsonBody: String?
    ): String {
        var token = fetchIdToken(forceRefresh = false)
        var response = performCall(endpoint, method, jsonBody, token)

        // Auto-refresh token once on 401
        if (response.code == 401) {
            response.close()
            token = fetchIdToken(forceRefresh = true)
            response = performCall(endpoint, method, jsonBody, token)
        }

        response.use { res ->
            val responseText = res.body?.string().orEmpty()
            if (!res.isSuccessful) {
                throw IllegalStateException("Server error ${res.code}: $responseText")
            }
            return responseText
        }
    }

    private fun performCall(
        endpoint: String,
        method: String,
        jsonBody: String?,
        token: String
    ): okhttp3.Response {
        val builder = Request.Builder()
            .url("${BuildConfig.FUNCTIONS_BASE_URL}$endpoint")
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Content-Type", "application/json")

        if (method == "POST") {
            val mediaType = "application/json; charset=utf-8".toMediaType()
            builder.post((jsonBody ?: "{}").toRequestBody(mediaType))
        } else {
            builder.get()
        }
        return httpClient.newCall(builder.build()).execute()
    }
}
