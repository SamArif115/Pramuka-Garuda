package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.PhotoEncodingHelper
import com.example.data.signOutUser
import com.example.model.UserLevel
import com.example.model.UserProfile
import com.example.ui.theme.ScoutDarkBrownSurface
import com.example.ui.theme.ScoutGreenAccent
import com.example.ui.theme.ScoutLightBrownBg
import com.example.ui.theme.ScoutSoftWhiteText
import com.example.ui.theme.ScoutWhiteText
import com.example.ui.theme.ScoutYellowAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RegistrationScreen(
    isSaving: Boolean,
    errorMessage: String?,
    onSubmitRegistration: (
        fullName: String,
        school: String,
        gudep: String,
        userLevel: UserLevel,
        phoneNumber: String,
        photoBase64: String?
    ) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var fullName by remember { mutableStateOf("") }
    var school by remember { mutableStateOf("") }
    var gudep by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf(UserLevel.SIAGA) }
    var levelMenuExpanded by remember { mutableStateOf(false) }
    var phoneNumber by remember { mutableStateOf("") }
    var photoBase64 by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    PhotoEncodingHelper.uriToCompressedBase64(context, uri)
                }
                photoBase64 = encoded
            }
        }
    }

    Scaffold(
        containerColor = ScoutLightBrownBg,
        topBar = {
            PramukaTopBar(
                subtitle = "Pendaftaran Diri (1 Kali)",
                actions = {
                    TextButton(onClick = {
                        signOutUser(credentialManager, scope, onLogout)
                    }) {
                        Text("Keluar", color = ScoutYellowAccent)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Lengkapi Data Keanggotaan Anda",
                    style = MaterialTheme.typography.titleLarge,
                    color = ScoutDarkBrownSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Halaman ini hanya muncul satu kali setelah pendaftaran pertama.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ScoutDarkBrownSurface.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )

                ProfileAvatar(
                    photoBase64 = photoBase64,
                    fullName = fullName.ifBlank { "PG" },
                    size = 96.dp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoutDarkBrownSurface,
                            contentColor = ScoutWhiteText
                        ),
                        modifier = Modifier.testTag("reg_pick_photo_button")
                    ) {
                        Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (photoBase64 == null) "Pilih Foto Profil (Opsional)" else "Ganti Foto")
                    }
                    if (photoBase64 != null) {
                        TextButton(onClick = { photoBase64 = null }) {
                            Text("Hapus", color = ScoutDarkBrownSurface)
                        }
                    }
                }

                ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        ScoutTextField(
                            value = fullName,
                            onValueChange = { fullName = it; validationError = null },
                            label = "Nama Lengkap *",
                            placeholder = "Contoh: Budi Santoso",
                            modifier = Modifier.testTag("reg_full_name_input")
                        )

                        ScoutTextField(
                            value = school,
                            onValueChange = { school = it; validationError = null },
                            label = "Asal Sekolah / Pangkalan *",
                            placeholder = "Contoh: SMAN 1 Nusantara",
                            modifier = Modifier.testTag("reg_school_input")
                        )

                        ScoutTextField(
                            value = gudep,
                            onValueChange = { gudep = it; validationError = null },
                            label = "Gugus Depan *",
                            placeholder = "Contoh: 01.023 - 01.024",
                            modifier = Modifier.testTag("reg_gudep_input")
                        )

                        Box(modifier = Modifier.fillMaxWidth()) {
                            ScoutTextField(
                                value = selectedLevel.label,
                                onValueChange = {},
                                label = "Tingkatan *",
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = "Pilih Tingkatan",
                                        tint = ScoutYellowAccent
                                    )
                                },
                                modifier = Modifier
                                    .testTag("reg_level_dropdown")
                                    .clickable { levelMenuExpanded = true }
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { levelMenuExpanded = true }
                            )
                            DropdownMenu(
                                expanded = levelMenuExpanded,
                                onDismissRequest = { levelMenuExpanded = false },
                                modifier = Modifier.background(ScoutDarkBrownSurface)
                            ) {
                                UserLevel.entries.forEach { level ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = level.label,
                                                color = if (level == selectedLevel) ScoutYellowAccent else ScoutWhiteText
                                            )
                                        },
                                        onClick = {
                                            selectedLevel = level
                                            levelMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        ScoutTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = "Nomor HP (Opsional)",
                            placeholder = "Contoh: 081234567890",
                            modifier = Modifier.testTag("reg_phone_input")
                        )

                        val shownError = validationError ?: errorMessage
                        if (!shownError.isNullOrBlank()) {
                            Text(
                                text = shownError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                when {
                                    fullName.trim().length < 2 -> validationError = "Nama lengkap minimal 2 karakter."
                                    school.trim().length < 2 -> validationError = "Asal sekolah wajib diisi."
                                    gudep.trim().isEmpty() -> validationError = "Gugus Depan wajib diisi."
                                    else -> onSubmitRegistration(
                                        fullName,
                                        school,
                                        gudep,
                                        selectedLevel,
                                        phoneNumber,
                                        photoBase64
                                    )
                                }
                            },
                            enabled = !isSaving,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScoutGreenAccent,
                                contentColor = ScoutWhiteText
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("reg_submit_button")
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    color = ScoutWhiteText,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Text(
                                    text = "Simpan & Masuk Beranda Utama",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile,
    onEnterDashboard: () -> Unit,
    onCreatePembinaAccount: (
        fullName: String,
        school: String,
        gudep: String,
        level: UserLevel,
        phone: String,
        email: String
    ) -> Unit,
    onLogoutComplete: () -> Unit,
    showBottomNav: Boolean = false,
    onBottomNavSelect: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var showCreateAccountDialog by remember { mutableStateOf(false) }

    val levelEnum = profile.levelEnum
    val isPembina = levelEnum.isPembina

    Scaffold(
        containerColor = ScoutLightBrownBg,
        topBar = {
            PramukaTopBar(subtitle = "Halaman Profil Anggota")
        },
        bottomBar = {
            if (showBottomNav) {
                PramukaBottomBar(
                    currentRoute = "profil",
                    onNavigate = onBottomNavSelect
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Foto Profil (dari Firestore; default avatar jika kosong)
                ProfileAvatar(
                    photoBase64 = profile.photoBase64,
                    fullName = profile.fullName,
                    size = 116.dp,
                    modifier = Modifier.testTag("profile_avatar")
                )

                // 2. Sapaan Dinamis & 3. Teks Tingkatan
                ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = levelEnum.dynamicGreeting(profile.fullName),
                            style = MaterialTheme.typography.headlineSmall,
                            color = ScoutWhiteText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("profile_dynamic_greeting")
                        )

                        Surface(
                            color = ScoutYellowAccent,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Badge,
                                    contentDescription = null,
                                    tint = ScoutDarkBrownSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Tingkatan: ${profile.userLevel}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ScoutDarkBrownSurface,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("profile_user_level")
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                tint = ScoutSoftWhiteText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${profile.school} • Gudep ${profile.gudep}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScoutSoftWhiteText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // 4. Tombol 1: MASUK KE DASHBOARD -> Beranda Utama
                Button(
                    onClick = onEnterDashboard,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScoutGreenAccent,
                        contentColor = ScoutWhiteText
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("profile_enter_dashboard_button")
                ) {
                    Icon(Icons.Filled.Dashboard, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "MASUK KE DASHBOARD",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                // 5. Tombol 2: BUAT AKUN BARU (HANYA TERLIHAT + BISA DITEKAN OLEH Pembina / Pembina Pendamping)
                if (isPembina) {
                    Button(
                        onClick = { showCreateAccountDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoutYellowAccent,
                            contentColor = ScoutDarkBrownSurface
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("profile_create_account_button")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "BUAT AKUN BARU",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 6. Tombol 3: LOGOUT (SELALU TERLIHAT SEMUA Pengguna; JANGAN hapus isRegistered)
                Button(
                    onClick = {
                        signOutUser(credentialManager, scope) {
                            onLogoutComplete()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScoutDarkBrownSurface,
                        contentColor = ScoutWhiteText
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("profile_logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "LOGOUT",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showCreateAccountDialog) {
        CreatePembinaAccountDialog(
            defaultSchool = profile.school,
            defaultGudep = profile.gudep,
            onDismiss = { showCreateAccountDialog = false },
            onSave = { name, school, gudep, level, phone, email ->
                onCreatePembinaAccount(name, school, gudep, level, phone, email)
                showCreateAccountDialog = false
            }
        )
    }
}

@Composable
fun CreatePembinaAccountDialog(
    defaultSchool: String,
    defaultGudep: String,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        school: String,
        gudep: String,
        level: UserLevel,
        phone: String,
        email: String
    ) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var school by remember { mutableStateOf(defaultSchool) }
    var gudep by remember { mutableStateOf(defaultGudep) }
    var selectedLevel by remember { mutableStateOf(UserLevel.PEMBINA) }
    var levelExpanded by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ScoutDarkBrownSurface,
        titleContentColor = ScoutWhiteText,
        textContentColor = ScoutWhiteText,
        title = {
            Text("Buat Akun Pembina Baru", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Tambahkan akun Pembina atau Pembina Pendamping baru ke Firestore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ScoutSoftWhiteText
                )
                ScoutTextField(
                    value = fullName,
                    onValueChange = { fullName = it; errorMsg = null },
                    label = "Nama Lengkap *"
                )
                ScoutTextField(
                    value = school,
                    onValueChange = { school = it; errorMsg = null },
                    label = "Asal Sekolah *"
                )
                ScoutTextField(
                    value = gudep,
                    onValueChange = { gudep = it; errorMsg = null },
                    label = "Gugus Depan *"
                )
                Box {
                    ScoutTextField(
                        value = selectedLevel.label,
                        onValueChange = {},
                        label = "Tingkatan Pembina *",
                        readOnly = true,
                        trailingIcon = {
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = ScoutYellowAccent)
                        }
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { levelExpanded = true }
                    )
                    DropdownMenu(
                        expanded = levelExpanded,
                        onDismissRequest = { levelExpanded = false },
                        modifier = Modifier.background(ScoutDarkBrownSurface)
                    ) {
                        listOf(UserLevel.PEMBINA, UserLevel.PEMBINA_PENDAMPING).forEach { lvl ->
                            DropdownMenuItem(
                                text = { Text(lvl.label, color = ScoutWhiteText) },
                                onClick = {
                                    selectedLevel = lvl
                                    levelExpanded = false
                                }
                            )
                        }
                    }
                }
                ScoutTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email (Opsional)"
                )
                ScoutTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Nomor HP (Opsional)"
                )
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.trim().length < 2 || school.trim().length < 2 || gudep.trim().isEmpty()) {
                        errorMsg = "Nama, sekolah, dan gudep wajib diisi."
                    } else {
                        onSave(fullName, school, gudep, selectedLevel, phone, email)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScoutGreenAccent,
                    contentColor = ScoutWhiteText
                )
            ) {
                Text("Simpan ke Firestore")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = ScoutYellowAccent)
            }
        }
    )
}
