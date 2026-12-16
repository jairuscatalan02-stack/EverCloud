package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CloudPhoneRepository
import com.example.model.CloudCatalog
import com.example.model.CloudPhone
import com.example.model.DeviceProfile
import com.example.model.OsFamily
import com.example.model.PhoneSnapshot
import com.example.model.PhoneStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class CloudPhoneViewModel(
    private val repository: CloudPhoneRepository,
    private val currentUserId: String
) : ViewModel() {

    val phonesState: StateFlow<UiState<List<CloudPhone>>> = repository.observePhones(currentUserId)
        .map<List<CloudPhone>, UiState<List<CloudPhone>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing cloud phones", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load cloud phones"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val snapshotsState: StateFlow<UiState<List<PhoneSnapshot>>> = repository.observeSnapshots(currentUserId)
        .map<List<PhoneSnapshot>, UiState<List<PhoneSnapshot>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing snapshots", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load snapshots"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _selectedOsFilter = MutableStateFlow<OsFamily?>(null)
    val selectedOsFilter: StateFlow<OsFamily?> = _selectedOsFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun setOsFilter(family: OsFamily?) {
        _selectedOsFilter.value = family
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun launchProfile(
        profile: DeviceProfile,
        customName: String = profile.modelName,
        region: String = "Singapore",
        ramGb: Long = profile.defaultRamGb,
        storageGb: Long = profile.defaultStorageGb,
        refreshHz: Long = profile.defaultRefreshHz,
        foreverMode: Boolean = true,
        onCreated: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.createPhoneFromProfile(
                userId = currentUserId,
                profile = profile,
                customName = customName,
                region = region,
                ramGb = ramGb,
                storageGb = storageGb,
                refreshHz = refreshHz,
                foreverMode = foreverMode
            )
            _isMutating.value = false
            result.onSuccess { id ->
                _events.tryEmit("${customName.ifBlank { profile.modelName }} online · Forever Time ∞")
                onCreated(id)
            }.onFailure { err ->
                _events.tryEmit(err.message ?: "Could not launch cloud phone")
            }
        }
    }

    fun launchStarterTrio() {
        viewModelScope.launch {
            _isMutating.value = true
            val starters = listOf(
                Triple("iphone_16_pro_max", "iPhone 16 Cloud", "Singapore"),
                Triple("pixel_9_pro_xl", "Pixel 16 Sandbox", "Tokyo"),
                Triple("rog_phone_9_pro", "ROG 144Hz Rig", "Virginia")
            )
            var count = 0
            for ((profileId, name, region) in starters) {
                val profile = CloudCatalog.deviceProfiles.firstOrNull { it.id == profileId } ?: continue
                val res = repository.createPhoneFromProfile(
                    userId = currentUserId,
                    profile = profile,
                    customName = name,
                    region = region,
                    ramGb = profile.defaultRamGb,
                    storageGb = profile.defaultStorageGb,
                    refreshHz = profile.defaultRefreshHz,
                    foreverMode = true
                )
                if (res.isSuccess) count++
            }
            _isMutating.value = false
            if (count > 0) {
                _events.tryEmit("$count Forever Cloud Phones provisioned free")
            } else {
                _events.tryEmit("Failed to provision starter devices")
            }
        }
    }

    fun togglePower(phone: CloudPhone) {
        val nextStatus = if (phone.parsedStatus == PhoneStatus.RUNNING) {
            PhoneStatus.STANDBY
        } else {
            PhoneStatus.RUNNING
        }
        viewModelScope.launch {
            val res = repository.updatePowerState(
                userId = currentUserId,
                phoneId = phone.id,
                status = nextStatus,
                foreverMode = phone.foreverMode,
                uptimeMinutes = phone.uptimeMinutes + 1L
            )
            res.onSuccess {
                val label = if (nextStatus == PhoneStatus.RUNNING) "powered on (∞ Forever)" else "paused to Standby"
                _events.tryEmit("${phone.name} $label")
            }.onFailure {
                _events.tryEmit(it.message ?: "Power update failed")
            }
        }
    }

    fun rebootPhone(phone: CloudPhone) {
        viewModelScope.launch {
            repository.updatePowerState(
                userId = currentUserId,
                phoneId = phone.id,
                status = PhoneStatus.REBOOTING,
                foreverMode = phone.foreverMode,
                uptimeMinutes = phone.uptimeMinutes
            )
            delay(1400L)
            val res = repository.updatePowerState(
                userId = currentUserId,
                phoneId = phone.id,
                status = PhoneStatus.RUNNING,
                foreverMode = phone.foreverMode,
                uptimeMinutes = phone.uptimeMinutes + 1L
            )
            res.onSuccess {
                _events.tryEmit("${phone.name} rebooted cleanly")
            }
        }
    }

    fun toggleForeverMode(phone: CloudPhone, enabled: Boolean) {
        viewModelScope.launch {
            val res = repository.updatePowerState(
                userId = currentUserId,
                phoneId = phone.id,
                status = phone.parsedStatus,
                foreverMode = enabled,
                uptimeMinutes = phone.uptimeMinutes
            )
            res.onSuccess {
                _events.tryEmit(
                    if (enabled) "${phone.name}: Forever Keep-Alive ∞ active"
                    else "${phone.name}: Manual sleep enabled"
                )
            }
        }
    }

    fun updateSpecs(
        phone: CloudPhone,
        name: String,
        region: String,
        ramGb: Long,
        storageGb: Long,
        refreshHz: Long
    ) {
        viewModelScope.launch {
            val res = repository.updateSpecsAndConfig(
                userId = currentUserId,
                phoneId = phone.id,
                name = name,
                region = region,
                ramGb = ramGb,
                storageGb = storageGb,
                refreshHz = refreshHz
            )
            res.onSuccess {
                _events.tryEmit("Updated specs for $name")
            }.onFailure {
                _events.tryEmit(it.message ?: "Failed to update specs")
            }
        }
    }

    fun updateVirtualOsState(
        phone: CloudPhone,
        darkAppearance: Boolean = phone.darkAppearance,
        wallpaperIndex: Long = phone.wallpaperIndex,
        installedApps: List<String> = phone.installedApps,
        notesText: String = phone.notesText,
        toastMessage: String? = null
    ) {
        viewModelScope.launch {
            val res = repository.updateVirtualOsState(
                userId = currentUserId,
                phoneId = phone.id,
                darkAppearance = darkAppearance,
                wallpaperIndex = wallpaperIndex,
                installedApps = installedApps,
                notesText = notesText
            )
            res.onSuccess {
                if (toastMessage != null) _events.tryEmit(toastMessage)
            }.onFailure {
                _events.tryEmit(it.message ?: "Failed to save OS state")
            }
        }
    }

    fun deletePhone(phone: CloudPhone, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.deletePhone(currentUserId, phone.id)
            res.onSuccess {
                _events.tryEmit("Removed ${phone.name}")
                onDeleted()
            }.onFailure {
                _events.tryEmit(it.message ?: "Could not delete cloud phone")
            }
        }
    }

    fun createSnapshot(phone: CloudPhone, label: String) {
        viewModelScope.launch {
            val res = repository.createSnapshot(currentUserId, phone, label)
            res.onSuccess {
                _events.tryEmit("Saved snapshot \"$label\"")
            }.onFailure {
                _events.tryEmit(it.message ?: "Snapshot failed")
            }
        }
    }

    fun restoreSnapshot(snapshot: PhoneSnapshot, phones: List<CloudPhone>) {
        val target = phones.firstOrNull { it.id == snapshot.phoneId }
        if (target == null) {
            _events.tryEmit("Source phone was deleted; spin up a new instance from Devices")
            return
        }
        updateVirtualOsState(
            phone = target,
            installedApps = snapshot.installedApps.ifEmpty { CloudPhone.DEFAULT_CLOUD_APPS },
            notesText = snapshot.notesText,
            toastMessage = "Restored \"${snapshot.label}\" onto ${target.name}"
        )
    }

    fun renameSnapshot(snapshot: PhoneSnapshot, newLabel: String) {
        viewModelScope.launch {
            val res = repository.renameSnapshot(currentUserId, snapshot.id, newLabel)
            res.onSuccess {
                _events.tryEmit("Snapshot renamed")
            }.onFailure {
                _events.tryEmit(it.message ?: "Rename failed")
            }
        }
    }

    fun deleteSnapshot(snapshot: PhoneSnapshot) {
        viewModelScope.launch {
            val res = repository.deleteSnapshot(currentUserId, snapshot.id)
            res.onSuccess {
                _events.tryEmit("Snapshot deleted")
            }.onFailure {
                _events.tryEmit(it.message ?: "Delete failed")
            }
        }
    }

    private companion object {
        const val TAG = "CloudPhoneVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
