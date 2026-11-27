package com.lifeos.app.data.remote.supabase

import com.lifeos.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseDataApi @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) {
    val configured: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    private val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val apiKey = BuildConfig.SUPABASE_ANON_KEY
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun pushTasks(session: AuthSession, tasks: List<RemoteTask>): Result<Unit> =
        push("tasks", json.encodeToString(tasks), session)

    suspend fun pushNotes(session: AuthSession, notes: List<RemoteNote>): Result<Unit> =
        push("notes", json.encodeToString(notes), session)

    suspend fun pushProjects(session: AuthSession, projects: List<RemoteProject>): Result<Unit> =
        push("projects", json.encodeToString(projects), session)

    suspend fun pushWorkItems(session: AuthSession, works: List<RemoteWorkItem>): Result<Unit> =
        push("work_items", json.encodeToString(works), session)

    suspend fun pullTasks(session: AuthSession, since: String?): Result<List<RemoteTask>> =
        pull("tasks", since, session).mapCatching {
            json.decodeFromString<List<RemoteTask>>(it)
        }

    suspend fun pullNotes(session: AuthSession, since: String?): Result<List<RemoteNote>> =
        pull("notes", since, session).mapCatching {
            json.decodeFromString<List<RemoteNote>>(it)
        }

    suspend fun pullProjects(session: AuthSession, since: String?): Result<List<RemoteProject>> =
        pull("projects", since, session).mapCatching {
            json.decodeFromString<List<RemoteProject>>(it)
        }

    suspend fun pullWorkItems(session: AuthSession, since: String?): Result<List<RemoteWorkItem>> =
        pull("work_items", since, session).mapCatching {
            json.decodeFromString<List<RemoteWorkItem>>(it)
        }

    private suspend fun push(
        table: String,
        body: String,
        session: AuthSession
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            require(configured) { "Supabase belum dikonfigurasi" }
            val request = Request.Builder()
                .url("$baseUrl/rest/v1/$table?on_conflict=id")
                .header("apikey", apiKey)
                .header("Authorization", "Bearer ${session.accessToken}")
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates,return=minimal")
                .post(body.toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException(parseError(response.code, response.body?.string()))
                }
            }
        }
    }

    private suspend fun pull(
        table: String,
        since: String?,
        session: AuthSession
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(configured) { "Supabase belum dikonfigurasi" }
            val builder = "$baseUrl/rest/v1/$table".toHttpUrl().newBuilder()
                .addQueryParameter("select", "*")
                .addQueryParameter("order", "updated_at.asc")
            if (since != null) {
                builder.addQueryParameter("updated_at", "gt.$since")
            }
            val request = Request.Builder()
                .url(builder.build())
                .header("apikey", apiKey)
                .header("Authorization", "Bearer ${session.accessToken}")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException(parseError(response.code, body))
                }
                body
            }
        }
    }

    private fun parseError(code: Int, body: String?): String {
        val parsed = runCatching {
            body?.let { json.decodeFromString(PostgrestError.serializer(), it) }
        }.getOrNull()
        return parsed?.message
            ?: parsed?.hint
            ?: "Supabase error ($code)"
    }
}
