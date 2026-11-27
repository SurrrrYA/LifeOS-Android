package com.lifeos.app.feature.settings

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.auth.SessionRepository
import com.lifeos.app.data.preferences.AppPreferences
import com.lifeos.app.data.preferences.PreferencesRepository
import com.lifeos.app.data.preferences.ThemeMode
import com.lifeos.app.data.remote.weather.CityResult
import com.lifeos.app.data.remote.weather.WeatherApi
import com.lifeos.app.data.repository.backup.BackupFileManager
import com.lifeos.app.data.repository.backup.DataMaintenanceRepository
import com.lifeos.app.data.sync.SyncManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val maintenanceRepository: DataMaintenanceRepository,
    private val backupFileManager: BackupFileManager,
    private val weatherApi: WeatherApi,
    private val sessionRepository: SessionRepository,
    private val syncManager: SyncManager
) : ViewModel() {

    val preferences = preferencesRepository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppPreferences()
    )

    val session = sessionRepository.session
    val supabaseConfigured: Boolean get() = sessionRepository.configured

    var isSyncing by mutableStateOf(false)
        private set

    var message by mutableStateOf<String?>(null)
    var isBusy by mutableStateOf(false)
        private set
    var cityQuery by mutableStateOf("")
    var cityResults by mutableStateOf<List<CityResult>>(emptyList())
        private set
    var citySearching by mutableStateOf(false)
        private set
    var cityError by mutableStateOf(false)
        private set

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun updateProfile(name: String, email: String) {
        viewModelScope.launch { preferencesRepository.updateProfile(name, email) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotificationsEnabled(enabled) }
    }

    fun setTaskNotifications(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setTaskNotifications(enabled) }
    }

    fun setEventNotifications(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setEventNotifications(enabled) }
    }

    fun setBirthdayNotifications(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setBirthdayNotifications(enabled) }
    }

    fun searchCities(query: String) {
        if (query.isBlank() || citySearching) return
        citySearching = true
        cityError = false
        viewModelScope.launch {
            val results = weatherApi.searchCity(query)
            cityResults = results
            cityError = results.isEmpty()
            citySearching = false
        }
    }

    fun selectCity(city: CityResult) {
        viewModelScope.launch {
            preferencesRepository.setWeatherLocation(city.name, city.latitude, city.longitude)
            message = "Kota cuaca diubah ke ${city.name}"
        }
    }

    fun clearCitySearch() {
        cityQuery = ""
        cityResults = emptyList()
        cityError = false
    }

    fun exportTo(uri: Uri) {
        isBusy = true
        viewModelScope.launch {
            val json = runCatching { maintenanceRepository.exportJson() }
            val result = json.mapCatching { backupFileManager.writeText(uri, it).getOrThrow() }
            message = if (result.isSuccess) "Backup berhasil disimpan" else "Gagal menyimpan backup"
            isBusy = false
        }
    }

    fun importFrom(uri: Uri) {
        isBusy = true
        viewModelScope.launch {
            val result = backupFileManager.readText(uri)
                .mapCatching { raw -> maintenanceRepository.importJson(raw) }
            message = if (result.isSuccess) "Data berhasil dipulihkan" else "Gagal memulihkan data"
            isBusy = false
        }
    }

    fun deleteAllData() {
        isBusy = true
        viewModelScope.launch {
            runCatching { maintenanceRepository.deleteAllData() }
            message = "Semua data lokal telah dihapus"
            isBusy = false
        }
    }

    fun clearMessage() {
        message = null
    }

    fun syncNow() {
        if (isSyncing) return
        isSyncing = true
        viewModelScope.launch {
            syncManager.sync()
                .onSuccess { message = it.message }
                .onFailure { message = it.message ?: "Sinkronisasi gagal" }
            isSyncing = false
        }
    }

    fun signOut() {
        viewModelScope.launch {
            sessionRepository.signOut()
            message = "Berhasil keluar. Data lokal tetap tersimpan."
        }
    }
}
