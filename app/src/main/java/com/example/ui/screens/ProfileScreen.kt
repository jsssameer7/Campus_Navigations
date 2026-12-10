package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.i18n.AppLanguage
import com.example.data.i18n.LocalizedStrings
import com.example.data.local.FacilityEntity
import com.example.data.routing.RoutePreference
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalPurple
import com.example.viewmodel.ActiveSession
import com.example.viewmodel.RouteSettings

@Composable
fun ProfileScreen(
    session: ActiveSession,
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    darkMode: Boolean,
    routeSettings: RouteSettings,
    facilities: List<FacilityEntity>,
    bookmarkedIds: Set<String>,
    searchHistory: List<String>,
    cloudSyncStatus: String = "Live Google Cloud Sync Active",
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateRouteSettings: ((RouteSettings) -> RouteSettings) -> Unit,
    onOpenFacilityDetail: (String) -> Unit,
    onRouteToFacility: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onSearchFromHistory: (String) -> Unit = {},
    onOpenAdminDashboard: () -> Unit,
    onSyncCloudNow: () -> Unit = {},
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val bookmarkedFacilities = remember(facilities, bookmarkedIds) {
        facilities.filter { bookmarkedIds.contains(it.id) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // TechGo-style 3-tab Profile selector: My Info | Saved | Settings
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = NavyPrimary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(strings.profileMyInfo) },
                modifier = Modifier.testTag("profile_tab_info")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(strings.profileSaved) },
                modifier = Modifier.testTag("profile_tab_saved")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text(strings.profileSettings) },
                modifier = Modifier.testTag("profile_tab_settings")
            )
        }

        when (selectedTab) {
            0 -> ProfileMyInfoTab(
                session = session,
                strings = strings,
                currentLanguage = currentLanguage,
                bookmarkCount = bookmarkedFacilities.size,
                historyCount = searchHistory.size,
                cloudSyncStatus = cloudSyncStatus,
                onSelectLanguage = onSelectLanguage,
                onOpenSavedTab = { selectedTab = 1 },
                onOpenAdminDashboard = onOpenAdminDashboard,
                onSyncCloudNow = onSyncCloudNow,
                onLogout = onLogout
            )
            1 -> ProfileSavedAndHistoryTab(
                strings = strings,
                bookmarkedFacilities = bookmarkedFacilities,
                searchHistory = searchHistory,
                onOpenFacilityDetail = onOpenFacilityDetail,
                onRouteToFacility = onRouteToFacility,
                onRemoveBookmark = onToggleBookmark,
                onClearHistory = onClearSearchHistory,
                onSearchFromHistory = onSearchFromHistory
            )
            else -> ProfileSettingsTab(
                strings = strings,
                darkMode = darkMode,
                routeSettings = routeSettings,
                isAdmin = session.isAdmin,
                onToggleDarkMode = onToggleDarkMode,
                onUpdateRouteSettings = onUpdateRouteSettings,
                onOpenAdminDashboard = onOpenAdminDashboard
            )
        }
    }
}

