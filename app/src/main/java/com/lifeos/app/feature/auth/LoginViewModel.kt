package com.lifeos.app.feature.auth

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.auth.SessionRepository
import com.lifeos.app.data.sync.SyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var passwordVisible by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)

    val configured: Boolean get() = sessionRepository.configured

    fun togglePasswordVisibility() {
        passwordVisible = !passwordVisible
    }

    fun login(onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            error = "Email dan password wajib diisi"
            return
        }
        if (isLoading) return
        isLoading = true
        error = null
        viewModelScope.launch {
            sessionRepository.signIn(email.trim(), password)
                .onSuccess {
                    isLoading = false
                    SyncScheduler.syncNow(context)
                    onSuccess()
                }
                .onFailure {
                    isLoading = false
                    error = it.message ?: "Login gagal"
                }
        }
    }
}
