package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PramukaRepository
import com.example.model.AnnouncementItem
import com.example.model.ManagedAccount
import com.example.model.ScoutActivity
import com.example.model.ScoutMaterial
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeContentViewModel(
    private val repository: PramukaRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedDefaultContentIfEmpty(currentUserId)
        }
    }

    val announcements: StateFlow<List<AnnouncementItem>> = repository.observeAnnouncements(currentUserId)
        .catch { error ->
            handleStreamError("announcements", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val materials: StateFlow<List<ScoutMaterial>> = repository.observeMaterials(currentUserId)
        .catch { error ->
            handleStreamError("materials", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val activities: StateFlow<List<ScoutActivity>> = repository.observeActivities(currentUserId)
        .catch { error ->
            handleStreamError("activities", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val managedAccounts: StateFlow<List<ManagedAccount>> = repository.observeManagedAccounts(currentUserId)
        .catch { error ->
            handleStreamError("managed_accounts", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    fun toggleActivityJoin(activity: ScoutActivity) {
        viewModelScope.launch {
            try {
                repository.toggleActivityJoined(activity)
                _statusMessage.value = if (!activity.joined) {
                    "Berhasil mendaftar kegiatan: ${activity.title}"
                } else {
                    "Batal mengikuti kegiatan: ${activity.title}"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = "Gagal memperbarui keikutsertaan: ${e.localizedMessage}"
            }
        }
    }

    fun saveAccount(
        accountId: String?,
        fullName: String,
        school: String,
        gudep: String,
        userLevel: String,
        phoneNumber: String,
        email: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.saveManagedAccount(
                    accountId = accountId,
                    fullName = fullName,
                    school = school,
                    gudep = gudep,
                    userLevel = userLevel,
                    phoneNumber = phoneNumber.ifBlank { null },
                    email = email.ifBlank { null }
                )
                _statusMessage.value = "Akun $userLevel ($fullName) tersimpan ke Firestore."
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = "Gagal menyimpan akun: ${e.localizedMessage}"
            }
        }
    }

    fun deleteAccount(accountId: String) {
        viewModelScope.launch {
            try {
                repository.deleteManagedAccount(accountId)
                _statusMessage.value = "Akun anggota berhasil dihapus."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = "Gagal menghapus akun: ${e.localizedMessage}"
            }
        }
    }

    fun saveAnnouncement(
        announcementId: String?,
        title: String,
        subtitle: String,
        badge: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.saveAnnouncement(announcementId, title, subtitle, badge)
                _statusMessage.value = "Pengumuman berhasil disimpan."
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = "Gagal menyimpan pengumuman: ${e.localizedMessage}"
            }
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        viewModelScope.launch {
            try {
                repository.deleteAnnouncement(announcementId)
                _statusMessage.value = "Pengumuman berhasil dihapus."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = "Gagal menghapus pengumuman: ${e.localizedMessage}"
            }
        }
    }

    fun saveMaterial(
        materialId: String?,
        title: String,
        category: String,
        targetLevel: String,
        content: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.saveMaterial(materialId, title, category, targetLevel, content)
                _statusMessage.value = "Materi Pramuka berhasil disimpan."
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = "Gagal menyimpan materi: ${e.localizedMessage}"
            }
        }
    }

    fun deleteMaterial(materialId: String) {
        viewModelScope.launch {
            try {
                repository.deleteMaterial(materialId)
                _statusMessage.value = "Materi berhasil dihapus."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = "Gagal menghapus materi: ${e.localizedMessage}"
            }
        }
    }

    fun saveActivity(
        activityId: String?,
        title: String,
        dateLabel: String,
        location: String,
        targetLevel: String,
        description: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.saveActivity(activityId, title, dateLabel, location, targetLevel, description)
                _statusMessage.value = "Kegiatan Pramuka berhasil disimpan."
                onDone()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = "Gagal menyimpan kegiatan: ${e.localizedMessage}"
            }
        }
    }

    fun deleteActivity(activityId: String) {
        viewModelScope.launch {
            try {
                repository.deleteActivity(activityId)
                _statusMessage.value = "Kegiatan berhasil dihapus."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = "Gagal menghapus kegiatan: ${e.localizedMessage}"
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private fun handleStreamError(streamName: String, error: Throwable) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $streamName", rootError)
        _statusMessage.value = rootError.localizedMessage ?: "Gagal memuat $streamName"
    }

    private companion object {
        const val TAG = "HomeContentVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
