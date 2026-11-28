package com.example

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ads.AdMobManager
import com.example.data.PramukaRepository
import com.example.data.authStateFlow
import com.example.model.UserProfile
import com.example.ui.screens.AdMobPrivacyDialog
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminUnlockGateDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CariCepatScreen
import com.example.ui.screens.EditProfileDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KegiatanScreen
import com.example.ui.screens.MateriScreen
import com.example.ui.screens.MonetizationChoice
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PusatBantuanScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.ScoutDarkCard
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TingkatanScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.WebsiteAccessDialog
import com.example.ui.theme.PramukaGarudaTheme
import com.example.ui.theme.ScoutGreenAccent
import com.example.ui.theme.ScoutLightBrownBg
import com.example.ui.theme.ScoutWhiteText
import com.example.ui.viewmodel.HomeContentViewModel
import com.example.ui.viewmodel.ProfileGateState
import com.example.ui.viewmodel.SessionViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var pendingDeepLinkRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingDeepLinkRoute = extractDeepLinkRoute(intent?.data)
        enableEdgeToEdge()
        setContent {
            PramukaGarudaTheme {
                PramukaGarudaApp(
                    pendingDeepLinkRoute = pendingDeepLinkRoute,
                    onConsumeDeepLink = { pendingDeepLinkRoute = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val newRoute = extractDeepLinkRoute(intent.data)
        if (newRoute != null) {
            pendingDeepLinkRoute = newRoute
        }
    }

    private fun extractDeepLinkRoute(uri: Uri?): String? {
        if (uri == null) return null
        val isMatchingScheme = uri.scheme == "pramukagaruda" ||
            (uri.scheme == "https" && uri.host == "gen-lang-client-0939662231.web.app")
        if (!isMatchingScheme) return null

        val segment = uri.pathSegments.firstOrNull()?.lowercase()?.trim().orEmpty()
        return when (segment) {
            "", "home", "beranda" -> "home"
            "materi" -> "materi"
            "kegiatan" -> "kegiatan"
            "profil", "profile" -> "profil"
            "tingkatan" -> "tingkatan"
            "cari" -> "cari"
            "tools" -> "tools"
            "bantuan" -> "bantuan"
            "admin" -> "admin"
            else -> "home"
        }
    }
}

@Composable
fun PramukaGarudaApp(
    pendingDeepLinkRoute: String? = null,
    onConsumeDeepLink: () -> Unit = {}
) {
    var splashDone by remember { mutableStateOf(false) }
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    if (!splashDone) {
        SplashScreen(onSplashComplete = { splashDone = true })
        return
    }

    val user = currentUser
    if (user == null) {
        // Unauthenticated: show AuthScreen only; do not instantiate Firestore ViewModels
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedPramukaFlow(
                currentUserId = user.uid,
                pendingDeepLinkRoute = pendingDeepLinkRoute,
                onConsumeDeepLink = onConsumeDeepLink
            )
        }
    }
}

@Composable
private fun AuthenticatedPramukaFlow(
    currentUserId: String,
    pendingDeepLinkRoute: String?,
    onConsumeDeepLink: () -> Unit
) {
    val sessionViewModel: SessionViewModel = viewModel(
        key = "session_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                SessionViewModel(PramukaRepository(db), currentUserId)
            }
        }
    )

    val gateState by sessionViewModel.profileGateState.collectAsStateWithLifecycle()
    val isSaving by sessionViewModel.isSaving.collectAsStateWithLifecycle()
    val sessionMessage by sessionViewModel.actionMessage.collectAsStateWithLifecycle()

    // Track whether the user completed registration during THIS session (1st time -> Beranda Utama)
    // vs already registered on launch (2nd, 3rd+ time -> directly to Halaman Profil)
    var justRegisteredInThisSession by remember(currentUserId) { mutableStateOf(false) }

    when (val state = gateState) {
        ProfileGateState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ScoutLightBrownBg),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = ScoutGreenAccent)
                    Spacer(Modifier.height(12.dp))
                    Text("Memuat profil Pramuka Garuda...", color = MaterialTheme.colorScheme.onBackground)
                }
            }
        }

        is ProfileGateState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ScoutLightBrownBg)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                ScoutDarkCard {
                    Text("Gagal Memuat Data", style = MaterialTheme.typography.titleLarge, color = ScoutWhiteText)
                    Spacer(Modifier.height(8.dp))
                    Text(state.message, color = ScoutWhiteText)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { Firebase.auth.signOut() },
                        colors = ButtonDefaults.buttonColors(containerColor = ScoutGreenAccent, contentColor = ScoutWhiteText)
                    ) {
                        Text("Kembali ke Login")
                    }
                }
            }
        }

        ProfileGateState.NeedsRegistration -> {
            // HANYA MUNCUL 1 KALI saat isRegistered == false
            RegistrationScreen(
                isSaving = isSaving,
                errorMessage = sessionMessage,
                onSubmitRegistration = { name, school, gudep, level, phone, photo ->
                    justRegisteredInThisSession = true
                    sessionViewModel.submitRegistration(
                        fullName = name,
                        school = school,
                        gudep = gudep,
                        userLevel = level,
                        phoneNumber = phone,
                        photoBase64 = photo,
                        onSuccess = {}
                    )
                },
                onLogout = {}
            )
        }

        is ProfileGateState.Registered -> {
            RegisteredAppShell(
                currentUserId = currentUserId,
                profile = state.profile,
                startInHome = justRegisteredInThisSession,
                sessionViewModel = sessionViewModel,
                pendingDeepLinkRoute = pendingDeepLinkRoute,
                onConsumeDeepLink = onConsumeDeepLink
            )
        }
    }
}

