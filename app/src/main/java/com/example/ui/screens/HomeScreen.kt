package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AnnouncementItem
import com.example.model.UserProfile
import com.example.ui.theme.ScoutDarkBrownBorder
import com.example.ui.theme.ScoutDarkBrownSurface
import com.example.ui.theme.ScoutGreenAccent
import com.example.ui.theme.ScoutLightBrownBg
import com.example.ui.theme.ScoutSoftWhiteText
import com.example.ui.theme.ScoutWhiteText
import com.example.ui.theme.ScoutYellowAccent

private data class HomeMenuItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun PramukaBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = ScoutDarkBrownSurface,
        selectedTextColor = ScoutYellowAccent,
        indicatorColor = ScoutYellowAccent,
        unselectedIconColor = ScoutWhiteText,
        unselectedTextColor = ScoutSoftWhiteText
    )

    NavigationBar(
        containerColor = ScoutDarkBrownSurface,
        contentColor = ScoutWhiteText
    ) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = { onNavigate("home") },
            icon = { Icon(Icons.Filled.Home, contentDescription = "Beranda") },
            label = { Text("Beranda", maxLines = 1) },
            colors = navColors,
            modifier = Modifier.testTag("bottom_nav_beranda")
        )
        NavigationBarItem(
            selected = currentRoute == "materi",
            onClick = { onNavigate("materi") },
            icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Materi") },
            label = { Text("Materi", maxLines = 1) },
            colors = navColors,
            modifier = Modifier.testTag("bottom_nav_materi")
        )
        NavigationBarItem(
            selected = currentRoute == "kegiatan",
            onClick = { onNavigate("kegiatan") },
            icon = { Icon(Icons.Filled.Event, contentDescription = "Kegiatan") },
            label = { Text("Kegiatan", maxLines = 1) },
            colors = navColors,
            modifier = Modifier.testTag("bottom_nav_kegiatan")
        )
        NavigationBarItem(
            selected = currentRoute == "profil",
            onClick = { onNavigate("profil") },
            icon = { Icon(Icons.Filled.Person, contentDescription = "Profil") },
            label = { Text("Profil", maxLines = 1) },
            colors = navColors,
            modifier = Modifier.testTag("bottom_nav_profil")
        )
    }
}

@Composable
fun HomeScreen(
    profile: UserProfile,
    announcements: List<AnnouncementItem>,
    adminUnlocked: Boolean,
    onNavigateRoute: (String) -> Unit,
    onOpenMonetizationGate: (MonetizationChoice?) -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenWebsiteDialog: () -> Unit,
    onOpenAdPrivacy: () -> Unit,
    onOpenBrowser: (String) -> Unit,
    onCopyLink: (label: String, value: String) -> Unit,
    onShareLink: (String) -> Unit
) {
    val row1Items = listOf(
        HomeMenuItem("tingkatan", "Tingkatan\nPramuka", Icons.Filled.MilitaryTech, "tingkatan"),
        HomeMenuItem("kegiatan", "Kegiatan\nPramuka", Icons.Filled.Event, "kegiatan"),
        HomeMenuItem("materi", "Materi\nPramuka", Icons.AutoMirrored.Filled.MenuBook, "materi"),
        HomeMenuItem("bantuan", "Pusat\nBantuan", Icons.AutoMirrored.Filled.HelpOutline, "bantuan")
    )
    val row2Items = listOf(
        HomeMenuItem("pengaturan", "Profil &\nPengaturan", Icons.Filled.ManageAccounts, "edit_profile"),
        HomeMenuItem("cari", "Cari\nCepat", Icons.Filled.Search, "cari"),
        HomeMenuItem("tools", "Tools\nPramuka", Icons.Filled.Build, "tools"),
        HomeMenuItem(
            "admin",
            "Dashboard\nAdmin",
            if (adminUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
            "admin"
        )
    )

    Scaffold(
        containerColor = ScoutLightBrownBg,
        topBar = {
            PramukaTopBar(
                subtitle = "${profile.levelEnum.dynamicGreeting(profile.fullName)} • ${profile.userLevel}",
                actions = {
                    IconButton(
                        onClick = onOpenWebsiteDialog,
                        modifier = Modifier.testTag("top_bar_website_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = "Link Website & Deep Link",
                            tint = ScoutYellowAccent
                        )
                    }
                    IconButton(onClick = { onNavigateRoute("profil") }) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Buka Halaman Profil",
                            tint = ScoutYellowAccent
                        )
                    }
                }
            )
        },
        bottomBar = {
            PramukaBottomBar(
                currentRoute = "home",
                onNavigate = onNavigateRoute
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
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. Slider Banner Pengumuman Pramuka (dapat diedit dari Dashboard Admin)
                AnnouncementSlider(announcements = announcements)

                // 2. Grid Icon Menu (2 baris x 4 kolom)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Menu Utama Pramuka Garuda",
                        style = MaterialTheme.typography.titleMedium,
                        color = ScoutDarkBrownSurface,
                        fontWeight = FontWeight.Bold
                    )

                    MenuGridRow(
                        items = row1Items,
                        adminUnlocked = adminUnlocked,
                        onItemClick = { item -> onNavigateRoute(item.route) }
                    )
                    MenuGridRow(
                        items = row2Items,
                        adminUnlocked = adminUnlocked,
                        onItemClick = { item ->
                            when (item.route) {
                                "edit_profile" -> onOpenEditProfile()
                                "admin" -> {
                                    if (adminUnlocked) {
                                        onNavigateRoute("admin")
                                    } else {
                                        onOpenMonetizationGate(null)
                                    }
                                }
                                else -> onNavigateRoute(item.route)
                            }
                        }
                    )
                }

                // 3. Banner Monetisasi (disembunyikan jika sudah Bayar / adsRemoved = true)
                if (!profile.adsRemoved) {
                    MonetizationBannerCard(
                        adminUnlocked = adminUnlocked,
                        expireDateLabel = profile.formattedAdminExpireDate(),
                        onWatchAdClick = { onOpenMonetizationGate(MonetizationChoice.WATCH_AD) },
                        onPayClick = { onOpenMonetizationGate(MonetizationChoice.PAY_UPGRADE) },
                        onOpenAdminDirect = { onNavigateRoute("admin") },
                        onOpenAdPrivacy = onOpenAdPrivacy
                    )
                } else {
                    ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = ScoutYellowAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Status Bebas Iklan Aktif",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ScoutWhiteText
                                    )
                                    Text(
                                        text = "Akses Dashboard Admin terbuka penuh.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ScoutSoftWhiteText
                                    )
                                }
                            }
                            Button(
                                onClick = { onNavigateRoute("admin") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ScoutGreenAccent,
                                    contentColor = ScoutWhiteText
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text("Buka Admin")
                            }
                        }
                    }
                }

                // 4. Alamat Link Website & Deep Link Aplikasi Android
                WebsiteAccessCard(
                    websiteUrl = profile.effectiveWebsiteUrl,
                    deepLinkUrl = UserProfile.DEEP_LINK_SCHEME_URL,
                    onOpenBrowser = onOpenBrowser,
                    onCopyLink = onCopyLink,
                    onShareLink = onShareLink,
                    onOpenDetailDialog = onOpenWebsiteDialog
                )
            }
        }
    }
}

