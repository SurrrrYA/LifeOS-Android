package com.lifeos.app.data.remote.supabase

import kotlinx.serialization.Serializable

@Serializable
data class AuthSession(
    val accessToken: String,
    val refreshToken: String? = null,
    val expiresAt: Long,
    val userId: String,
    val email: String? = null
)

@Serializable
internal data class AuthRequest(
    val email: String,
    val password: String
)

@Serializable
internal data class RefreshTokenRequest(
    @kotlinx.serialization.SerialName("refresh_token")
    val refreshToken: String
)

@Serializable
internal data class AuthTokenResponse(
    @kotlinx.serialization.SerialName("access_token")
    val accessToken: String? = null,
    @kotlinx.serialization.SerialName("refresh_token")
    val refreshToken: String? = null,
    @kotlinx.serialization.SerialName("expires_in")
    val expiresIn: Long? = null,
    val user: AuthUser? = null
)

@Serializable
internal data class AuthUser(
    val id: String? = null,
    val email: String? = null
)

@Serializable
internal data class AuthErrorBody(
    val error: String? = null,
    @kotlinx.serialization.SerialName("error_description")
    val errorDescription: String? = null,
    val message: String? = null,
    val msg: String? = null
)
