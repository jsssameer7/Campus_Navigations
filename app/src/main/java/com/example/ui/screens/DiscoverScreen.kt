package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.i18n.AppLanguage
import com.example.data.i18n.LocalizedStrings
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CampusCategories
import com.example.data.local.CampusEventCategories
import com.example.data.local.CampusPhotoEntity
import com.example.data.local.DepartmentEntity
import com.example.data.local.FacilityEntity
import com.example.ui.components.CampusPhotoImage
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.EventPostComposerDialog
import com.example.ui.components.EventPosterImage
import com.example.ui.components.InstagramCampusPostCard
import com.example.ui.components.SampleDataBanner
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.ParkGreen
import com.example.ui.theme.RoyalPurple
import kotlinx.coroutines.delay

@Composable
fun DiscoverScreen(
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    initialTab: Int,
    selectedCategory: String,
    facilities: List<FacilityEntity>,
    departments: List<DepartmentEntity>,
    announcements: List<AnnouncementEntity>,
    bookmarkedIds: Set<String>,
    isAdmin: Boolean = false,
    searchHistory: List<String> = emptyList(),
    initialSearchQuery: String = "",
    onConsumeInitialSearch: () -> Unit = {},
    onSelectCategory: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onRecordSearch: (String) -> Unit,
    onOpenFacilityDetail: (String) -> Unit,
    onOpenDepartmentDetail: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onLocateOnMap: (String) -> Unit,
    onRouteToFacility: (String) -> Unit,
    onLocateEventOnMap: (AnnouncementEntity) -> Unit,
    onRouteToEvent: (AnnouncementEntity) -> Unit,
    onSaveEventWithPoster: (AnnouncementEntity, Uri?) -> Unit = { _, _ -> }
) {
    var activeSubTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(initialTab) {
        activeSubTab = initialTab.coerceIn(0, 3)
    }

    LaunchedEffect(initialSearchQuery) {
        if (initialSearchQuery.isNotBlank()) {
            searchQuery = initialSearchQuery
            onConsumeInitialSearch()
        }
    }

    LaunchedEffect(searchQuery) {
        val trimmed = searchQuery.trim()
        if (trimmed.length >= 3) {
            delay(950)
            onRecordSearch(trimmed)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScrollableTabRow(
            selectedTabIndex = activeSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = NavyPrimary,
            edgePadding = 12.dp
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text(strings.facilitiesTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("discover_tab_facilities")
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text(strings.departmentsTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("discover_tab_departments")
            )
            Tab(
                selected = activeSubTab == 2,
                onClick = { activeSubTab = 2 },
                text = { Text(strings.visitorGuideTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("discover_tab_visitor")
            )
            Tab(
                selected = activeSubTab == 3,
                onClick = { activeSubTab = 3 },
                text = { Text("Notice Board", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("discover_tab_notices")
            )
        }

        when (activeSubTab) {
            0 -> FacilitiesDirectoryTab(
                strings = strings,
                facilities = facilities,
                bookmarkedIds = bookmarkedIds,
                selectedCategory = selectedCategory,
                searchQuery = searchQuery,
                searchHistory = searchHistory,
                onSearchChange = { searchQuery = it },
                onSubmitSearch = { q -> if (q.isNotBlank()) onRecordSearch(q.trim()) },
                onSelectCategory = onSelectCategory,
                onOpenDetail = {
                    if (searchQuery.isNotBlank()) onRecordSearch(searchQuery.trim())
                    onOpenFacilityDetail(it)
                },
                onToggleBookmark = onToggleBookmark,
                onRouteHere = onRouteToFacility
            )
            1 -> DepartmentsDirectoryTab(
                strings = strings,
                departments = departments,
                searchQuery = searchQuery,
                searchHistory = searchHistory,
                onSearchChange = { searchQuery = it },
                onSubmitSearch = { q -> if (q.isNotBlank()) onRecordSearch(q.trim()) },
                onOpenDetail = {
                    if (searchQuery.isNotBlank()) onRecordSearch(searchQuery.trim())
                    onOpenDepartmentDetail(it)
                },
                onLocateOnMap = onLocateOnMap
            )
            2 -> MultilingualVisitorGuideTab(
                strings = strings,
                currentLanguage = currentLanguage,
                onSelectLanguage = onSelectLanguage,
                onOpenMainGateOnMap = { onLocateOnMap("fac_main_gate") }
            )
            else -> NoticeBoardTab(
                strings = strings,
                facilities = facilities,
                announcements = announcements,
                bookmarkedIds = bookmarkedIds,
                isAdmin = isAdmin,
                searchQuery = searchQuery,
                searchHistory = searchHistory,
                onSearchChange = { searchQuery = it },
                onSubmitSearch = { q -> if (q.isNotBlank()) onRecordSearch(q.trim()) },
                onToggleBookmark = onToggleBookmark,
                onLocateEventOnMap = onLocateEventOnMap,
                onRouteToEvent = onRouteToEvent,
                onSaveEventWithPoster = onSaveEventWithPoster
            )
        }
    }
}

@Composable
private fun FacilitiesDirectoryTab(
    strings: LocalizedStrings,
    facilities: List<FacilityEntity>,
    bookmarkedIds: Set<String>,
    selectedCategory: String,
    searchQuery: String,
    searchHistory: List<String>,
    onSearchChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onRouteHere: (String) -> Unit
) {
    val filtered = remember(facilities, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        facilities.filter { fac ->
            val catOk = selectedCategory == CampusCategories.ALL || fac.category == selectedCategory
            val qOk = q.isEmpty() ||
                fac.name.lowercase().contains(q) ||
                fac.building.lowercase().contains(q) ||
                fac.description.lowercase().contains(q) ||
                fac.amenitiesCsv.lowercase().contains(q)
            catOk && qOk
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(strings.searchPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(searchQuery) }),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("facility_finder_search")
            )
        }

        if (searchHistory.isNotEmpty()) {
            item {
                RecentSearchChipsStrip(
                    queries = searchHistory,
                    onSelectQuery = { q ->
                        onSearchChange(q)
                        onSubmitSearch(q)
                    }
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(CampusCategories.ALL) + CampusCategories.quickFilterOrder) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(38.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("No campus facilities found", style = MaterialTheme.typography.titleMedium)
                        Text("Try clearing the category filter or searching another building name.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { fac ->
                val isBookmarked = bookmarkedIds.contains(fac.id)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDetail(fac.id) }
                        .testTag("facility_card_${fac.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(categoryColor(fac.category).copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(fac.category),
                                        contentDescription = null,
                                        tint = categoryColor(fac.category),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                CategoryBadgePill(fac.category)
                            }
                            IconButton(onClick = { onToggleBookmark(fac.id) }) {
                                Icon(
                                    if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark facility",
                                    tint = if (isBookmarked) RoyalPurple else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(fac.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = fac.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(15.dp), tint = NavyPrimary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = fac.locationLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = { onRouteHere(fac.id) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                            ) {
                                Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.navigateHere, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DepartmentsDirectoryTab(
    strings: LocalizedStrings,
    departments: List<DepartmentEntity>,
    searchQuery: String,
    searchHistory: List<String>,
    onSearchChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onOpenDetail: (String) -> Unit,
    onLocateOnMap: (String) -> Unit
) {
    val filtered = remember(departments, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) departments
        else departments.filter {
            it.name.lowercase().contains(q) ||
                it.coursesCsv.lowercase().contains(q) ||
                it.schoolBlock.lowercase().contains(q)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search schools, courses, departments...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(searchQuery) }),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("department_search_input")
            )
        }

        if (searchHistory.isNotEmpty()) {
            item {
                RecentSearchChipsStrip(
                    queries = searchHistory,
                    onSelectQuery = { q ->
                        onSearchChange(q)
                        onSubmitSearch(q)
                    }
                )
            }
        }

        item {
            SampleDataBanner(text = strings.sampleDataNotice)
        }

        items(filtered, key = { it.id }) { dept ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDetail(dept.id) }
                    .testTag("department_card_${dept.id}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = NavyPrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dept.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(dept.schoolBlock, style = MaterialTheme.typography.bodySmall, color = RoyalPurple, fontWeight = FontWeight.Medium)
                        }
                    }

                    Text(
                        text = dept.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${dept.courses.size} Sample Programs",
                            style = MaterialTheme.typography.labelMedium,
                            color = NavyPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedButton(
                            onClick = { onLocateOnMap(dept.facilityId) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.locateOnMap, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MultilingualVisitorGuideTab(
    strings: LocalizedStrings,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenMainGateOnMap: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Translate, contentDescription = null, tint = NavyPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.visitorGuideTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                    }
                    Text(
                        text = strings.visitorGuideSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    // 4 Language Switcher Cards (English, Kannada, Telugu, Hindi)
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
                                    .testTag("visitor_lang_${lang.code}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) NavyPrimary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (selected) NavyPrimary else MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        items(strings.visitorSections) { section ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(section.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
                    Text(section.subtitle, style = MaterialTheme.typography.labelMedium, color = RoyalPurple)
                    HorizontalDivider()
                    section.bullets.forEach { bullet ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ParkGreen,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(bullet, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onOpenMainGateOnMap,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Map, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.exploreCampusMap)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FacilityDetailScreen(
    facility: FacilityEntity,
    photos: List<CampusPhotoEntity>,
    strings: LocalizedStrings,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onLocateOnMap: () -> Unit,
    onRouteHere: () -> Unit
) {
    val context = LocalContext.current
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("facility_detail_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = facility.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleBookmark, modifier = Modifier.testTag("facility_detail_bookmark")) {
                    Icon(
                        if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Toggle bookmark",
                        tint = if (isBookmarked) RoyalPurple else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CategoryBadgePill(facility.category)

            Text(facility.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            if (photos.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(photos, key = { it.id }) { photo ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.width(260.dp)
                        ) {
                            Column {
                                CampusPhotoImage(
                                    drawableName = photo.drawableName,
                                    imagePath = photo.imagePath,
                                    contentDescription = photo.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(145.dp)
                                )
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = photo.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = photo.placeName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalPurple,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Text(facility.description, style = MaterialTheme.typography.bodyLarge)

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailMetaRow(Icons.Rounded.Apartment, "Building", facility.building)
                    DetailMetaRow(Icons.Rounded.Place, "Campus Location", facility.locationLabel)
                    DetailMetaRow(Icons.Rounded.Schedule, "Operating Hours", facility.operatingHours)
                    if (facility.hasGpsCoordinates) {
                        DetailMetaRow(
                            Icons.Rounded.MyLocation,
                            "GPS Coordinates",
                            "${"%.6f".format(facility.latitude)}, ${"%.6f".format(facility.longitude)}"
                        )
                    }
                }
            }

            if (facility.amenities.isNotEmpty()) {
                Text("Available Facilities & Amenities", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    facility.amenities.forEach { amenity ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = amenity,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onLocateOnMap,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("facility_detail_map_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Map, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.locateOnMap)
                }
                Button(
                    onClick = onRouteHere,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("facility_detail_route_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Icon(Icons.Rounded.Directions, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.navigateHere)
                }
            }

            if (facility.hasGpsCoordinates) {
                OutlinedButton(
                    onClick = {
                        val lat = facility.latitude!!
                        val lng = facility.longitude!!
                        val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(facility.name)})")
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("facility_detail_gmaps_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open in Google Maps")
                }
            }

            if (facility.isSampleData) {
                SampleDataBanner(text = strings.sampleDataNotice)
            }
        }
    }
}

@Composable
fun DepartmentDetailScreen(
    department: DepartmentEntity,
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onLocateOnMap: () -> Unit,
    onRouteHere: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("dept_detail_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = department.schoolBlock,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(department.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
            Text(department.description, style = MaterialTheme.typography.bodyLarge)

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailMetaRow(Icons.Rounded.Place, "Department Location", department.buildingLocation)
                    DetailMetaRow(Icons.Rounded.Call, "Contact & Verification", department.contactInfo)
                }
            }

            Text("Available Courses (Sample Listing)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    department.courses.forEach { course ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(course, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Text("Faculty & Student Support Contacts (Sample)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    department.facultyMembers.forEach { faculty ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(faculty, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onLocateOnMap,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Map, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.locateOnMap)
                }
                Button(
                    onClick = onRouteHere,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Icon(Icons.Rounded.Directions, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.navigateHere)
                }
            }

            SampleDataBanner(text = strings.sampleDataNotice)
        }
    }
}

@Composable
private fun NoticeBoardTab(
    strings: LocalizedStrings,
    facilities: List<FacilityEntity>,
    announcements: List<AnnouncementEntity>,
    bookmarkedIds: Set<String>,
    isAdmin: Boolean,
    searchQuery: String,
    searchHistory: List<String>,
    onSearchChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onLocateEventOnMap: (AnnouncementEntity) -> Unit,
    onRouteToEvent: (AnnouncementEntity) -> Unit,
    onSaveEventWithPoster: (AnnouncementEntity, Uri?) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(CampusEventCategories.ALL) }
    var selectedEventDetail by remember { mutableStateOf<AnnouncementEntity?>(null) }
    var showPostDialog by remember { mutableStateOf(false) }
    val runningCount = remember(announcements) { announcements.count { it.isRunningNow } }
    val filterOptions = remember(announcements) {
        (CampusEventCategories.filterChips + announcements.map { it.category }).distinct()
    }

    val filtered = remember(announcements, selectedFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        announcements.filter { ann ->
            val filterOk = when (selectedFilter) {
                "All" -> true
                "Running Now" -> ann.isRunningNow
                else -> ann.category == selectedFilter
            }
            val qOk = q.isEmpty() ||
                ann.title.lowercase().contains(q) ||
                ann.summary.lowercase().contains(q) ||
                ann.locationName.lowercase().contains(q) ||
                ann.category.lowercase().contains(q)
            filterOk && qOk
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(RoyalPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "REVA Campus Notice Board",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "$runningCount running live on campus • ${announcements.size} total notices & posters",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (isAdmin) {
                        Button(
                            onClick = { showPostDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                            modifier = Modifier.testTag("notice_board_post_event_btn")
                        ) {
                            Text("Post Event", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search live events, workshops, venues...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(searchQuery) }),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notice_board_search")
            )
        }

        if (searchHistory.isNotEmpty()) {
            item {
                RecentSearchChipsStrip(
                    queries = searchHistory,
                    onSelectQuery = { q ->
                        onSearchChange(q)
                        onSubmitSearch(q)
                    }
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filterOptions) { option ->
                    FilterChip(
                        selected = selectedFilter == option,
                        onClick = { selectedFilter = option },
                        label = { Text(option) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Event, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("No events or notices match your filter", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { ann ->
                InstagramCampusPostCard(
                    event = ann,
                    isBookmarked = bookmarkedIds.contains(ann.facilityId),
                    navigateLabel = strings.navigateHere,
                    onOpenDetail = { selectedEventDetail = ann },
                    onLocateOnMap = { onLocateEventOnMap(ann) },
                    onRouteHere = { onRouteToEvent(ann) },
                    onToggleBookmark = { onToggleBookmark(ann.facilityId) },
                    modifier = Modifier.testTag("notice_board_card_${ann.id}")
                )
            }
        }
    }

    if (selectedEventDetail != null) {
        val ann = selectedEventDetail!!
        AlertDialog(
            onDismissRequest = { selectedEventDetail = null },
            title = {
                Column {
                    Text(ann.category, style = MaterialTheme.typography.labelSmall, color = RoyalPurple, fontWeight = FontWeight.Bold)
                    Text(ann.title, style = MaterialTheme.typography.titleLarge)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EventPosterImage(
                        posterPath = ann.posterPath,
                        facilityId = ann.facilityId,
                        category = ann.category,
                        contentDescription = "Poster for ${ann.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = NavyPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${ann.dateLabel} • ${ann.timeLabel}", style = MaterialTheme.typography.labelMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoyalPurple)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(ann.locationName, style = MaterialTheme.typography.labelMedium)
                    }
                    Text(ann.details, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(onClick = {
                    selectedEventDetail = null
                    onRouteToEvent(ann)
                }) {
                    Text(strings.navigateHere)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        selectedEventDetail = null
                        onLocateEventOnMap(ann)
                    }) {
                        Text("Show on Map")
                    }
                    TextButton(onClick = { selectedEventDetail = null }) {
                        Text("Close")
                    }
                }
            }
        )
    }

    if (showPostDialog && isAdmin) {
        EventPostComposerDialog(
            facilities = facilities,
            onDismiss = { showPostDialog = false },
            onPost = { ann, pickedUri ->
                selectedFilter = CampusEventCategories.ALL
                onSearchChange("")
                onSaveEventWithPoster(ann, pickedUri)
                showPostDialog = false
            }
        )
    }
}

@Composable
private fun RecentSearchChipsStrip(
    queries: List<String>,
    onSelectQuery: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(queries.take(6)) { query ->
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onSelectQuery(query) },
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.History,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = NavyPrimary
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = query,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailMetaRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}
