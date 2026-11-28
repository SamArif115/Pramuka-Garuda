package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ads.AdConsentState
import com.example.ads.RewardedAdUiState
import com.example.data.PhotoEncodingHelper
import com.example.ui.theme.ScoutDarkBrownBorder
import com.example.ui.theme.ScoutDarkBrownSurface
import com.example.ui.theme.ScoutGreenAccent
import com.example.ui.theme.ScoutLightBrownBg
import com.example.ui.theme.ScoutSoftWhiteText
import com.example.ui.theme.ScoutWhiteText
import com.example.ui.theme.ScoutYellowAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PramukaTopBar(
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = "Pramuka Garuda",
                    style = MaterialTheme.typography.titleLarge,
                    color = ScoutWhiteText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = ScoutYellowAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = ScoutWhiteText
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ScoutDarkBrownSurface,
            titleContentColor = ScoutWhiteText,
            navigationIconContentColor = ScoutWhiteText,
            actionIconContentColor = ScoutWhiteText
        )
    )
}

@Composable
fun ScoutDarkCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardColors = CardDefaults.cardColors(
        containerColor = ScoutDarkBrownSurface,
        contentColor = ScoutWhiteText
    )
    val border = BorderStroke(1.dp, ScoutDarkBrownBorder)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = cardColors,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                content = content
            )
        }
    } else {
        Card(
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = cardColors,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                content = content
            )
        }
    }
}

@Composable
fun ScoutTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    readOnly: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label, color = ScoutYellowAccent) },
        placeholder = {
            if (placeholder.isNotEmpty()) {
                Text(text = placeholder, color = ScoutSoftWhiteText.copy(alpha = 0.7f))
            }
        },
        singleLine = singleLine,
        minLines = minLines,
        readOnly = readOnly,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = ScoutWhiteText,
            unfocusedTextColor = ScoutWhiteText,
            focusedContainerColor = ScoutDarkBrownSurface,
            unfocusedContainerColor = ScoutDarkBrownSurface,
            disabledContainerColor = ScoutDarkBrownSurface,
            focusedBorderColor = ScoutYellowAccent,
            unfocusedBorderColor = ScoutDarkBrownBorder,
            cursorColor = ScoutYellowAccent,
            focusedLabelColor = ScoutYellowAccent,
            unfocusedLabelColor = ScoutSoftWhiteText
        )
    )
}

