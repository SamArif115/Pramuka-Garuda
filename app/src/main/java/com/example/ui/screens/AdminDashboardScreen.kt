package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AnnouncementItem
import com.example.model.ManagedAccount
import com.example.model.ScoutActivity
import com.example.model.ScoutMaterial
import com.example.model.UserLevel
import com.example.model.UserProfile
import com.example.ui.theme.ScoutDarkBrownBorder
import com.example.ui.theme.ScoutDarkBrownSurface
import com.example.ui.theme.ScoutGreenAccent
import com.example.ui.theme.ScoutLightBrownBg
import com.example.ui.theme.ScoutSoftWhiteText
import com.example.ui.theme.ScoutWhiteText
import com.example.ui.theme.ScoutYellowAccent

@Composable
fun AdminDashboardScreen(
    profile: UserProfile,
    adminUnlocked: Boolean,
    managedAccounts: List<ManagedAccount>,
    materials: List<ScoutMaterial>,
    activities: List<ScoutActivity>,
    announcements: List<AnnouncementItem>,
    onBack: () -> Unit,
    onOpenMonetizationGate: (MonetizationChoice?) -> Unit,
    onSaveAccount: (id: String?, name: String, school: String, gudep: String, level: String, phone: String, email: String) -> Unit,
    onDeleteAccount: (String) -> Unit,
    onSaveMaterial: (id: String?, title: String, category: String, targetLevel: String, content: String) -> Unit,
    onDeleteMaterial: (String) -> Unit,
    onSaveActivity: (id: String?, title: String, dateLabel: String, location: String, targetLevel: String, description: String) -> Unit,
    onDeleteActivity: (String) -> Unit,
    onSaveAnnouncement: (id: String?, title: String, subtitle: String, badge: String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onSaveWebsiteUrl: (String) -> Unit,
    onLockAdminAccess: () -> Unit
) {
    BackHandler(onBack = onBack)

    if (!adminUnlocked) {
        Scaffold(
            containerColor = ScoutLightBrownBg,
            topBar = {
                PramukaTopBar(subtitle = "Dashboard Admin Terkunci", onBackClick = onBack)
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                ScoutDarkCard(modifier = Modifier.widthIn(max = 520.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = ScoutYellowAccent,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Dashboard Admin Terkunci",
                        style = MaterialTheme.typography.titleLarge,
                        color = ScoutWhiteText
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Status adminAccess = false. Silakan Nonton Iklan atau Bayar terlebih dahulu untuk membuka Dashboard Admin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ScoutSoftWhiteText
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { onOpenMonetizationGate(MonetizationChoice.WATCH_AD) },
                        colors = ButtonDefaults.buttonColors(containerColor = ScoutGreenAccent, contentColor = ScoutWhiteText),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Nonton Iklan (Buka Admin)")
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onOpenMonetizationGate(MonetizationChoice.PAY_UPGRADE) },
                        colors = ButtonDefaults.buttonColors(containerColor = ScoutYellowAccent, contentColor = ScoutDarkBrownSurface),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Bayar (Buka Admin + Hapus Iklan)")
                    }
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Anggota", "Materi & Giat", "Pengumuman", "Akses")

    var showAccountDialog by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<ManagedAccount?>(null) }
    var showMaterialDialog by remember { mutableStateOf(false) }
    var editingMaterial by remember { mutableStateOf<ScoutMaterial?>(null) }
    var showActivityDialog by remember { mutableStateOf(false) }
    var editingActivity by remember { mutableStateOf<ScoutActivity?>(null) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<AnnouncementItem?>(null) }

    Scaffold(
        containerColor = ScoutLightBrownBg,
        topBar = {
            PramukaTopBar(
                subtitle = "Dashboard Admin (Terbuka)",
                onBackClick = onBack,
                actions = {
                    Surface(
                        color = ScoutGreenAccent,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.LockOpen, contentDescription = null, tint = ScoutYellowAccent, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Admin Aktif", style = MaterialTheme.typography.labelSmall, color = ScoutWhiteText)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = ScoutDarkBrownSurface,
                contentColor = ScoutWhiteText,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = ScoutYellowAccent
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                color = if (selectedTab == index) ScoutYellowAccent else ScoutWhiteText,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            // Kelola Anggota (Semua Tabel #4E342E + teks putih)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tabel Kelola Anggota",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ScoutDarkBrownSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = { editingAccount = null; showAccountDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = ScoutGreenAccent, contentColor = ScoutWhiteText),
                                    modifier = Modifier.testTag("admin_add_member_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Tambah Anggota")
                                }
                            }

                            AdminTableCard(
                                headers = listOf("Nama Lengkap" to 150.dp, "Tingkatan" to 130.dp, "Gudep / Sekolah" to 160.dp, "Aksi" to 96.dp)
                            ) {
                                // Current active user row
                                AdminTableRow(
                                    cells = listOf(
                                        "${profile.fullName} (Anda)" to 150.dp,
                                        profile.userLevel to 130.dp,
                                        "${profile.gudep} • ${profile.school}" to 160.dp
                                    ),
                                    actionSlot = {
                                        Text("Aktif", color = ScoutYellowAccent, style = MaterialTheme.typography.labelSmall)
                                    }
                                )
                                managedAccounts.forEach { acc ->
                                    AdminTableRow(
                                        cells = listOf(
                                            acc.fullName to 150.dp,
                                            acc.userLevel to 130.dp,
                                            "${acc.gudep} • ${acc.school}" to 160.dp
                                        ),
                                        actionSlot = {
                                            Row {
                                                IconButton(onClick = { editingAccount = acc; showAccountDialog = true }, modifier = Modifier.size(40.dp)) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "Edit anggota", tint = ScoutYellowAccent, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { onDeleteAccount(acc.id) }, modifier = Modifier.size(40.dp)) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus anggota", tint = ScoutWhiteText, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        1 -> {
                            // Tambah/Edit Materi & Kegiatan
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Tabel Materi Pramuka", style = MaterialTheme.typography.titleMedium, color = ScoutDarkBrownSurface, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = { editingMaterial = null; showMaterialDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = ScoutGreenAccent, contentColor = ScoutWhiteText)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Tambah Materi")
                                }
                            }

                            AdminTableCard(
                                headers = listOf("Judul Materi" to 170.dp, "Kategori" to 120.dp, "Sasaran" to 100.dp, "Aksi" to 96.dp)
                            ) {
                                materials.forEach { mat ->
                                    AdminTableRow(
                                        cells = listOf(mat.title to 170.dp, mat.category to 120.dp, mat.targetLevel to 100.dp),
                                        actionSlot = {
                                            Row {
                                                IconButton(onClick = { editingMaterial = mat; showMaterialDialog = true }, modifier = Modifier.size(40.dp)) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "Edit materi", tint = ScoutYellowAccent, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { onDeleteMaterial(mat.id) }, modifier = Modifier.size(40.dp)) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus materi", tint = ScoutWhiteText, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Tabel Kegiatan Pramuka", style = MaterialTheme.typography.titleMedium, color = ScoutDarkBrownSurface, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = { editingActivity = null; showActivityDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = ScoutGreenAccent, contentColor = ScoutWhiteText)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Tambah Kegiatan")
                                }
                            }

                            AdminTableCard(
                                headers = listOf("Nama Kegiatan" to 170.dp, "Jadwal" to 140.dp, "Lokasi" to 140.dp, "Aksi" to 96.dp)
                            ) {
                                activities.forEach { act ->
                                    AdminTableRow(
                                        cells = listOf(act.title to 170.dp, act.dateLabel to 140.dp, act.location to 140.dp),
                                        actionSlot = {
                                            Row {
                                                IconButton(onClick = { editingActivity = act; showActivityDialog = true }, modifier = Modifier.size(40.dp)) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "Edit kegiatan", tint = ScoutYellowAccent, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { onDeleteActivity(act.id) }, modifier = Modifier.size(40.dp)) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus kegiatan", tint = ScoutWhiteText, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        2 -> {
                            // Kirim Pengumuman (untuk Slider Beranda)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Tabel Pengumuman Slider", style = MaterialTheme.typography.titleMedium, color = ScoutDarkBrownSurface, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = { editingAnnouncement = null; showAnnouncementDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = ScoutGreenAccent, contentColor = ScoutWhiteText),
                                    modifier = Modifier.testTag("admin_add_announcement_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Kirim Pengumuman")
                                }
                            }

                            AdminTableCard(
                                headers = listOf("Label" to 90.dp, "Judul Pengumuman" to 170.dp, "Isi Singkat" to 180.dp, "Aksi" to 96.dp)
                            ) {
                                announcements.forEach { ann ->
                                    AdminTableRow(
                                        cells = listOf(ann.badge to 90.dp, ann.title to 170.dp, ann.subtitle to 180.dp),
                                        actionSlot = {
                                            Row {
                                                IconButton(onClick = { editingAnnouncement = ann; showAnnouncementDialog = true }, modifier = Modifier.size(40.dp)) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "Edit pengumuman", tint = ScoutYellowAccent, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { onDeleteAnnouncement(ann.id) }, modifier = Modifier.size(40.dp)) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Hapus pengumuman", tint = ScoutWhiteText, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        3 -> {
                            // Pengaturan Akses
                            Text("Tabel Pengaturan Akses", style = MaterialTheme.typography.titleMedium, color = ScoutDarkBrownSurface, fontWeight = FontWeight.Bold)
                            AdminTableCard(
                                headers = listOf("Parameter Akses" to 180.dp, "Nilai Saat Ini" to 140.dp, "Keterangan" to 190.dp)
                            ) {
                                AdminTableRow(
                                    cells = listOf(
                                        "isRegistered" to 180.dp,
                                        profile.isRegistered.toString() to 140.dp,
                                        "Pendaftaran 1x selesai" to 190.dp
                                    )
                                )
                                AdminTableRow(
                                    cells = listOf(
                                        "userLevel" to 180.dp,
                                        profile.userLevel to 140.dp,
                                        (if (profile.levelEnum.isPembina) "Akses Buat Akun Baru aktif" else "Anggota satuan") to 190.dp
                                    )
                                )
                                AdminTableRow(
                                    cells = listOf(
                                        "adminAccess" to 180.dp,
                                        adminUnlocked.toString() to 140.dp,
                                        "Terbuka setelah Rewarded Ad/Bayar" to 190.dp
                                    )
                                )
                                AdminTableRow(
                                    cells = listOf(
                                        "adminAccessExpireDate" to 180.dp,
                                        profile.formattedAdminExpireDate() to 140.dp,
                                        "Otomatis nonaktif setelah 7 hari" to 190.dp
                                    )
                                )
                                AdminTableRow(
                                    cells = listOf(
                                        "adsRemoved" to 180.dp,
                                        profile.adsRemoved.toString() to 140.dp,
                                        (if (profile.adsRemoved) "Bebas Iklan" else "Banner iklan aktif") to 190.dp
                                    )
                                )
                                AdminTableRow(
                                    cells = listOf(
                                        "websiteUrl" to 180.dp,
                                        profile.effectiveWebsiteUrl to 140.dp,
                                        "Link portal web & HP" to 190.dp
                                    )
                                )
                            }

                            var websiteUrlInput by remember(profile.websiteUrl) {
                                mutableStateOf(profile.effectiveWebsiteUrl)
                            }
                            val isWebsiteUrlValid = remember(websiteUrlInput) {
                                val trimmed = websiteUrlInput.trim()
                                (trimmed.startsWith("https://") || trimmed.startsWith("http://")) && trimmed.length in 10..300
                            }

                            ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Language,
                                        contentDescription = null,
                                        tint = ScoutYellowAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = "Pengaturan Alamat Link Website",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ScoutYellowAccent
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Atur alamat website yang ditampilkan pada Beranda untuk diakses dari peramban komputer/laptop maupun HP Android.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ScoutSoftWhiteText
                                )
                                Spacer(Modifier.height(10.dp))
                                ScoutTextField(
                                    value = websiteUrlInput,
                                    onValueChange = { websiteUrlInput = it },
                                    label = "Alamat Link Website (https://...)",
                                    placeholder = UserProfile.DEFAULT_WEBSITE_URL,
                                    modifier = Modifier.testTag("admin_website_url_input")
                                )
                                if (!isWebsiteUrlValid && websiteUrlInput.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Gunakan URL valid diawali https:// atau http:// (maksimal 300 karakter).",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ScoutYellowAccent
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = { onSaveWebsiteUrl(websiteUrlInput.trim()) },
                                    enabled = isWebsiteUrlValid,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ScoutGreenAccent,
                                        contentColor = ScoutWhiteText
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_save_website_url_button")
                                ) {
                                    Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Simpan Link Website")
                                }
                            }

                            ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Kontrol Keamanan Sesi Admin", style = MaterialTheme.typography.titleSmall, color = ScoutYellowAccent)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Anda dapat mengunci kembali Dashboard Admin ke status default (adminAccess = false) untuk verifikasi gerbang akses.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ScoutSoftWhiteText
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        onLockAdminAccess()
                                        onBack()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ScoutYellowAccent, contentColor = ScoutDarkBrownSurface),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Kunci Kembali Dashboard Admin")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAccountDialog) {
        AdminAccountDialog(
            existing = editingAccount,
            defaultSchool = profile.school,
            defaultGudep = profile.gudep,
            onDismiss = { showAccountDialog = false },
            onSave = { name, school, gudep, level, phone, email ->
                onSaveAccount(editingAccount?.id, name, school, gudep, level, phone, email)
                showAccountDialog = false
            }
        )
    }

    if (showMaterialDialog) {
        AdminMaterialDialog(
            existing = editingMaterial,
            onDismiss = { showMaterialDialog = false },
            onSave = { title, category, targetLevel, content ->
                onSaveMaterial(editingMaterial?.id, title, category, targetLevel, content)
                showMaterialDialog = false
            }
        )
    }

    if (showActivityDialog) {
        AdminActivityDialog(
            existing = editingActivity,
            onDismiss = { showActivityDialog = false },
            onSave = { title, dateLabel, location, targetLevel, description ->
                onSaveActivity(editingActivity?.id, title, dateLabel, location, targetLevel, description)
                showActivityDialog = false
            }
        )
    }

    if (showAnnouncementDialog) {
        AdminAnnouncementDialog(
            existing = editingAnnouncement,
            onDismiss = { showAnnouncementDialog = false },
            onSave = { title, subtitle, badge ->
                onSaveAnnouncement(editingAnnouncement?.id, title, subtitle, badge)
                showAnnouncementDialog = false
            }
        )
    }
}

@Composable
private fun AdminTableCard(
    headers: List<Pair<String, Dp>>,
    rowsContent: @Composable () -> Unit
) {
    Surface(
        color = ScoutDarkBrownSurface,
        contentColor = ScoutWhiteText,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ScoutDarkBrownBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_table")
    ) {
        Column(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .background(ScoutDarkBrownBorder.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(vertical = 10.dp, horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                headers.forEach { (title, width) ->
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = ScoutYellowAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(width).padding(end = 8.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            rowsContent()
        }
    }
}

@Composable
private fun AdminTableRow(
    cells: List<Pair<String, Dp>>,
    actionSlot: (@Composable () -> Unit)? = null
) {
    Column {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            cells.forEach { (text, width) ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = ScoutWhiteText,
                    modifier = Modifier.width(width).padding(end = 8.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (actionSlot != null) {
                Box(modifier = Modifier.width(96.dp), contentAlignment = Alignment.CenterStart) {
                    actionSlot()
                }
            }
        }
        HorizontalDivider(color = ScoutDarkBrownBorder, thickness = 0.8.dp)
    }
}

@Composable
private fun AdminAccountDialog(
    existing: ManagedAccount?,
    defaultSchool: String,
    defaultGudep: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(existing?.fullName ?: "") }
    var school by remember { mutableStateOf(existing?.school ?: defaultSchool) }
    var gudep by remember { mutableStateOf(existing?.gudep ?: defaultGudep) }
    var level by remember { mutableStateOf(existing?.userLevel ?: UserLevel.PEMBINA.label) }
    var levelExpanded by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf(existing?.phoneNumber ?: "") }
    var email by remember { mutableStateOf(existing?.email ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ScoutDarkBrownSurface,
        titleContentColor = ScoutWhiteText,
        textContentColor = ScoutWhiteText,
        title = { Text(if (existing == null) "Tambah Anggota / Pembina" else "Edit Anggota") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScoutTextField(value = name, onValueChange = { name = it }, label = "Nama Lengkap *")
                ScoutTextField(value = school, onValueChange = { school = it }, label = "Asal Sekolah *")
                ScoutTextField(value = gudep, onValueChange = { gudep = it }, label = "Gugus Depan *")
                Box {
                    ScoutTextField(
                        value = level,
                        onValueChange = {},
                        label = "Tingkatan *",
                        readOnly = true,
                        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = ScoutYellowAccent) }
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { levelExpanded = true })
                    DropdownMenu(expanded = levelExpanded, onDismissRequest = { levelExpanded = false }, modifier = Modifier.background(ScoutDarkBrownSurface)) {
                        UserLevel.allLabels.forEach { lbl ->
                            DropdownMenuItem(text = { Text(lbl, color = ScoutWhiteText) }, onClick = { level = lbl; levelExpanded = false })
                        }
                    }
                }
                ScoutTextField(value = phone, onValueChange = { phone = it }, label = "Nomor HP (Opsional)")
                ScoutTextField(value = email, onValueChange = { email = it }, label = "Email (Opsional)")
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.trim().length >= 2 && school.trim().length >= 2 && gudep.isNotBlank()) onSave(name, school, gudep, level, phone, email) },
                colors = ButtonDefaults.buttonColors(containerColor = ScoutGreenAccent, contentColor = ScoutWhiteText)
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = ScoutYellowAccent) } }
    )
}

@Composable
private fun AdminMaterialDialog(
    existing: ScoutMaterial?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Keterampilan") }
    var targetLevel by remember { mutableStateOf(existing?.targetLevel ?: "Semua") }
    var levelExpanded by remember { mutableStateOf(false) }
    var content by remember { mutableStateOf(existing?.content ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ScoutDarkBrownSurface,
        titleContentColor = ScoutWhiteText,
        textContentColor = ScoutWhiteText,
        title = { Text(if (existing == null) "Tambah Materi" else "Edit Materi") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScoutTextField(value = title, onValueChange = { title = it }, label = "Judul Materi *")
                ScoutTextField(value = category, onValueChange = { category = it }, label = "Kategori *")
                Box {
                    ScoutTextField(
                        value = targetLevel,
                        onValueChange = {},
                        label = "Tingkatan Sasaran *",
                        readOnly = true,
                        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = ScoutYellowAccent) }
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { levelExpanded = true })
                    DropdownMenu(expanded = levelExpanded, onDismissRequest = { levelExpanded = false }, modifier = Modifier.background(ScoutDarkBrownSurface)) {
                        UserLevel.targetFilterLabels.forEach { lbl ->
                            DropdownMenuItem(text = { Text(lbl, color = ScoutWhiteText) }, onClick = { targetLevel = lbl; levelExpanded = false })
                        }
                    }
                }
                ScoutTextField(value = content, onValueChange = { content = it }, label = "Isi Materi *", singleLine = false, minLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.trim().length >= 2 && category.trim().length >= 2 && content.trim().length >= 2) onSave(title, category, targetLevel, content) },
                colors = ButtonDefaults.buttonColors(containerColor = ScoutGreenAccent, contentColor = ScoutWhiteText)
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = ScoutYellowAccent) } }
    )
}

@Composable
private fun AdminActivityDialog(
    existing: ScoutActivity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var dateLabel by remember { mutableStateOf(existing?.dateLabel ?: "") }
    var location by remember { mutableStateOf(existing?.location ?: "") }
    var targetLevel by remember { mutableStateOf(existing?.targetLevel ?: "Semua") }
    var levelExpanded by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf(existing?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ScoutDarkBrownSurface,
        titleContentColor = ScoutWhiteText,
        textContentColor = ScoutWhiteText,
        title = { Text(if (existing == null) "Tambah Kegiatan" else "Edit Kegiatan") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScoutTextField(value = title, onValueChange = { title = it }, label = "Nama Kegiatan *")
                ScoutTextField(value = dateLabel, onValueChange = { dateLabel = it }, label = "Tanggal & Waktu *")
                ScoutTextField(value = location, onValueChange = { location = it }, label = "Lokasi *")
                Box {
                    ScoutTextField(
                        value = targetLevel,
                        onValueChange = {},
                        label = "Tingkatan Sasaran *",
                        readOnly = true,
                        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = ScoutYellowAccent) }
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { levelExpanded = true })
                    DropdownMenu(expanded = levelExpanded, onDismissRequest = { levelExpanded = false }, modifier = Modifier.background(ScoutDarkBrownSurface)) {
                        UserLevel.targetFilterLabels.forEach { lbl ->
                            DropdownMenuItem(text = { Text(lbl, color = ScoutWhiteText) }, onClick = { targetLevel = lbl; levelExpanded = false })
                        }
                    }
                }
                ScoutTextField(value = description, onValueChange = { description = it }, label = "Deskripsi *", singleLine = false, minLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length >= 2 && dateLabel.trim().length >= 2 && location.trim().length >= 2 && description.trim().length >= 2) {
                        onSave(title, dateLabel, location, targetLevel, description)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ScoutGreenAccent, contentColor = ScoutWhiteText)
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = ScoutYellowAccent) } }
    )
}

@Composable
private fun AdminAnnouncementDialog(
    existing: AnnouncementItem?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var badge by remember { mutableStateOf(existing?.badge ?: "Info") }
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var subtitle by remember { mutableStateOf(existing?.subtitle ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ScoutDarkBrownSurface,
        titleContentColor = ScoutWhiteText,
        textContentColor = ScoutWhiteText,
        title = { Text(if (existing == null) "Kirim Pengumuman Slider" else "Edit Pengumuman") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScoutTextField(value = badge, onValueChange = { badge = it }, label = "Label Kategori *")
                ScoutTextField(value = title, onValueChange = { title = it }, label = "Judul Pengumuman *")
                ScoutTextField(value = subtitle, onValueChange = { subtitle = it }, label = "Isi Pengumuman *", singleLine = false, minLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.trim().length >= 2 && subtitle.trim().length >= 2 && badge.isNotBlank()) onSave(title, subtitle, badge) },
                colors = ButtonDefaults.buttonColors(containerColor = ScoutGreenAccent, contentColor = ScoutWhiteText)
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = ScoutYellowAccent) } }
    )
}
