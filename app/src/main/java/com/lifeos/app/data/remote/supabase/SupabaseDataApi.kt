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

    // PostgREST bulk upsert requires every object in the array to have the same
    // keys. Encode defaults so nullable/default fields are never omitted.
    private val pushJson = Json(from = json) {
        encodeDefaults = true
    }

    suspend fun pushTasks(session: AuthSession, tasks: List<RemoteTask>): Result<Unit> =
        push("tasks", pushJson.encodeToString(tasks), session)

    suspend fun pushNotes(session: AuthSession, notes: List<RemoteNote>): Result<Unit> =
        push("notes", pushJson.encodeToString(notes), session)

    suspend fun pushProjects(session: AuthSession, projects: List<RemoteProject>): Result<Unit> =
        push("projects", pushJson.encodeToString(projects), session)

    suspend fun pushWorkItems(session: AuthSession, works: List<RemoteWorkItem>): Result<Unit> =
        push("work_items", pushJson.encodeToString(works), session)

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

    suspend fun pushMilestones(session: AuthSession, milestones: List<RemoteMilestone>): Result<Unit> =
        push("work_milestones", pushJson.encodeToString(milestones), session)

    suspend fun pullMilestones(session: AuthSession, since: String?): Result<List<RemoteMilestone>> =
        pull("work_milestones", since, session).mapCatching {
            json.decodeFromString<List<RemoteMilestone>>(it)
        }

    suspend fun pushCalendarEvents(
        session: AuthSession,
        events: List<RemoteCalendarEvent>
    ): Result<Unit> = push("calendar_events", pushJson.encodeToString(events), session)

    suspend fun pullCalendarEvents(
        session: AuthSession,
        since: String?
    ): Result<List<RemoteCalendarEvent>> =
        pull("calendar_events", since, session).mapCatching {
            json.decodeFromString<List<RemoteCalendarEvent>>(it)
        }

    suspend fun pushImportantDates(
        session: AuthSession,
        dates: List<RemoteImportantDate>
    ): Result<Unit> = push("important_dates", pushJson.encodeToString(dates), session)

    suspend fun pullImportantDates(
        session: AuthSession,
        since: String?
    ): Result<List<RemoteImportantDate>> =
        pull("important_dates", since, session).mapCatching {
            json.decodeFromString<List<RemoteImportantDate>>(it)
        }

    suspend fun pushTransactions(
        session: AuthSession,
        transactions: List<RemoteTransaction>
    ): Result<Unit> = push("transactions", pushJson.encodeToString(transactions), session)

    suspend fun pullTransactions(
        session: AuthSession,
        since: String?
    ): Result<List<RemoteTransaction>> =
        pull("transactions", since, session).mapCatching {
            json.decodeFromString<List<RemoteTransaction>>(it)
        }

    suspend fun pushLearningTracks(
        session: AuthSession,
        tracks: List<RemoteLearningTrack>
    ): Result<Unit> = push("learning_tracks", pushJson.encodeToString(tracks), session)

    suspend fun pullLearningTracks(
        session: AuthSession,
        since: String?
    ): Result<List<RemoteLearningTrack>> =
        pull("learning_tracks", since, session).mapCatching {
            json.decodeFromString<List<RemoteLearningTrack>>(it)
        }

    suspend fun pushJobApplications(
        session: AuthSession,
        applications: List<RemoteJobApplication>
    ): Result<Unit> = push("job_applications", pushJson.encodeToString(applications), session)

    suspend fun pullJobApplications(
        session: AuthSession,
        since: String?
    ): Result<List<RemoteJobApplication>> =
        pull("job_applications", since, session).mapCatching {
            json.decodeFromString<List<RemoteJobApplication>>(it)
        }

    suspend fun pushApplicationEvents(
        session: AuthSession,
        events: List<RemoteApplicationEvent>
    ): Result<Unit> = push("application_events", pushJson.encodeToString(events), session)

    suspend fun pullApplicationEvents(
        session: AuthSession,
        since: String?
    ): Result<List<RemoteApplicationEvent>> =
        pull("application_events", since, session).mapCatching {
            json.decodeFromString<List<RemoteApplicationEvent>>(it)
        }

    suspend fun pushStockHoldings(
        session: AuthSession,
        holdings: List<RemoteStockHolding>
    ): Result<Unit> = push("stock_holdings", pushJson.encodeToString(holdings), session)

    suspend fun pullStockHoldings(
        session: AuthSession,
        since: String?
    ): Result<List<RemoteStockHolding>> =
        pull("stock_holdings", since, session).mapCatching {
            json.decodeFromString<List<RemoteStockHolding>>(it)
        }

    suspend fun pushStockTransactions(
        session: AuthSession,
        transactions: List<RemoteStockTransaction>
    ): Result<Unit> = push("stock_transactions", pushJson.encodeToString(transactions), session)

    suspend fun pullStockTransactions(
        session: AuthSession,
        since: String?
    ): Result<List<RemoteStockTransaction>> =
        pull("stock_transactions", since, session).mapCatching {
            json.decodeFromString<List<RemoteStockTransaction>>(it)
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
