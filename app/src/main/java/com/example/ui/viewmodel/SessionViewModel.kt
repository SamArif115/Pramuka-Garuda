package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PramukaRepository
import com.example.model.UserLevel
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileGateState {
    data object Loading : ProfileGateState
    data object NeedsRegistration : ProfileGateState
    data class Registered(val profile: UserProfile) : ProfileGateState
    data class Error(val message: String) : ProfileGateState
}

class SessionViewModel(
    private val repository: PramukaRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _localAdminUnlocked = MutableStateFlow(false)

    val profileGateState: StateFlow<ProfileGateState> = repository.observeUserProfile(currentUserId)
        .map { profile ->
            if (profile != null && profile.isRegistered) {
                ProfileGateState.Registered(profile)
            } else {
                ProfileGateState.NeedsRegistration
            }
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Gagal memuat profil pengguna", rootError)
            emit(ProfileGateState.Error(rootError.localizedMessage ?: "Gagal memuat data profil."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ProfileGateState.Loading
        )

    fun isAdminUnlocked(profile: UserProfile?): Boolean {
        if (profile == null) return _localAdminUnlocked.value
        if (profile.isAdminAccessExpired()) return false
        return profile.isAdminAccessCurrentlyActive() || _localAdminUnlocked.value
    }

    fun verifyAdminExpiration(profile: UserProfile) {
        if (profile.isAdminAccessExpired()) {
            _localAdminUnlocked.value = false
            viewModelScope.launch {
                try {
                    repository.expireAdminAccess()
                    _actionMessage.value = "Masa akses Dashboard Admin 7 hari telah berakhir. Tonton Rewarded Video lagi untuk membuka kembali."
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Gagal menonaktifkan akses admin kedaluwarsa", e)
                }
            }
        }
    }

    fun submitRegistration(
        fullName: String,
        school: String,
        gudep: String,
        userLevel: UserLevel,
        phoneNumber: String,
        photoBase64: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.registerUserProfile(
                    fullName = fullName,
                    school = school,
                    gudep = gudep,
                    userLevel = userLevel.label,
                    phoneNumber = phoneNumber.ifBlank { null },
                    photoBase64 = photoBase64
                )
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _actionMessage.value = "Gagal menyimpan pendaftaran: ${e.localizedMessage}"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateProfile(
        fullName: String,
        school: String,
        gudep: String,
        userLevel: UserLevel,
        phoneNumber: String,
        photoBase64: String?,
        onSuccess: () -> Unit = {}
    ) {
        submitRegistration(fullName, school, gudep, userLevel, phoneNumber, photoBase64, onSuccess)
    }

    fun unlockAdminViaAd(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val expireAtMillis = System.currentTimeMillis() + UserProfile.REWARD_DURATION_MILLIS
                _localAdminUnlocked.value = true
                repository.setAdminAccess(
                    granted = true,
                    removeAds = null,
                    expireAtMillis = expireAtMillis
                )
                _actionMessage.value = "Rewarded Video selesai! Akses Dashboard Admin aktif selama 7 hari."
                onComplete()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _localAdminUnlocked.value = false
                _actionMessage.value = "Gagal membuka akses admin: ${e.localizedMessage}"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun unlockAdminViaPayment(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                _localAdminUnlocked.value = true
                repository.setAdminAccess(granted = true, removeAds = true, expireAtMillis = null)
                _actionMessage.value = "Pembayaran berhasil! Dashboard Admin terbuka permanen & iklan dihapus."
                onComplete()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _actionMessage.value = "Gagal memproses upgrade: ${e.localizedMessage}"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun lockAdminAccessForTesting() {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                _localAdminUnlocked.value = false
                repository.setAdminAccess(granted = false, removeAds = null, expireAtMillis = null)
                _actionMessage.value = "Akses Dashboard Admin dikunci kembali."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _actionMessage.value = "Gagal mengunci akses admin: ${e.localizedMessage}"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateWebsiteUrl(websiteUrl: String) {
        val cleanUrl = websiteUrl.trim()
        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://")) {
            _actionMessage.value = "Alamat website harus diawali https:// atau http://"
            return
        }
        if (cleanUrl.length > 300) {
            _actionMessage.value = "Alamat website maksimal 300 karakter."
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.updateWebsiteUrl(cleanUrl)
                _actionMessage.value = "Alamat link website berhasil disimpan."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _actionMessage.value = "Gagal menyimpan link website: ${e.localizedMessage}"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    private companion object {
        const val TAG = "SessionVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
