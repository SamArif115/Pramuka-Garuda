package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PhotoEncodingHelper
import com.example.model.AnnouncementItem
import com.example.model.ScoutActivity
import com.example.model.ScoutCurriculumData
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun TingkatanScreen(
    currentUserLevel: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = ScoutLightBrownBg,
        topBar = {
            PramukaTopBar(subtitle = "Tingkatan Pramuka", onBackClick = onBack)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }
                items(ScoutCurriculumData.tingkatanGuides) { guide ->
                    val isUserLevel = guide.level.label.equals(currentUserLevel, ignoreCase = true)
                    ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = guide.level.label,
                                style = MaterialTheme.typography.titleLarge,
                                color = ScoutYellowAccent
                            )
                            Surface(
                                color = if (isUserLevel) ScoutGreenAccent else ScoutDarkBrownBorder,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = if (isUserLevel) "Tingkatan Anda" else guide.ageRange,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ScoutWhiteText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Satuan: ${guide.unitName} • Warna Tanda: ${guide.colorBadgeHexLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ScoutSoftWhiteText
                        )
                        Spacer(Modifier.height(8.dp))
                        guide.requirementsSummary.forEach { point ->
                            Text(
                                text = "• $point",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScoutWhiteText,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun MateriScreen(
    materials: List<ScoutMaterial>,
    onBack: () -> Unit,
    onBottomNavSelect: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedFilter by remember { mutableStateOf("Semua") }
    var selectedMaterial by remember { mutableStateOf<ScoutMaterial?>(null) }

    val filtered = remember(materials, selectedFilter) {
        if (selectedFilter == "Semua") {
            materials
        } else {
            materials.filter {
                it.targetLevel.equals("Semua", ignoreCase = true) ||
                    it.targetLevel.equals(selectedFilter, ignoreCase = true)
            }
        }
    }

    Scaffold(
        containerColor = ScoutLightBrownBg,
        topBar = {
            PramukaTopBar(subtitle = "Materi Pramuka", onBackClick = onBack)
        },
        bottomBar = {
            PramukaBottomBar(currentRoute = "materi", onNavigate = onBottomNavSelect)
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
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UserLevel.targetFilterLabels.forEach { label ->
                        val active = selectedFilter == label
                        FilterChip(
                            selected = active,
                            onClick = { selectedFilter = label },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ScoutDarkBrownSurface,
                                labelColor = ScoutWhiteText,
                                selectedContainerColor = ScoutGreenAccent,
                                selectedLabelColor = ScoutWhiteText
                            )
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Belum ada materi untuk filter ini.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ScoutSoftWhiteText
                                )
                            }
                        }
                    }
                    items(filtered, key = { it.id }) { mat ->
                        ScoutDarkCard(
                            onClick = { selectedMaterial = mat },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = mat.category,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ScoutYellowAccent
                                )
                                Text(
                                    text = mat.targetLevel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ScoutSoftWhiteText
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = mat.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = ScoutWhiteText
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = mat.content,
                                style = MaterialTheme.typography.bodySmall,
                                color = ScoutSoftWhiteText,
                                maxLines = 3
                            )
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (selectedMaterial != null) {
        val mat = selectedMaterial!!
        AlertDialog(
            onDismissRequest = { selectedMaterial = null },
            containerColor = ScoutDarkBrownSurface,
            titleContentColor = ScoutWhiteText,
            textContentColor = ScoutWhiteText,
            title = { Text(mat.title) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${mat.category} • Sasaran: ${mat.targetLevel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ScoutYellowAccent
                    )
                    Text(
                        text = mat.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ScoutWhiteText
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedMaterial = null }) {
                    Text("Tutup", color = ScoutYellowAccent)
                }
            }
        )
    }
}

@Composable
fun KegiatanScreen(
    activities: List<ScoutActivity>,
    onToggleJoin: (ScoutActivity) -> Unit,
    onBack: () -> Unit,
    onBottomNavSelect: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = ScoutLightBrownBg,
        topBar = {
            PramukaTopBar(subtitle = "Kegiatan Pramuka", onBackClick = onBack)
        },
        bottomBar = {
            PramukaBottomBar(currentRoute = "kegiatan", onNavigate = onBottomNavSelect)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }
                items(activities, key = { it.id }) { act ->
                    ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = ScoutYellowAccent,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = act.targetLevel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ScoutDarkBrownSurface,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (act.joined) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = ScoutYellowAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Terdaftar", style = MaterialTheme.typography.labelSmall, color = ScoutYellowAccent)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = act.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = ScoutWhiteText
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, tint = ScoutYellowAccent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(act.dateLabel, style = MaterialTheme.typography.bodySmall, color = ScoutSoftWhiteText)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = ScoutYellowAccent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(act.location, style = MaterialTheme.typography.bodySmall, color = ScoutSoftWhiteText)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = act.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ScoutWhiteText
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onToggleJoin(act) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (act.joined) ScoutDarkBrownBorder else ScoutGreenAccent,
                                contentColor = ScoutWhiteText
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (act.joined) "Batalkan Keikutsertaan" else "Ikuti Kegiatan")
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun PusatBantuanScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    val faqs = listOf(
        "Bagaimana cara membuka Dashboard Admin?" to "Buka Beranda Utama, lalu ketuk menu Dashboard Admin atau tombol di Banner Monetisasi. Pilih Nonton Iklan (5 detik) atau Bayar untuk mengaktifkan adminAccess.",
        "Mengapa saya langsung masuk ke Halaman Profil saat membuka aplikasi lagi?" to "Setelah Anda menyelesaikan Pendaftaran Diri satu kali, pembukaan aplikasi ke-2, ke-3, dan seterusnya otomatis menuju Halaman Profil sesuai alur Pramuka Garuda.",
        "Siapa yang bisa menggunakan tombol Buat Akun Baru?" to "Hanya anggota dengan tingkatan Pembina atau Pembina Pendamping yang dapat melihat dan menekan tombol Buat Akun Baru di Halaman Profil.",
        "Apakah data pendaftaran saya hilang saat Logout?" to "Tidak. Logout hanya mengeluarkan sesi Google Auth Anda, sementara status isRegistered tetap tersimpan aman di Firestore."
    )

    Scaffold(
        containerColor = ScoutLightBrownBg,
        topBar = {
            PramukaTopBar(subtitle = "Pusat Bantuan", onBackClick = onBack)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }
                items(faqs) { (q, a) ->
                    ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                        Text(text = q, style = MaterialTheme.typography.titleSmall, color = ScoutYellowAccent)
                        Spacer(Modifier.height(6.dp))
                        Text(text = a, style = MaterialTheme.typography.bodyMedium, color = ScoutWhiteText)
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun CariCepatScreen(
    materials: List<ScoutMaterial>,
    activities: List<ScoutActivity>,
    announcements: List<AnnouncementItem>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var query by remember { mutableStateOf("") }
    val cleanQuery = query.trim()

    val matchedMaterials = remember(materials, cleanQuery) {
        if (cleanQuery.isEmpty()) materials else materials.filter {
            it.title.contains(cleanQuery, ignoreCase = true) ||
                it.category.contains(cleanQuery, ignoreCase = true) ||
                it.content.contains(cleanQuery, ignoreCase = true)
        }
    }
    val matchedActivities = remember(activities, cleanQuery) {
        if (cleanQuery.isEmpty()) activities else activities.filter {
            it.title.contains(cleanQuery, ignoreCase = true) ||
                it.location.contains(cleanQuery, ignoreCase = true)
        }
    }
    val matchedAnnouncements = remember(announcements, cleanQuery) {
        if (cleanQuery.isEmpty()) announcements else announcements.filter {
            it.title.contains(cleanQuery, ignoreCase = true) ||
                it.subtitle.contains(cleanQuery, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = ScoutLightBrownBg,
        topBar = {
            PramukaTopBar(subtitle = "Cari Cepat", onBackClick = onBack)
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
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScoutTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = "Cari Materi, Kegiatan, atau Pengumuman",
                    placeholder = "Ketik kata kunci (contoh: Morse, Persami)...",
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = ScoutYellowAccent)
                    }
                )

                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(matchedMaterials, key = { "m_${it.id}" }) { mat ->
                        ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Materi • ${mat.category}", style = MaterialTheme.typography.labelSmall, color = ScoutYellowAccent)
                            Text(mat.title, style = MaterialTheme.typography.titleMedium, color = ScoutWhiteText)
                            Text(mat.content, style = MaterialTheme.typography.bodySmall, color = ScoutSoftWhiteText, maxLines = 2)
                        }
                    }
                    items(matchedActivities, key = { "a_${it.id}" }) { act ->
                        ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Kegiatan • ${act.dateLabel}", style = MaterialTheme.typography.labelSmall, color = ScoutYellowAccent)
                            Text(act.title, style = MaterialTheme.typography.titleMedium, color = ScoutWhiteText)
                            Text(act.location, style = MaterialTheme.typography.bodySmall, color = ScoutSoftWhiteText)
                        }
                    }
                    items(matchedAnnouncements, key = { "n_${it.id}" }) { ann ->
                        ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Pengumuman • ${ann.badge}", style = MaterialTheme.typography.labelSmall, color = ScoutYellowAccent)
                            Text(ann.title, style = MaterialTheme.typography.titleMedium, color = ScoutWhiteText)
                            Text(ann.subtitle, style = MaterialTheme.typography.bodySmall, color = ScoutSoftWhiteText)
                        }
                    }
                    if (matchedMaterials.isEmpty() && matchedActivities.isEmpty() && matchedAnnouncements.isEmpty()) {
                        item {
                            ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Tidak ditemukan hasil untuk \"$query\".", color = ScoutSoftWhiteText)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToolsScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    // Real SensorManager Compass
    var azimuthDegrees by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (accelSensor == null || magSensor == null) {
            sensorAvailable = false
            onDispose { }
        } else {
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasGravity = false
            var hasMag = false
            val rotationMatrix = FloatArray(9)
            val orientation = FloatArray(3)

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                    }
                    if (hasGravity && hasMag) {
                        if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                            azimuthDegrees = (deg + 360f) % 360f
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    // Morse Translator
    var plainText by remember { mutableStateOf("PRAMUKA") }
    val morseResult = remember(plainText) { textToMorse(plainText) }
    var isPlayingMorse by remember { mutableStateOf(false) }

    // Team Point Counter
    var scoreA by remember { mutableIntStateOf(0) }
    var scoreB by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = ScoutLightBrownBg,
        topBar = {
            PramukaTopBar(subtitle = "Tools Lapangan Pramuka", onBackClick = onBack)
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
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Kompas Magnetik Nyata
                ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Explore, contentDescription = null, tint = ScoutYellowAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("Kompas Bidik Sensor", style = MaterialTheme.typography.titleMedium, color = ScoutWhiteText)
                    }
                    Spacer(Modifier.height(10.dp))
                    if (!sensorAvailable) {
                        Text(
                            text = "Sensor magnetik tidak tersedia pada perangkat/emulator ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ScoutSoftWhiteText
                        )
                    } else {
                        val cardinal = azimuthToCardinal(azimuthDegrees)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Canvas(modifier = Modifier.size(110.dp)) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val radius = size.minDimension / 2f - 6f
                                drawCircle(color = ScoutDarkBrownBorder, radius = radius, center = center)
                                rotate(degrees = -azimuthDegrees, pivot = center) {
                                    drawLine(
                                        color = ScoutYellowAccent,
                                        start = center,
                                        end = Offset(center.x, center.y - radius * 0.78f),
                                        strokeWidth = 7f,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = ScoutGreenAccent,
                                        start = center,
                                        end = Offset(center.x, center.y + radius * 0.65f),
                                        strokeWidth = 7f,
                                        cap = StrokeCap.Round
                                    )
                                }
                                drawCircle(color = ScoutWhiteText, radius = 6f, center = center)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${azimuthDegrees.roundToInt()}°",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = ScoutYellowAccent
                                )
                                Text(
                                    text = "Arah: $cardinal",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ScoutWhiteText
                                )
                            }
                        }
                    }
                }

                // 2. Penerjemah Sandi Morse
                ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = ScoutYellowAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("Penerjemah Sandi Morse", style = MaterialTheme.typography.titleMedium, color = ScoutWhiteText)
                    }
                    Spacer(Modifier.height(10.dp))
                    ScoutTextField(
                        value = plainText,
                        onValueChange = { plainText = it },
                        label = "Teks Biasa"
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = ScoutLightBrownBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = morseResult.ifBlank { "-" },
                            style = MaterialTheme.typography.titleMedium,
                            color = ScoutDarkBrownSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (!isPlayingMorse && morseResult.isNotBlank()) {
                                isPlayingMorse = true
                                scope.launch {
                                    playMorseSignal(morseResult) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    isPlayingMorse = false
                                }
                            }
                        },
                        enabled = !isPlayingMorse && morseResult.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoutGreenAccent,
                            contentColor = ScoutWhiteText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isPlayingMorse) "Memainkan Ketukan Morse..." else "Bunyikan & Getar Sandi Morse")
                    }
                }

                // 3. Papan Poin Regu / Sangga
                ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Penghitung Poin Lomba Regu", style = MaterialTheme.typography.titleMedium, color = ScoutWhiteText)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ScoreColumn(
                            label = "Regu Elang",
                            score = scoreA,
                            onMinus = { if (scoreA > 0) scoreA-- },
                            onPlus = { scoreA++ },
                            modifier = Modifier.weight(1f)
                        )
                        ScoreColumn(
                            label = "Regu Melati",
                            score = scoreB,
                            onMinus = { if (scoreB > 0) scoreB-- },
                            onPlus = { scoreB++ },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreColumn(
    label: String,
    score: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = ScoutDarkBrownBorder.copy(alpha = 0.4f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(12.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = ScoutYellowAccent)
            Text(score.toString(), style = MaterialTheme.typography.headlineMedium, color = ScoutWhiteText)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onMinus, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Remove, contentDescription = "Kurangi poin $label", tint = ScoutWhiteText)
                }
                IconButton(onClick = onPlus, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah poin $label", tint = ScoutYellowAccent)
                }
            }
        }
    }
}