@Composable
fun ProfileAvatar(
    photoBase64: String?,
    fullName: String,
    size: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(photoBase64) { PhotoEncodingHelper.base64ToImageBitmap(photoBase64) }
    val initials = remember(fullName) {
        fullName.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "PG" }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(ScoutDarkBrownSurface)
            .border(3.dp, ScoutYellowAccent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Foto Profil $fullName",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Avatar Default",
                    tint = ScoutYellowAccent,
                    modifier = Modifier.size(size * 0.42f)
                )
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelMedium,
                    color = ScoutWhiteText,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

enum class MonetizationChoice {
    WATCH_AD,
    PAY_UPGRADE
}

@Composable
fun AdminUnlockGateDialog(
    initialChoice: MonetizationChoice? = null,
    adState: RewardedAdUiState,
    consentState: AdConsentState,
    onDismiss: () -> Unit,
    onAcceptConsent: (Boolean) -> Unit,
    onLoadRewardedAd: () -> Unit,
    onWatchRewardedAd: () -> Unit,
    onUnlockViaPayment: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit
) {
    var activeMode by remember(initialChoice) { mutableStateOf(initialChoice) }

    LaunchedEffect(activeMode, consentState.inAppConsentAccepted) {
        if (activeMode == MonetizationChoice.WATCH_AD &&
            consentState.inAppConsentAccepted &&
            adState is RewardedAdUiState.Idle
        ) {
            onLoadRewardedAd()
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (adState !is RewardedAdUiState.Showing) {
                onDismiss()
            }
        },
        containerColor = ScoutDarkBrownSurface,
        titleContentColor = ScoutWhiteText,
        textContentColor = ScoutWhiteText,
        icon = {
            Icon(
                imageVector = when (activeMode) {
                    MonetizationChoice.WATCH_AD -> Icons.Filled.PlayArrow
                    MonetizationChoice.PAY_UPGRADE -> Icons.Filled.Verified
                    null -> Icons.Filled.Lock
                },
                contentDescription = null,
                tint = ScoutYellowAccent,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = when (activeMode) {
                    MonetizationChoice.WATCH_AD -> "Rewarded Video AdMob"
                    MonetizationChoice.PAY_UPGRADE -> "Upgrade Akses Penuh"
                    null -> "Dashboard Admin Terkunci"
                },
                style = MaterialTheme.typography.titleLarge,
                color = ScoutWhiteText
            )
        },
        text = {
            when (activeMode) {
                null -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Default adminAccess = false. Pilih Nonton Iklan AdMob untuk membuka akses Dashboard Admin selama 7 hari, atau Bayar untuk akses permanen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ScoutSoftWhiteText
                        )
                        Button(
                            onClick = { activeMode = MonetizationChoice.WATCH_AD },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScoutGreenAccent,
                                contentColor = ScoutWhiteText
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("gate_watch_ad_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Nonton Iklan (Aktif 7 Hari)")
                        }
                        Button(
                            onClick = { activeMode = MonetizationChoice.PAY_UPGRADE },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScoutYellowAccent,
                                contentColor = ScoutDarkBrownSurface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("gate_pay_upgrade_button")
                        ) {
                            Icon(Icons.Filled.Verified, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Bayar (Buka Admin + Hapus Iklan)")
                        }
                    }
                }

                MonetizationChoice.WATCH_AD -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Persetujuan Iklan & Kebijakan Privasi (Consent Message)
                        Surface(
                            color = ScoutDarkBrownBorder.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ScoutDarkBrownBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PrivacyTip,
                                        contentDescription = null,
                                        tint = ScoutYellowAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Persetujuan Iklan & Privasi AdMob",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ScoutYellowAccent
                                    )
                                }
                                Text(
                                    text = "Google Mobile Ads SDK menggunakan pengenal iklan perangkat untuk menayangkan Rewarded Video. Data iklan AdMob terpisah dari akun Firebase Anda.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ScoutSoftWhiteText
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Checkbox(
                                        checked = consentState.inAppConsentAccepted,
                                        onCheckedChange = { accepted -> onAcceptConsent(accepted) },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = ScoutGreenAccent,
                                            uncheckedColor = ScoutYellowAccent,
                                            checkmarkColor = ScoutWhiteText
                                        ),
                                        modifier = Modifier.testTag("ad_consent_checkbox")
                                    )
                                    Text(
                                        text = "Saya menyetujui penayangan iklan & Kebijakan Privasi AdMob.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ScoutWhiteText
                                    )
                                }
                            }
                        }

                        // Status Pemuatan Rewarded Ad (tanpa memaksa klik iklan)
                        Surface(
                            color = ScoutLightBrownBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Hadiah: Akses Dashboard Admin 7 Hari",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ScoutDarkBrownSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                when (adState) {
                                    RewardedAdUiState.Idle -> {
                                        Text(
                                            text = if (consentState.inAppConsentAccepted) {
                                                "Tekan Muat Iklan untuk mengambil Rewarded Video dari AdMob."
                                            } else {
                                                "Centang persetujuan iklan di atas untuk memuat Rewarded Video."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ScoutDarkBrownSurface
                                        )
                                    }
                                    RewardedAdUiState.Loading -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = ScoutGreenAccent,
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp
                                            )
                                            Text(
                                                text = "Memuat Rewarded Video AdMob...",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ScoutDarkBrownSurface
                                            )
                                        }
                                        LinearProgressIndicator(
                                            color = ScoutGreenAccent,
                                            trackColor = ScoutDarkBrownSurface.copy(alpha = 0.25f),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    RewardedAdUiState.Ready -> {
                                        Text(
                                            text = "Rewarded Video siap ditonton! Saksikan iklan hingga selesai untuk mengaktifkan adminAccess selama 7 hari.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ScoutGreenAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    RewardedAdUiState.Showing -> {
                                        Text(
                                            text = "Iklan sedang ditayangkan...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ScoutDarkBrownSurface
                                        )
                                    }
                                    is RewardedAdUiState.Error -> {
                                        Text(
                                            text = adState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ScoutDarkBrownSurface
                                        )
                                    }
                                }
                            }
                        }

                        if (consentState.inAppConsentAccepted &&
                            (adState is RewardedAdUiState.Idle || adState is RewardedAdUiState.Error)
                        ) {
                            OutlinedButton(
                                onClick = onLoadRewardedAd,
                                border = BorderStroke(1.dp, ScoutYellowAccent),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ScoutYellowAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("reload_rewarded_ad_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Muat Ulang Iklan AdMob")
                            }
                        }
                    }
                }

                MonetizationChoice.PAY_UPGRADE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Paket Pembina Pro — Pramuka Garuda",
                            style = MaterialTheme.typography.titleSmall,
                            color = ScoutYellowAccent
                        )
                        Text(
                            text = "• Membuka seluruh fitur Dashboard Admin secara permanen (tanpa batas 7 hari)\n• Menghapus banner iklan di Beranda selamanya\n• Biaya dukungan gugus depan: Rp 29.000 (Simulasi Dalam Aplikasi)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ScoutSoftWhiteText
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (activeMode) {
                MonetizationChoice.WATCH_AD -> {
                    Button(
                        onClick = onWatchRewardedAd,
                        enabled = consentState.inAppConsentAccepted && adState is RewardedAdUiState.Ready,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoutGreenAccent,
                            contentColor = ScoutWhiteText
                        ),
                        modifier = Modifier.testTag("confirm_ad_unlock_button")
                    ) {
                        Text(
                            when (adState) {
                                RewardedAdUiState.Ready -> "Tonton Video & Buka 7 Hari"
                                RewardedAdUiState.Loading -> "Memuat Iklan..."
                                RewardedAdUiState.Showing -> "Menayangkan..."
                                else -> "Iklan Belum Siap"
                            }
                        )
                    }
                }

                MonetizationChoice.PAY_UPGRADE -> {
                    Button(
                        onClick = onUnlockViaPayment,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoutYellowAccent,
                            contentColor = ScoutDarkBrownSurface
                        ),
                        modifier = Modifier.testTag("confirm_pay_unlock_button")
                    ) {
                        Text("Konfirmasi Bayar & Buka")
                    }
                }

                null -> {}
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onOpenPrivacyPolicy) {
                    Text("Kebijakan Privasi", color = ScoutSoftWhiteText)
                }
                TextButton(onClick = onDismiss) {
                    Text("Tutup", color = ScoutYellowAccent)
                }
            }
        }
    )
}

