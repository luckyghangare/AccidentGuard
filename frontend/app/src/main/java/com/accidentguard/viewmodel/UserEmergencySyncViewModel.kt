package com.accidentguard.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.accidentguard.data.local.TokenManager
import com.accidentguard.data.repository.AccidentRepository
import com.accidentguard.data.sync.LiveSyncHub
import com.accidentguard.data.sync.SyncedEmergency
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class UserEmergencySyncViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)
    private val accidentRepository = AccidentRepository()

    val syncedEmergencies: StateFlow<List<SyncedEmergency>> = LiveSyncHub.syncedEmergencies

    init {
        startAutoPolling()
    }

    private fun startAutoPolling() {
        viewModelScope.launch {
            while (isActive) {
                val token = tokenManager.getAuthToken()
                if (!token.isNullOrBlank() && !tokenManager.isHospital()) {
                    accidentRepository.getAccidentHistory(token).onSuccess { list ->
                        LiveSyncHub.syncFromBackendUserAccidents(list)
                    }
                }
                delay(4000)
            }
        }
    }
}