@Composable
fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        school: String,
        gudep: String,
        level: UserLevel,
        phone: String,
        photoBase64: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var fullName by remember { mutableStateOf(profile.fullName) }
    var school by remember { mutableStateOf(profile.school) }
    var gudep by remember { mutableStateOf(profile.gudep) }
    var level by remember { mutableStateOf(profile.levelEnum) }
    var levelExpanded by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf(profile.phoneNumber ?: "") }
    var photoBase64 by remember { mutableStateOf(profile.photoBase64) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    PhotoEncodingHelper.uriToCompressedBase64(context, uri)
                }
                if (encoded != null) photoBase64 = encoded
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ScoutDarkBrownSurface,
        titleContentColor = ScoutWhiteText,
        textContentColor = ScoutWhiteText,
        title = { Text("Profil & Pengaturan") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileAvatar(photoBase64 = photoBase64, fullName = fullName, size = 76.dp)
                TextButton(onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = ScoutYellowAccent)
                    Spacer(Modifier.width(6.dp))
                    Text("Ubah Foto Profil", color = ScoutYellowAccent)
                }
                ScoutTextField(value = fullName, onValueChange = { fullName = it }, label = "Nama Lengkap")
                ScoutTextField(value = school, onValueChange = { school = it }, label = "Asal Sekolah")
                ScoutTextField(value = gudep, onValueChange = { gudep = it }, label = "Gugus Depan")
                Box {
                    ScoutTextField(
                        value = level.label,
                        onValueChange = {},
                        label = "Tingkatan",
                        readOnly = true,
                        trailingIcon = {
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = ScoutYellowAccent)
                        }
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { levelExpanded = true })
                    DropdownMenu(
                        expanded = levelExpanded,
                        onDismissRequest = { levelExpanded = false },
                        modifier = Modifier.background(ScoutDarkBrownSurface)
                    ) {
                        UserLevel.entries.forEach { lvl ->
                            DropdownMenuItem(
                                text = { Text(lvl.label, color = ScoutWhiteText) },
                                onClick = { level = lvl; levelExpanded = false }
                            )
                        }
                    }
                }
                ScoutTextField(value = phone, onValueChange = { phone = it }, label = "Nomor HP (Opsional)")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.trim().length >= 2 && school.trim().length >= 2 && gudep.trim().isNotEmpty()) {
                        onSave(fullName, school, gudep, level, phone, photoBase64)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ScoutGreenAccent, contentColor = ScoutWhiteText)
            ) {
                Text("Simpan Perubahan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = ScoutYellowAccent)
            }
        }
    )
}