@Composable
fun AdMobPrivacyDialog(
    consentState: AdConsentState,
    onAcceptConsent: (Boolean) -> Unit,
    onOpenUmpPrivacyOptions: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ScoutDarkBrownSurface,
        titleContentColor = ScoutWhiteText,
        textContentColor = ScoutWhiteText,
        icon = {
            Icon(
                imageVector = Icons.Filled.PrivacyTip,
                contentDescription = null,
                tint = ScoutYellowAccent,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Kebijakan Privasi & Persetujuan Iklan",
                style = MaterialTheme.typography.titleLarge,
                color = ScoutWhiteText
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. Penggunaan Google Mobile Ads (AdMob): Aplikasi Pramuka Garuda menayangkan Rewarded Video melalui Google Mobile Ads SDK. Google dan mitranya dapat memproses pengenal iklan perangkat serta informasi teknis dasar untuk menayangkan dan membatasi frekuensi iklan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ScoutSoftWhiteText
                )
                Text(
                    text = "2. Pemisahan Akun: Akun AdMob beroperasi terpisah dan tidak ditautkan dengan akun Firebase Auth / Firestore Anda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ScoutSoftWhiteText
                )
                Text(
                    text = "3. Hak Pengguna: Anda dapat menarik persetujuan iklan kapan saja. Menonton Rewarded Video bersifat opsional untuk membuka akses Dashboard Admin selama 7 hari.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ScoutSoftWhiteText
                )

                Surface(
                    color = ScoutDarkBrownBorder.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Checkbox(
                            checked = consentState.inAppConsentAccepted,
                            onCheckedChange = onAcceptConsent,
                            colors = CheckboxDefaults.colors(
                                checkedColor = ScoutGreenAccent,
                                uncheckedColor = ScoutYellowAccent,
                                checkmarkColor = ScoutWhiteText
                            )
                        )
                        Text(
                            text = if (consentState.inAppConsentAccepted) {
                                "Persetujuan iklan AdMob aktif"
                            } else {
                                "Setujui iklan Rewarded AdMob"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ScoutWhiteText
                        )
                    }
                }

                if (consentState.privacyOptionsRequired) {
                    OutlinedButton(
                        onClick = onOpenUmpPrivacyOptions,
                        border = BorderStroke(1.dp, ScoutYellowAccent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ScoutYellowAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Buka Opsi Privasi UMP")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!consentState.inAppConsentAccepted) onAcceptConsent(true)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScoutGreenAccent,
                    contentColor = ScoutWhiteText
                )
            ) {
                Text("Setuju & Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = ScoutYellowAccent)
            }
        }
    )
}

@Composable
fun WebsiteAccessCard(
    websiteUrl: String,
    deepLinkUrl: String,
    onOpenBrowser: (String) -> Unit,
    onCopyLink: (label: String, value: String) -> Unit,
    onShareLink: (String) -> Unit,
    onOpenDetailDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    ScoutDarkCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("website_access_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.Language,
                contentDescription = null,
                tint = ScoutYellowAccent,
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Alamat Link Website & HP Android",
                    style = MaterialTheme.typography.titleMedium,
                    color = ScoutWhiteText
                )
                Text(
                    text = "Buka portal di browser komputer/laptop atau gunakan deep link untuk langsung masuk ke aplikasi HP Android.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ScoutSoftWhiteText
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Surface(
            color = ScoutDarkBrownBorder.copy(alpha = 0.45f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ScoutDarkBrownBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Link Browser (Komputer / Laptop / HP):",
                    style = MaterialTheme.typography.labelSmall,
                    color = ScoutYellowAccent
                )
                Text(
                    text = websiteUrl,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ScoutWhiteText,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("website_url_text")
                )
                Text(
                    text = "Deep Link Aplikasi Android:",
                    style = MaterialTheme.typography.labelSmall,
                    color = ScoutYellowAccent
                )
                Text(
                    text = deepLinkUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = ScoutSoftWhiteText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("deep_link_url_text")
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onOpenBrowser(websiteUrl) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScoutGreenAccent,
                    contentColor = ScoutWhiteText
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_website_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Buka Web", maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }

            Button(
                onClick = { onCopyLink("Link Website", websiteUrl) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScoutYellowAccent,
                    contentColor = ScoutDarkBrownSurface
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("copy_website_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Salin Link", maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onShareLink(websiteUrl) },
                border = BorderStroke(1.dp, ScoutYellowAccent),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ScoutYellowAccent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("share_website_button")
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Bagikan", maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
                onClick = onOpenDetailDialog,
                border = BorderStroke(1.dp, ScoutDarkBrownBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ScoutWhiteText),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("detail_website_button")
            ) {
                Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Semua Link", maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun WebsiteAccessDialog(
    websiteUrl: String,
    deepLinkUrl: String,
    onDismiss: () -> Unit,
    onOpenBrowser: (String) -> Unit,
    onCopyLink: (label: String, value: String) -> Unit,
    onShareLink: (String) -> Unit
) {
    val routeLinks = listOf(
        "Beranda" to "pramukagaruda://app/home",
        "Materi Pramuka" to "pramukagaruda://app/materi",
        "Kegiatan Pramuka" to "pramukagaruda://app/kegiatan",
        "Profil Anggota" to "pramukagaruda://app/profil"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ScoutDarkBrownSurface,
        titleContentColor = ScoutWhiteText,
        textContentColor = ScoutWhiteText,
        icon = {
            Icon(
                imageVector = Icons.Filled.Language,
                contentDescription = null,
                tint = ScoutYellowAccent,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Akses Website & Android",
                style = MaterialTheme.typography.titleLarge,
                color = ScoutWhiteText
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Gunakan tautan berikut untuk membuka aplikasi di browser komputer/laptop maupun langsung di HP Android:",
                    style = MaterialTheme.typography.bodySmall,
                    color = ScoutSoftWhiteText
                )

                Surface(
                    color = ScoutDarkBrownBorder.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Alamat Website (Browser PC/HP):", style = MaterialTheme.typography.labelSmall, color = ScoutYellowAccent)
                        Text(websiteUrl, style = MaterialTheme.typography.bodySmall, color = ScoutWhiteText)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { onCopyLink("Link Website", websiteUrl) }) {
                                Text("Salin Website", color = ScoutYellowAccent)
                            }
                            TextButton(onClick = { onOpenBrowser(websiteUrl) }) {
                                Text("Buka Browser", color = ScoutWhiteText)
                            }
                        }
                    }
                }

                Surface(
                    color = ScoutDarkBrownBorder.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Deep Link Langsung HP Android:", style = MaterialTheme.typography.labelSmall, color = ScoutYellowAccent)
                        Text(deepLinkUrl, style = MaterialTheme.typography.bodySmall, color = ScoutWhiteText)
                        Spacer(Modifier.height(4.dp))
                        routeLinks.forEach { (title, link) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$title: $link",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ScoutSoftWhiteText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { onCopyLink("Link $title", link) }) {
                                    Text("Salin", color = ScoutYellowAccent)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onShareLink(websiteUrl) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScoutGreenAccent,
                    contentColor = ScoutWhiteText
                ),
                modifier = Modifier.testTag("dialog_share_website_button")
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Bagikan Link")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = ScoutYellowAccent)
            }
        }
    )
}
