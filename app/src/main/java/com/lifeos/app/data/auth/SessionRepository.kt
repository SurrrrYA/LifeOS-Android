package com.lifeos.app.data.auth

import com.lifeos.app.data.preferences.PreferencesRepository
import com.lifeos.app.data.remote.supabase.AuthSession
import com.lifeos.app.data.remote.supabase.SupabaseAuthApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepository @Inject constructor(
    private val authApi: SupabaseAuthApi,
    private val store: SecureSessionStore,
    private val preferencesRepository: PreferencesRepository
) {
    private val _session = MutableStateFlow(store.read())
    val session = _session.asStateFlow()

    val configured: Boolean get() = authApi.configured

    suspend fun signIn(email: String, password: String): Result<AuthSession> {
        val result = authApi.signIn(email, password)
        result.getOrNull()?.let { session ->
            store.write(session)
            _session.value = session
        }
        return result
    }

    suspend fun signOut() {
        _session.value?.accessToken?.let { authApi.signOut(it) }
        store.clear()
        _session.value = null
        preferencesRepository.resetSyncState()
    }

    /**
     * Returns a valid session, refreshing the access token when needed.
     * Returns null when there is no session or refresh failed.
     */
    suspend fun validSession(): AuthSession? {
        val current = _session.value ?: return null
        if (System.currentTimeMillis() < current.expiresAt) return current
        val refreshToken = current.refreshToken ?: run {
            clearSession()
            return null
        }
        val refreshed = authApi.refresh(refreshToken, current).getOrNull()
        if (refreshed == null) {
            clearSession()
            return null
        }
        store.write(refreshed)
        _session.value = refreshed
        return refreshed
    }

    private fun clearSession() {
        store.clear()
        _session.value = null
    }
}