@Composable
private fun AnnouncementSlider(announcements: List<AnnouncementItem>) {
    val displayItems = announcements.ifEmpty {
        listOf(
            AnnouncementItem(
                id = "placeholder",
                title = "Pengumuman Pramuka Garuda",
                subtitle = "Tambahkan atau ubah pengumuman dari Dashboard Admin.",
                badge = "Info"
            )
        )
    }
    val pagerState = rememberPagerState(pageCount = { displayItems.size })

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("announcement_slider")
        ) { page ->
            val item = displayItems[page]
            ScoutDarkCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = ScoutGreenAccent,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Campaign,
                                contentDescription = null,
                                tint = ScoutYellowAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = item.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = ScoutWhiteText
                            )
                        }
                    }
                    Text(
                        text = "${page + 1}/${displayItems.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ScoutYellowAccent
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ScoutWhiteText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ScoutSoftWhiteText,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (displayItems.size > 1) {
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(displayItems.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (isSelected) 10.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) ScoutGreenAccent else ScoutDarkBrownSurface.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuGridRow(
    items: List<HomeMenuItem>,
    adminUnlocked: Boolean,
    onItemClick: (HomeMenuItem) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            val isAdminTile = item.id == "admin"
            Surface(
                color = ScoutDarkBrownSurface,
                contentColor = ScoutWhiteText,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (isAdminTile && adminUnlocked) 1.5.dp else 1.dp,
                    color = if (isAdminTile && adminUnlocked) ScoutGreenAccent else ScoutDarkBrownBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(94.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onItemClick(item) }
                    .testTag("menu_tile_${item.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label.replace("\n", " "),
                        tint = if (isAdminTile && adminUnlocked) ScoutGreenAccent else ScoutYellowAccent,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = ScoutWhiteText,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MonetizationBannerCard(
    adminUnlocked: Boolean,
    expireDateLabel: String,
    onWatchAdClick: () -> Unit,
    onPayClick: () -> Unit,
    onOpenAdminDirect: () -> Unit,
    onOpenAdPrivacy: () -> Unit
) {
    ScoutDarkCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("monetization_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AdminPanelSettings,
                contentDescription = null,
                tint = ScoutYellowAccent,
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (adminUnlocked) "Akses Dashboard Admin Aktif (7 Hari)" else "Buka Dashboard Admin",
                    style = MaterialTheme.typography.titleMedium,
                    color = ScoutWhiteText
                )
                Text(
                    text = if (adminUnlocked) {
                        "Rewarded Ad aktif hingga: $expireDateLabel. Bayar kapan saja untuk akses permanen bebas iklan."
                    } else {
                        "Tonton Rewarded Video AdMob untuk membuka Dashboard Admin selama 7 hari, atau Bayar untuk menghapus iklan."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ScoutSoftWhiteText
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!adminUnlocked) {
                Button(
                    onClick = onWatchAdClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScoutGreenAccent,
                        contentColor = ScoutWhiteText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("banner_watch_ad_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Nonton Iklan", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
            } else {
                Button(
                    onClick = onOpenAdminDirect,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScoutGreenAccent,
                        contentColor = ScoutWhiteText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Buka Admin", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
            }

            Button(
                onClick = onPayClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScoutYellowAccent,
                    contentColor = ScoutDarkBrownSurface
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("banner_pay_button")
            ) {
                Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Bayar • Bebas Iklan", maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(Modifier.height(6.dp))
        androidx.compose.material3.TextButton(
            onClick = onOpenAdPrivacy,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(
                text = "Persetujuan Iklan & Kebijakan Privasi AdMob",
                style = MaterialTheme.typography.labelSmall,
                color = ScoutYellowAccent
            )
        }
    }
}