@Composable
private fun ProfileMyInfoTab(
    session: ActiveSession,
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    bookmarkCount: Int,
    historyCount: Int,
    cloudSyncStatus: String,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenSavedTab: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSyncCloudNow: () -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // User Identity Card (TechGo Profile Header)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = null,
                            tint = NavyPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(session.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(session.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (session.isAdmin) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${session.role} • ${strings.universityName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (session.isAdmin) RoyalPurple else NavyPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = com.example.ui.theme.ParkGreen.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = cloudSyncStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = com.example.ui.theme.ParkGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileStatCard(
                    label = strings.bookmarkedFacilities,
                    count = bookmarkCount.toString(),
                    icon = Icons.Rounded.Bookmark,
                    tint = RoyalPurple,
                    onClick = onOpenSavedTab,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    label = strings.searchHistory,
                    count = historyCount.toString(),
                    icon = Icons.Rounded.History,
                    tint = NavyPrimary,
                    onClick = onOpenSavedTab,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Language Preference Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Translate, contentDescription = null, tint = NavyPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = lang == currentLanguage
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectLanguage(lang) }
                                    .testTag("profile_lang_${lang.code}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) NavyPrimary else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Admin-Only Dashboard & Cloud Sync Controls (completely hidden for normal users)
        if (session.isAdmin) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(strings.adminDashboard, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Manage & sync facilities, events, photos, construction & map across all devices",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onOpenAdminDashboard,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                            modifier = Modifier.testTag("profile_open_admin_button")
                        ) {
                            Text("Open")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onSyncCloudNow,
                    modifier = Modifier.fillMaxWidth().testTag("profile_sync_cloud_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Push / Verify Campus Cloud Sync", fontWeight = FontWeight.SemiBold, color = NavyPrimary)
                }
            }
        }

        // Logout / Switch Account
        item {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("profile_logout_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, AlertCoral)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = AlertCoral)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (session.isGuest) "Sign In / Switch Account" else strings.logout,
                    color = AlertCoral,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    label: String,
    count: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint)
            Text(count, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ProfileSavedAndHistoryTab(
    strings: LocalizedStrings,
    bookmarkedFacilities: List<FacilityEntity>,
    searchHistory: List<String>,
    onOpenFacilityDetail: (String) -> Unit,
    onRouteToFacility: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSearchFromHistory: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.bookmarkedFacilities, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        if (bookmarkedFacilities.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No bookmarked locations yet. Tap the bookmark icon on any building or facility to save it here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(bookmarkedFacilities, key = { it.id }) { fac ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenFacilityDetail(fac.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Place, contentDescription = null, tint = RoyalPurple)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fac.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(fac.locationLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onRouteToFacility(fac.id) }) {
                            Icon(Icons.Rounded.Directions, contentDescription = "Route", tint = NavyPrimary)
                        }
                        IconButton(onClick = { onRemoveBookmark(fac.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove bookmark", tint = AlertCoral)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.searchHistory, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (searchHistory.isNotEmpty()) {
                    TextButton(onClick = onClearHistory) {
                        Text("Clear All", color = AlertCoral)
                    }
                }
            }
        }

        if (searchHistory.isEmpty()) {
            item {
                Text(
                    text = "Your recent campus searches will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(searchHistory) { query ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSearchFromHistory(query) }
                        .testTag("profile_history_item_$query")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp), tint = NavyPrimary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = query,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Rounded.Search, contentDescription = "Search again", modifier = Modifier.size(18.dp), tint = RoyalPurple)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileSettingsTab(
    strings: LocalizedStrings,
    darkMode: Boolean,
    routeSettings: RouteSettings,
    isAdmin: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateRouteSettings: ((RouteSettings) -> RouteSettings) -> Unit,
    onOpenAdminDashboard: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Campus Alerts & Notifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SettingsToggleRow(
                        title = "Walkway & Road Closures",
                        checked = routeSettings.roadClosuresAlert,
                        onCheckedChange = { v -> onUpdateRouteSettings { it.copy(roadClosuresAlert = v) } }
                    )
                    HorizontalDivider()
                    SettingsToggleRow(
                        title = "Campus Events & Seminars",
                        checked = routeSettings.eventAlerts,
                        onCheckedChange = { v -> onUpdateRouteSettings { it.copy(eventAlerts = v) } }
                    )
                    HorizontalDivider()
                    SettingsToggleRow(
                        title = "University Announcements",
                        checked = routeSettings.campusAnnouncementsAlert,
                        onCheckedChange = { v -> onUpdateRouteSettings { it.copy(campusAnnouncementsAlert = v) } }
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Default Route Preferences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoutePreference.entries.forEach { pref ->
                            FilterChip(
                                selected = routeSettings.defaultPreference == pref,
                                onClick = { onUpdateRouteSettings { it.copy(defaultPreference = pref) } },
                                label = { Text(pref.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = NavyPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Blueprint Dark Theme", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                        Switch(
                            checked = darkMode,
                            onCheckedChange = onToggleDarkMode,
                            modifier = Modifier.testTag("settings_dark_mode_switch")
                        )
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                Button(
                    onClick = onOpenAdminDashboard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Launch ${strings.adminDashboard}")
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
