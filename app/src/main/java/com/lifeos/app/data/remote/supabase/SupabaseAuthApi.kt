package com.lifeos.app.data.remote.supabase

import com.lifeos.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseAuthApi @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json
) {
    val configured: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    private val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val apiKey = BuildConfig.SUPABASE_ANON_KEY

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun signIn(email: String, password: String): Result<AuthSession> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(configured) { "Supabase belum dikonfigurasi" }
                val body = json.encodeToString(
                    AuthRequest.serializer(),
                    AuthRequest(email = email.trim(), password = password)
                )
                val request = Request.Builder()
                    .url("$baseUrl/auth/v1/token?grant_type=password")
                    .header("apikey", apiKey)
                    .header("Content-Type", "application/json")
                    .post(body.toRequestBody(jsonMediaType))
                    .build()
                executeTokenRequest(request, previous = null)
            }
        }

    suspend fun refresh(refreshToken: String, previous: AuthSession): Result<AuthSession> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(configured) { "Supabase belum dikonfigurasi" }
                val body = json.encodeToString(
                    RefreshTokenRequest.serializer(),
                    RefreshTokenRequest(refreshToken = refreshToken)
                )
                val request = Request.Builder()
                    .url("$baseUrl/auth/v1/token?grant_type=refresh_token")
                    .header("apikey", apiKey)
                    .header("Content-Type", "application/json")
                    .post(body.toRequestBody(jsonMediaType))
                    .build()
                executeTokenRequest(request, previous = previous)
            }
        }

    suspend fun signOut(accessToken: String) = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/logout")
                .header("apikey", apiKey)
                .header("Authorization", "Bearer $accessToken")
                .post("{}".toRequestBody(jsonMediaType))
                .build()
            client.newCall(request).execute().close()
        }
    }

    private fun executeTokenRequest(
        request: Request,
        previous: AuthSession?
    ): AuthSession {
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val error = runCatching {
                    json.decodeFromString(AuthErrorBody.serializer(), body)
                }.getOrNull()
                val message = error?.errorDescription
                    ?: error?.message
                    ?: error?.msg
                    ?: when (response.code) {
                        400, 401 -> "Email atau password salah"
                        429 -> "Terlalu banyak percobaan. Coba lagi nanti."
                        else -> "Gagal terhubung ke Supabase (${response.code})"
                    }
                val localized = when {
                    message.contains("Invalid login credentials", ignoreCase = true) ||
                        message.contains("invalid_grant", ignoreCase = true) ->
                        "Email atau password salah"
                    message.contains("Email not confirmed", ignoreCase = true) ->
                        "Email belum dikonfirmasi. Konfirmasi email atau aktifkan Auto Confirm User di Supabase."
                    message.contains("User not found", ignoreCase = true) ->
                        "Akun tidak ditemukan. Buat user di Supabase Authentication → Users."
                    else -> message
                }
                throw IllegalStateException(localized)
            }
            val token = json.decodeFromString(AuthTokenResponse.serializer(), body)
            val accessToken = token.accessToken ?: error("Access token tidak diterima")
            val userId = token.user?.id ?: previous?.userId
                ?: error("User ID tidak diterima")
            val expiresIn = token.expiresIn ?: 3600L
            return AuthSession(
                accessToken = accessToken,
                refreshToken = token.refreshToken ?: previous?.refreshToken,
                expiresAt = System.currentTimeMillis() + expiresIn * 1000L - 60_000L,
                userId = userId,
                email = token.user?.email ?: previous?.email
            )
        }
    }
}