@Composable
private fun RegisteredAppShell(
    currentUserId: String,
    profile: UserProfile,
    startInHome: Boolean,
    sessionViewModel: SessionViewModel,
    pendingDeepLinkRoute: String?,
    onConsumeDeepLink: () -> Unit
) {
    val homeViewModel: HomeContentViewModel = viewModel(
        key = "home_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                HomeContentViewModel(PramukaRepository(db), currentUserId)
            }
        }
    )

    val announcements by homeViewModel.announcements.collectAsStateWithLifecycle()
    val materials by homeViewModel.materials.collectAsStateWithLifecycle()
    val activities by homeViewModel.activities.collectAsStateWithLifecycle()
    val managedAccounts by homeViewModel.managedAccounts.collectAsStateWithLifecycle()
    val sessionMessage by sessionViewModel.actionMessage.collectAsStateWithLifecycle()
    val homeMessage by homeViewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(sessionMessage) {
        sessionMessage?.let {
            snackbarHostState.showSnackbar(it)
            sessionViewModel.clearMessage()
        }
    }
    LaunchedEffect(homeMessage) {
        homeMessage?.let {
            snackbarHostState.showSnackbar(it)
            homeViewModel.clearStatusMessage()
        }
    }

    val navController = rememberNavController()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val adMobManager = remember(context) { AdMobManager(context.applicationContext) }
    val adState by adMobManager.adState.collectAsStateWithLifecycle()
    val consentState by adMobManager.consentState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        context.findActivity()?.let { activity ->
            adMobManager.requestConsentInfo(activity)
        }
    }

    // Cek adminAccessExpireDate saat masuk ke aplikasi untuk menonaktifkan akses setelah 7 hari
    LaunchedEffect(profile.adminAccess, profile.adminAccessExpireDate, profile.adsRemoved) {
        sessionViewModel.verifyAdminExpiration(profile)
    }

    // Pembukaan ke-1 setelah daftar -> Beranda ("home")
    // Pembukaan ke-2, ke-3, dst. -> LANGSUNG MASUK KE HALAMAN PROFIL ("profil")
    val startDestination = remember { if (startInHome) "home" else "profil" }

    var showMonetizationDialog by remember { mutableStateOf(false) }
    var monetizationInitialChoice by remember { mutableStateOf<MonetizationChoice?>(null) }
    var openAdminAfterUnlock by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showWebsiteAccessDialog by remember { mutableStateOf(false) }
    var showAdPrivacyDialog by remember { mutableStateOf(false) }

    val adminUnlocked = sessionViewModel.isAdminUnlocked(profile)

    val navigateToRoute: (String) -> Unit = { target ->
        navController.navigate(target) {
            launchSingleTop = true
        }
    }

    LaunchedEffect(pendingDeepLinkRoute, adminUnlocked) {
        val route = pendingDeepLinkRoute ?: return@LaunchedEffect
        if (route == "admin" && !adminUnlocked) {
            monetizationInitialChoice = null
            openAdminAfterUnlock = true
            showMonetizationDialog = true
        } else {
            navigateToRoute(route)
        }
        onConsumeDeepLink()
    }

    val openBrowser: (String) -> Unit = { url ->
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
            coroutineScope.launch { snackbarHostState.showSnackbar("URL website harus diawali https:// atau http://") }
        } else {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)))
            } catch (_: ActivityNotFoundException) {
                coroutineScope.launch { snackbarHostState.showSnackbar("Tidak ditemukan browser di perangkat ini.") }
            }
        }
    }

    val copyLink: (String, String) -> Unit = { label, value ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
        coroutineScope.launch { snackbarHostState.showSnackbar("$label disalin: $value") }
    }

    val shareLink: (String) -> Unit = { websiteUrl ->
        val shareText = "Akses Aplikasi Pramuka Garuda:\n• Website (Komputer/Laptop/HP): $websiteUrl\n• Buka Langsung di HP Android: ${UserProfile.DEEP_LINK_SCHEME_URL}"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Pramuka Garuda — Link Akses Aplikasi & Website")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        try {
            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Link Pramuka Garuda"))
        } catch (_: ActivityNotFoundException) {
            coroutineScope.launch { snackbarHostState.showSnackbar("Tidak ada aplikasi berbagi yang tersedia.") }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable("profil") {
                ProfileScreen(
                    profile = profile,
                    onEnterDashboard = { navigateToRoute("home") },
                    onCreatePembinaAccount = { name, school, gudep, level, phone, email ->
                        homeViewModel.saveAccount(
                            accountId = null,
                            fullName = name,
                            school = school,
                            gudep = gudep,
                            userLevel = level.label,
                            phoneNumber = phone,
                            email = email
                        )
                    },
                    onLogoutComplete = {},
                    showBottomNav = false,
                    onBottomNavSelect = navigateToRoute
                )
            }

            composable("home") {
                HomeScreen(
                    profile = profile,
                    announcements = announcements,
                    adminUnlocked = adminUnlocked,
                    onNavigateRoute = navigateToRoute,
                    onOpenMonetizationGate = { choice ->
                        monetizationInitialChoice = choice
                        openAdminAfterUnlock = true
                        showMonetizationDialog = true
                    },
                    onOpenEditProfile = { showEditProfileDialog = true },
                    onOpenWebsiteDialog = { showWebsiteAccessDialog = true },
                    onOpenAdPrivacy = { showAdPrivacyDialog = true },
                    onOpenBrowser = openBrowser,
                    onCopyLink = copyLink,
                    onShareLink = shareLink
                )
            }

            composable("tingkatan") {
                TingkatanScreen(
                    currentUserLevel = profile.userLevel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("materi") {
                MateriScreen(
                    materials = materials,
                    onBack = { navController.popBackStack() },
                    onBottomNavSelect = navigateToRoute
                )
            }

            composable("kegiatan") {
                KegiatanScreen(
                    activities = activities,
                    onToggleJoin = { homeViewModel.toggleActivityJoin(it) },
                    onBack = { navController.popBackStack() },
                    onBottomNavSelect = navigateToRoute
                )
            }

            composable("bantuan") {
                PusatBantuanScreen(onBack = { navController.popBackStack() })
            }

            composable("cari") {
                CariCepatScreen(
                    materials = materials,
                    activities = activities,
                    announcements = announcements,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("tools") {
                ToolsScreen(onBack = { navController.popBackStack() })
            }

            composable("admin") {
                AdminDashboardScreen(
                    profile = profile,
                    adminUnlocked = adminUnlocked,
                    managedAccounts = managedAccounts,
                    materials = materials,
                    activities = activities,
                    announcements = announcements,
                    onBack = { navController.popBackStack() },
                    onOpenMonetizationGate = { choice ->
                        monetizationInitialChoice = choice
                        openAdminAfterUnlock = false
                        showMonetizationDialog = true
                    },
                    onSaveAccount = { id, name, school, gudep, level, phone, email ->
                        homeViewModel.saveAccount(id, name, school, gudep, level, phone, email)
                    },
                    onDeleteAccount = { homeViewModel.deleteAccount(it) },
                    onSaveMaterial = { id, title, cat, lvl, content ->
                        homeViewModel.saveMaterial(id, title, cat, lvl, content)
                    },
                    onDeleteMaterial = { homeViewModel.deleteMaterial(it) },
                    onSaveActivity = { id, title, date, loc, lvl, desc ->
                        homeViewModel.saveActivity(id, title, date, loc, lvl, desc)
                    },
                    onDeleteActivity = { homeViewModel.deleteActivity(it) },
                    onSaveAnnouncement = { id, title, sub, badge ->
                        homeViewModel.saveAnnouncement(id, title, sub, badge)
                    },
                    onDeleteAnnouncement = { homeViewModel.deleteAnnouncement(it) },
                    onSaveWebsiteUrl = { url -> sessionViewModel.updateWebsiteUrl(url) },
                    onLockAdminAccess = { sessionViewModel.lockAdminAccessForTesting() }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 84.dp, start = 16.dp, end = 16.dp)
        )
    }

    if (showMonetizationDialog) {
        AdminUnlockGateDialog(
            initialChoice = monetizationInitialChoice,
            adState = adState,
            consentState = consentState,
            onDismiss = { showMonetizationDialog = false },
            onAcceptConsent = { accepted ->
                adMobManager.setInAppConsentAccepted(accepted, context.findActivity())
            },
            onLoadRewardedAd = {
                adMobManager.loadRewardedAd(context.findActivity() ?: context)
            },
            onWatchRewardedAd = {
                val activity = context.findActivity()
                if (activity == null) {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Activity tidak tersedia untuk menayangkan iklan.")
                    }
                } else {
                    adMobManager.showRewardedAd(
                        activity = activity,
                        onRewardEarned = {
                            showMonetizationDialog = false
                            sessionViewModel.unlockAdminViaAd {
                                if (openAdminAfterUnlock) {
                                    navigateToRoute("admin")
                                }
                            }
                        },
                        onClosedWithoutReward = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Video iklan ditutup sebelum selesai. Tonton sampai akhir untuk membuka akses 7 hari.")
                            }
                        },
                        onError = { errMsg ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(errMsg)
                            }
                        }
                    )
                }
            },
            onUnlockViaPayment = {
                showMonetizationDialog = false
                sessionViewModel.unlockAdminViaPayment {
                    if (openAdminAfterUnlock) {
                        navigateToRoute("admin")
                    }
                }
            },
            onOpenPrivacyPolicy = { showAdPrivacyDialog = true }
        )
    }

    if (showAdPrivacyDialog) {
        AdMobPrivacyDialog(
            consentState = consentState,
            onAcceptConsent = { accepted ->
                adMobManager.setInAppConsentAccepted(accepted, context.findActivity())
            },
            onOpenUmpPrivacyOptions = {
                context.findActivity()?.let { activity ->
                    adMobManager.showPrivacyOptionsForm(activity) { errMsg ->
                        coroutineScope.launch { snackbarHostState.showSnackbar(errMsg) }
                    }
                }
            },
            onDismiss = { showAdPrivacyDialog = false }
        )
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, school, gudep, level, phone, photo ->
                sessionViewModel.updateProfile(name, school, gudep, level, phone, photo)
            }
        )
    }

    if (showWebsiteAccessDialog) {
        WebsiteAccessDialog(
            websiteUrl = profile.effectiveWebsiteUrl,
            deepLinkUrl = UserProfile.DEEP_LINK_SCHEME_URL,
            onDismiss = { showWebsiteAccessDialog = false },
            onOpenBrowser = openBrowser,
            onCopyLink = copyLink,
            onShareLink = shareLink
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
