package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.R
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

sealed interface RewardedAdUiState {
    data object Idle : RewardedAdUiState
    data object Loading : RewardedAdUiState
    data object Ready : RewardedAdUiState
    data object Showing : RewardedAdUiState
    data class Error(val message: String) : RewardedAdUiState
}

data class AdConsentState(
    val inAppConsentAccepted: Boolean = false,
    val umpCanRequestAds: Boolean = false,
    val privacyOptionsRequired: Boolean = false,
    val consentChecked: Boolean = false
)

/**
 * Mengelola UMP Consent Message, inisialisasi Google Mobile Ads SDK,
 * serta pemuatan dan penayangan Rewarded Ad secara terpisah dari akun Firebase.
 */
class AdMobManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val isMobileAdsInitialized = AtomicBoolean(false)

    private var rewardedAd: RewardedAd? = null

    private val _adState = MutableStateFlow<RewardedAdUiState>(RewardedAdUiState.Idle)
    val adState: StateFlow<RewardedAdUiState> = _adState.asStateFlow()

    private val _consentState = MutableStateFlow(
        AdConsentState(
            inAppConsentAccepted = prefs.getBoolean(KEY_IN_APP_CONSENT, false)
        )
    )
    val consentState: StateFlow<AdConsentState> = _consentState.asStateFlow()

    fun requestConsentInfo(activity: Activity) {
        val consentInformation = UserMessagingPlatform.getConsentInformation(activity)
        val params = ConsentRequestParameters.Builder().build()

        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) {
                        Log.w(TAG, "UMP form error (${formError.errorCode}): ${formError.message}")
                    }
                    syncConsentState(consentInformation)
                    if (canInitializeAds()) {
                        initializeMobileAdsIfNeeded()
                    }
                }
            },
            { requestError ->
                Log.w(TAG, "UMP consent update error (${requestError.errorCode}): ${requestError.message}")
                syncConsentState(consentInformation)
                if (canInitializeAds()) {
                    initializeMobileAdsIfNeeded()
                }
            }
        )

        if (consentInformation.canRequestAds() && _consentState.value.inAppConsentAccepted) {
            syncConsentState(consentInformation)
            initializeMobileAdsIfNeeded()
        }
    }

    fun showPrivacyOptionsForm(activity: Activity, onError: (String) -> Unit = {}) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            if (formError != null) {
                onError(formError.message)
            }
            syncConsentState(UserMessagingPlatform.getConsentInformation(activity))
        }
    }

    fun setInAppConsentAccepted(accepted: Boolean, activity: Activity? = null) {
        prefs.edit().putBoolean(KEY_IN_APP_CONSENT, accepted).apply()
        _consentState.value = _consentState.value.copy(inAppConsentAccepted = accepted)
        if (accepted) {
            initializeMobileAdsIfNeeded()
            if (activity != null) {
                loadRewardedAd(activity)
            } else {
                loadRewardedAd(appContext)
            }
        } else {
            rewardedAd = null
            _adState.value = RewardedAdUiState.Idle
        }
    }

    private fun syncConsentState(consentInformation: ConsentInformation) {
        _consentState.value = _consentState.value.copy(
            umpCanRequestAds = consentInformation.canRequestAds(),
            privacyOptionsRequired = consentInformation.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED,
            consentChecked = true
        )
    }

    private fun canInitializeAds(): Boolean {
        val state = _consentState.value
        return state.inAppConsentAccepted && (state.umpCanRequestAds || state.consentChecked)
    }

    fun initializeMobileAdsIfNeeded() {
        if (!_consentState.value.inAppConsentAccepted) return
        if (isMobileAdsInitialized.compareAndSet(false, true)) {
            MobileAds.initialize(appContext) {
                Log.d(TAG, "Google Mobile Ads SDK initialized.")
            }
        }
    }

    fun loadRewardedAd(context: Context = appContext) {
        if (!_consentState.value.inAppConsentAccepted) {
            _adState.value = RewardedAdUiState.Error(
                "Persetujuan iklan dan kebijakan privasi diperlukan sebelum memuat Rewarded Ad."
            )
            return
        }
        if (_adState.value is RewardedAdUiState.Loading || _adState.value is RewardedAdUiState.Showing) {
            return
        }
        if (rewardedAd != null) {
            _adState.value = RewardedAdUiState.Ready
            return
        }

        initializeMobileAdsIfNeeded()
        val adUnitId = context.getString(R.string.admob_rewarded_ad_unit_id)
        _adState.value = RewardedAdUiState.Loading

        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            context,
            adUnitId,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    _adState.value = RewardedAdUiState.Ready
                    Log.d(TAG, "Rewarded Ad berhasil dimuat.")
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    rewardedAd = null
                    _adState.value = RewardedAdUiState.Error(
                        "Iklan belum dapat dimuat (${loadAdError.message}). Pastikan perangkat terhubung ke internet lalu muat ulang."
                    )
                    Log.w(TAG, "Gagal memuat Rewarded Ad: ${loadAdError.code} - ${loadAdError.message}")
                }
            }
        )
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onClosedWithoutReward: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!_consentState.value.inAppConsentAccepted) {
            onError("Harap setujui pesan persetujuan iklan terlebih dahulu.")
            return
        }

        val currentAd = rewardedAd
        if (currentAd == null) {
            val message = "Iklan Rewarded belum selesai dimuat. Memuat ulang iklan..."
            _adState.value = RewardedAdUiState.Error(message)
            onError(message)
            loadRewardedAd(activity)
            return
        }

        var earnedReward = false
        currentAd.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                _adState.value = RewardedAdUiState.Showing
            }

            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _adState.value = RewardedAdUiState.Idle
                if (!earnedReward) {
                    onClosedWithoutReward()
                }
                loadRewardedAd(activity)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                val errorMsg = "Gagal menayangkan iklan: ${adError.message}"
                _adState.value = RewardedAdUiState.Error(errorMsg)
                onError(errorMsg)
            }
        }

        currentAd.show(activity) { rewardItem ->
            Log.d(TAG, "Pengguna memperoleh reward AdMob: ${rewardItem.amount} ${rewardItem.type}")
            earnedReward = true
            onRewardEarned()
        }
    }

    private companion object {
        const val TAG = "AdMobManager"
        const val PREFS_NAME = "pramuka_garuda_admob_prefs"
        const val KEY_IN_APP_CONSENT = "in_app_ad_consent_accepted"
    }
}