private val morseMap = mapOf(
    'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".",
    'F' to "..-.", 'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---",
    'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---",
    'P' to ".--.", 'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-",
    'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-", 'Y' to "-.--",
    'Z' to "--..", '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--",
    '4' to "....-", '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..",
    '9' to "----."
)

private fun textToMorse(input: String): String {
    return input.uppercase()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .joinToString(" / ") { word ->
            word.mapNotNull { morseMap[it] }.joinToString(" ")
        }
}

private suspend fun playMorseSignal(morse: String, onPulse: () -> Unit) {
    val tone = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 70) }.getOrNull()
    try {
        for (ch in morse.take(24)) {
            when (ch) {
                '.' -> {
                    onPulse()
                    tone?.startTone(ToneGenerator.TONE_DTMF_1, 110)
                    delay(180L)
                }
                '-' -> {
                    onPulse()
                    tone?.startTone(ToneGenerator.TONE_DTMF_1, 280)
                    delay(350L)
                }
                else -> delay(180L)
            }
        }
    } finally {
        tone?.release()
    }
}

private fun azimuthToCardinal(deg: Float): String {
    return when {
        deg < 22.5f || deg >= 337.5f -> "Utara (N)"
        deg < 67.5f -> "Timur Laut (NE)"
        deg < 112.5f -> "Timur (E)"
        deg < 157.5f -> "Tenggara (SE)"
        deg < 202.5f -> "Selatan (S)"
        deg < 247.5f -> "Barat Daya (SW)"
        deg < 292.5f -> "Barat (W)"
        else -> "Barat Laut (NW)"
    }
}
