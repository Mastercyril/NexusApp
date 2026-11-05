package com.example.nexus

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Retrofit client for Nexus memory sync and the Nexus brain chat endpoint.
 * The API key is supplied by the caller and sent only as the x-nexus-key header.
 */
class NexusSyncClient(
    private val apiKey: String,
    httpClient: OkHttpClient = defaultClient()
) {
    class AuthRejectedException : IOException("Nexus key was rejected")

    private val api: NexusApi = Retrofit.Builder()
        .baseUrl(NexusConfig.BASE_URL)
        .client(httpClient)
        .build()
        .create(NexusApi::class.java)

    suspend fun pull(user: String, since: String?): JSONObject {
        val normalized = NexusUserId.normalize(user)
        val response = api.pullSync(apiKey, normalized, since?.ifBlank { null })
        return parseForUser(response, "GET /api/sync", normalized)
    }

    suspend fun push(user: String, since: String?, memories: JSONArray, skills: JSONArray): JSONObject {
        val normalized = NexusUserId.normalize(user)
        val body = nexusPushBody(normalized, since, memories, skills)
        val response = api.pushSync(apiKey, body.toString().toRequestBody(JSON_MEDIA))
        return parseForUser(response, "POST /api/sync", normalized)
    }

    suspend fun chat(user: String, messages: JSONArray): String {
        val normalized = NexusUserId.normalize(user)
        val body = nexusChatBody(normalized, messages)
        val response = api.chat(apiKey, body.toString().toRequestBody(JSON_MEDIA))
        val json = parseForUser(response, "POST /api/chat", normalized)
        if (json.has("ok") && !json.optBoolean("ok", true) && json.optString("reply").isBlank()) {
            throw IOException(json.optString("error", "Nexus brain rejected the request").take(180))
        }
        val nested = json.optJSONObject("message")?.optString("content").orEmpty()
        val reply = json.optString("reply").ifBlank { json.optString("content") }.ifBlank { nested }
        if (reply.isBlank()) {
            throw IOException(json.optString("error", "Nexus brain returned an empty reply").take(180))
        }
        return reply
    }

    private fun parseForUser(response: Response<ResponseBody>, label: String, normalizedUser: String): JSONObject {
        val json = parse(response, label)
        requireMatchingUser(json, normalizedUser)
        return json
    }

    private fun parse(response: Response<ResponseBody>, label: String): JSONObject {
        val raw = response.body()?.string().orEmpty().ifBlank { response.errorBody()?.string().orEmpty() }
        if (response.code() == 401) throw AuthRejectedException()
        val json = runCatching { JSONObject(raw) }.getOrNull()
        if (!response.isSuccessful) {
            val message = json?.optString("error")?.take(180)?.ifBlank { null } ?: "$label failed (${response.code()})"
            throw IOException(message)
        }
        return json ?: throw IOException("$label returned a response that was not JSON")
    }

    private interface NexusApi {
        @GET("api/sync")
        suspend fun pullSync(
            @Header("x-nexus-key") key: String,
            @Query("user") user: String,
            @Query("since") since: String?
        ): Response<ResponseBody>

        @POST("api/sync")
        suspend fun pushSync(
            @Header("x-nexus-key") key: String,
            @Body body: RequestBody
        ): Response<ResponseBody>

        @POST("api/chat")
        suspend fun chat(
            @Header("x-nexus-key") key: String,
            @Body body: RequestBody
        ): Response<ResponseBody>
    }

    companion object {
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
}
