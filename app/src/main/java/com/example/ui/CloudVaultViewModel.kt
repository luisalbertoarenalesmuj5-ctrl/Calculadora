package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloud.CloudHiddenApp
import com.example.data.cloud.CloudVaultRepository
import com.example.data.cloud.HideProtectionMode
import com.example.data.local.VaultAppEntity
import com.example.data.local.VaultRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudVaultUiState {
    data object Loading : CloudVaultUiState
    data class Success(val apps: List<CloudHiddenApp>) : CloudVaultUiState
    data class Error(val message: String) : CloudVaultUiState
}

class CloudVaultViewModel(
    private val cloudRepository: CloudVaultRepository,
    private val localRepository: VaultRepository,
    private val currentUserId: String
) : ViewModel() {

    val cloudAppsState: StateFlow<CloudVaultUiState> = cloudRepository.observeHiddenApps(currentUserId)
        .map<List<CloudHiddenApp>, CloudVaultUiState> { CloudVaultUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing cloud hidden apps", rootError)
            emit(CloudVaultUiState.Error(rootError.message ?: "No se pudo leer la base segura en la nube."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CloudVaultUiState.Loading
        )

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun syncLocalAppsToCloud(
        localApps: List<VaultAppEntity>,
        isPrivateLauncherDefault: Boolean,
        deviceBrand: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (localApps.isEmpty()) {
            onResult(false, "Primero importa al menos una app en tu Espacio Privado para guardarla en la base.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val mode = if (isPrivateLauncherDefault) {
                HideProtectionMode.PRIVATE_LAUNCHER
            } else {
                HideProtectionMode.VAULT_ONLY
            }
            val result = cloudRepository.syncAllHiddenApps(
                userId = currentUserId,
                apps = localApps,
                hideMode = mode,
                deviceBrand = deviceBrand
            )
            _isBusy.value = false
            result.fold(
                onSuccess = { count ->
                    onResult(true, "$count ${if (count == 1) "app guardada" else "apps guardadas"} en tu base segura en la nube.")
                },
                onFailure = { err ->
                    onResult(false, err.localizedMessage ?: "No se pudo respaldar en la base segura.")
                }
            )
        }
    }

    fun syncSingleAppIfPresent(
        app: VaultAppEntity,
        hideMode: HideProtectionMode,
        deviceBrand: String
    ) {
        viewModelScope.launch {
            cloudRepository.saveOrSyncHiddenApp(
                userId = currentUserId,
                app = app,
                hideMode = hideMode,
                deviceBrand = deviceBrand
            )
        }
    }

    fun restoreCloudAppsToLocal(
        cloudApps: List<CloudHiddenApp>,
        onResult: (Boolean, String) -> Unit
    ) {
        if (cloudApps.isEmpty()) {
            onResult(false, "Tu base segura en la nube aún no tiene aplicaciones guardadas.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val existingLocal = localRepository.vaultApps.first().associateBy { it.packageName }
                var restoredCount = 0
                for (cloudApp in cloudApps) {
                    val prev = existingLocal[cloudApp.packageName]
                    localRepository.importApp(
                        VaultAppEntity(
                            packageName = cloudApp.packageName,
                            appName = cloudApp.appName,
                            categoryLabel = cloudApp.categoryLabel,
                            addedAt = prev?.addedAt ?: System.currentTimeMillis(),
                            launchCount = maxOf(prev?.launchCount ?: 0, cloudApp.launchCount.toInt()),
                            lastLaunchedAt = prev?.lastLaunchedAt,
                            isPinned = cloudApp.pinned
                        )
                    )
                    restoredCount++
                }
                onResult(
                    true,
                    "$restoredCount ${if (restoredCount == 1) "app restaurada" else "apps restauradas"} en tu Espacio Privado local."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onResult(false, e.localizedMessage ?: "Error al restaurar desde la base segura.")
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun removeCloudApp(
        packageName: String,
        appName: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = cloudRepository.deleteHiddenApp(currentUserId, packageName)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    onResult(true, "$appName eliminada del respaldo en la nube.")
                },
                onFailure = { err ->
                    onResult(false, err.localizedMessage ?: "No se pudo eliminar de la base segura.")
                }
            )
        }
    }

    private companion object {
        const val TAG = "CloudVaultVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
