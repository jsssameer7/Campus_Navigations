package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.i18n.LocalizedStrings
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CampusCategories
import com.example.data.local.CampusEventCategories
import com.example.data.local.CampusMapConfigEntity
import com.example.data.local.CampusPhotoEntity
import com.example.data.local.ConstructionZoneEntity
import com.example.data.local.DepartmentEntity
import com.example.data.local.FacilityEntity
import com.example.data.location.CampusLocationTracker
import com.example.data.location.LiveLocationState
import com.example.ui.components.CampusBlueprintImage
import com.example.ui.components.CampusPhotoImage
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.SampleDataBanner
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.BlueprintBlue
import com.example.ui.theme.CampusGold
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.ParkGreen
import com.example.ui.theme.RoyalPurple
import com.example.viewmodel.ActiveSession
import java.io.File
import java.util.UUID

@Composable
fun HomeScreen(
    session: ActiveSession,
    strings: LocalizedStrings,
    facilities: List<FacilityEntity>,
    departments: List<DepartmentEntity>,
    announcements: List<AnnouncementEntity>,
    constructionZones: List<ConstructionZoneEntity>,
    mapConfig: CampusMapConfigEntity,
    campusPhotos: List<CampusPhotoEntity>,
    liveLocation: LiveLocationState,
    bookmarkedIds: Set<String>,
    searchHistory: List<String>,
    selectedAnnouncement: AnnouncementEntity?,
    onRecordSearch: (String) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenFacilityDetail: (String) -> Unit,
    onOpenDepartmentDetail: (String) -> Unit,
    onOpenMap: () -> Unit,
    onOpenRoutePlanner: () -> Unit,
    onRouteToFacility: (String) -> Unit,
    onLocateOnMap: (String) -> Unit,
    onLocateEventOnMap: (AnnouncementEntity) -> Unit,
    onRouteToEvent: (AnnouncementEntity) -> Unit,
    onLocateConstructionOnMap: (ConstructionZoneEntity) -> Unit,
    onLocatePhotoOnMap: (CampusPhotoEntity) -> Unit,
    onOpenAdminCampusPhotos: () -> Unit,
    onOpenNoticeBoard: () -> Unit,
    onSaveEventWithPoster: (AnnouncementEntity, Uri?) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenAnnouncement: (AnnouncementEntity) -> Unit,
    onCloseAnnouncement: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var eventFilter by remember { mutableStateOf(CampusEventCategories.ALL) }
    var showHomePhotoPostDialog by remember { mutableStateOf(false) }
    var selectedCampusPhoto by remember { mutableStateOf<CampusPhotoEntity?>(null) }

    val searchMatches = remember(searchQuery, facilities, departments) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            emptyList<FacilityEntity>()
        } else {
            facilities.filter {
                it.name.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.building.lowercase().contains(q) ||
                    it.description.lowercase().contains(q)
            }.take(5)
        }
    }

    val popularFacilities = remember(facilities) {
        facilities.filter { it.isPopular }.ifEmpty { facilities.take(6) }
    }

    val activeConstructions = remember(constructionZones) {
        constructionZones.filter { it.isActive }
    }

    val filteredAnnouncements = remember(announcements, eventFilter) {
        when (eventFilter) {
            "All" -> announcements
            "Running Now" -> announcements.filter { it.isRunningNow }
            else -> announcements.filter { it.category.equals(eventFilter, ignoreCase = true) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Navy -> Purple Welcome Hero Banner + Campus Search
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = NavyPrimary
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(NavyDeep, NavyPrimary, RoyalPurple)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Hello, ${session.fullName.substringBefore(" ")}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${strings.universityName} • ${strings.tagline}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = session.role,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Campus Search Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = strings.searchPlaceholder,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = "Search campus", tint = NavyPrimary)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = RoyalPurple,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = NavyDeep,
                                unfocusedTextColor = NavyDeep
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_input")
                        )

                        // Live Search Suggestions Dropdown
                        if (searchQuery.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (searchMatches.isEmpty()) {
                                    Text(
                                        text = "No matching campus places for \"$searchQuery\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                } else {
                                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                        searchMatches.forEach { facility ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        onRecordSearch(facility.name)
                                                        searchQuery = ""
                                                        onOpenFacilityDetail(facility.id)
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = categoryIcon(facility.category),
                                                    contentDescription = null,
                                                    tint = categoryColor(facility.category),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = facility.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${facility.category} • ${facility.locationLabel}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Interactive REVA Campus Blueprint Preview Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMap() }
                    .testTag("home_blueprint_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(168.dp)
                    ) {
                        CampusBlueprintImage(
                            customPath = mapConfig.customBlueprintPath,
                            contentDescription = mapConfig.mapTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            NavyDeep.copy(alpha = 0.15f),
                                            NavyDeep.copy(alpha = 0.78f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Surface(
                                color = RoyalPurple,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${facilities.size} Campus Landmarks Mapped",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.exploreCampusMap,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.openInteractiveBlueprint,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenMap,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_open_map_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.navMap)
                        }
                        OutlinedButton(
                            onClick = onOpenRoutePlanner,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_open_routes_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, RoyalPurple)
                        ) {
                            Icon(Icons.Rounded.Directions, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.mapModeRoutes, color = RoyalPurple)
                        }
                    }
                    if (liveLocation.isOutsideCampus) {
                        Surface(
                            color = AlertCoral.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Outside campus? Open Google Maps to reach REVA.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AlertCoral,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CampusLocationTracker.REVA_GOOGLE_MAPS_URL))
                                    runCatching { context.startActivity(intent) }
                                }) {
                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Google Maps", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Construction Advisories Strip
        if (activeConstructions.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Construction, contentDescription = null, tint = CampusGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Campus Construction & Pathway Advisories",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(activeConstructions, key = { it.id }) { zone ->
                            val isBlocked = zone.severity.equals("BLOCKED", ignoreCase = true)
                            Surface(
                                modifier = Modifier
                                    .width(260.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onLocateConstructionOnMap(zone) },
                                shape = RoundedCornerShape(16.dp),
                                color = (if (isBlocked) AlertCoral else CampusGold).copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, if (isBlocked) AlertCoral else CampusGold)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${zone.severity} • ${zone.expectedEndDate}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isBlocked) AlertCoral else Color(0xFFB45309)
                                    )
                                    Text(
                                        text = zone.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = zone.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Quick-Access Categories
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.quickCategories,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CampusCategories.quickFilterOrder) { category ->
                        val tint = categoryColor(category)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenCategory(category) }
                                .testTag("quick_cat_$category"),
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(tint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(category),
                                        contentDescription = category,
                                        tint = tint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Recently Searched Places (if any)
        if (searchHistory.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.recentlySearched,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(searchHistory.take(6)) { query ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { searchQuery = query },
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.History,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(query, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Popular Campus Locations Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.popularLocations,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(popularFacilities, key = { it.id }) { facility ->
                        val isSaved = bookmarkedIds.contains(facility.id)
                        Card(
                            modifier = Modifier
                                .width(248.dp)
                                .clickable { onOpenFacilityDetail(facility.id) }
                                .testTag("popular_card_${facility.id}"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CategoryBadgePill(facility.category)
                                    IconButton(
                                        onClick = { onToggleBookmark(facility.id) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "Bookmark ${facility.name}",
                                            tint = if (isSaved) RoyalPurple else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = facility.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Place,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = facility.locationLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onLocateOnMap(facility.id) },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(strings.navMap, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Button(
                                        onClick = { onRouteToFacility(facility.id) },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                                    ) {
                                        Text(strings.navigateHere, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5b. Real REVA Campus Landmarks & Tagged Places Gallery
        if (campusPhotos.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Campus Places & Landmarks",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${campusPhotos.size} real campus views pinned to exact blocks",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (session.isAdmin) {
                            OutlinedButton(
                                onClick = onOpenAdminCampusPhotos,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, NavyPrimary),
                                modifier = Modifier.testTag("home_manage_campus_photos_btn")
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add / Tag", style = MaterialTheme.typography.labelSmall, color = NavyPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(campusPhotos, key = { it.id }) { photo ->
                            Card(
                                modifier = Modifier
                                    .width(248.dp)
                                    .clickable { selectedCampusPhoto = photo }
                                    .testTag("home_campus_photo_${photo.id}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(142.dp)
                                    ) {
                                        CampusPhotoImage(
                                            drawableName = photo.drawableName,
                                            imagePath = photo.imagePath,
                                            contentDescription = photo.title,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color.Transparent, NavyDeep.copy(alpha = 0.78f))
                                                    )
                                                )
                                        )
                                        Surface(
                                            color = NavyPrimary.copy(alpha = 0.85f),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Place,
                                                    contentDescription = null,
                                                    tint = CampusGold,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = photo.placeName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Text(
                                            text = photo.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(10.dp)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Pinned on Map",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        TextButton(
                                            onClick = { onLocatePhotoOnMap(photo) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(14.dp), tint = RoyalPurple)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("View Pin", style = MaterialTheme.typography.labelSmall, color = RoyalPurple, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Campus Event Photo Showcase & Notice Board Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Event Photo Showcase & Notices",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Explore Sports, Hackathons, Culture, College, Campus & Brand events",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (session.isAdmin) {
                            OutlinedButton(
                                onClick = { showHomePhotoPostDialog = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, RoyalPurple),
                                modifier = Modifier.testTag("home_upload_event_photo_btn")
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Post Photo", style = MaterialTheme.typography.labelSmall, color = RoyalPurple, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        TextButton(onClick = onOpenNoticeBoard) {
                            Text("Notice Board", color = RoyalPurple, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Event Photo & Highlight Showcase Carousel (for currently filtered category)
                if (filteredAnnouncements.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filteredAnnouncements, key = { "showcase_${it.id}" }) { showcaseEvent ->
                            val showcasePoster = remember(showcaseEvent.posterPath) {
                                showcaseEvent.posterPath?.let { File(it) }?.takeIf { it.exists() }
                            }
                            Card(
                                modifier = Modifier
                                    .width(268.dp)
                                    .clickable { onOpenAnnouncement(showcaseEvent) }
                                    .testTag("home_showcase_card_${showcaseEvent.id}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(
                                    width = if (showcaseEvent.isRunningNow) 1.5.dp else 1.dp,
                                    color = if (showcaseEvent.isRunningNow) ParkGreen else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(134.dp)
                                            .background(
                                                Brush.linearGradient(listOf(NavyDeep, NavyPrimary, RoyalPurple))
                                            )
                                    ) {
                                        if (showcasePoster != null) {
                                            AsyncImage(
                                                model = showcasePoster,
                                                contentDescription = "${showcaseEvent.title} event photo",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(Color.Transparent, NavyDeep.copy(alpha = 0.72f))
                                                        )
                                                    )
                                            )
                                        } else {
                                            Column(
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .padding(12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PhotoCamera,
                                                    contentDescription = null,
                                                    tint = Color.White.copy(alpha = 0.75f),
                                                    modifier = Modifier.size(30.dp)
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = showcaseEvent.category,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.9f),
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (showcaseEvent.isRunningNow) {
                                                Surface(color = ParkGreen, shape = RoundedCornerShape(50)) {
                                                    Text(
                                                        text = "LIVE NOW",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            Surface(color = Color.Black.copy(alpha = 0.55f), shape = RoundedCornerShape(50)) {
                                                Text(
                                                    text = showcaseEvent.category,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = showcaseEvent.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(10.dp)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = showcaseEvent.locationName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NavyPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = { onLocateEventOnMap(showcaseEvent) },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("Pin", style = MaterialTheme.typography.labelSmall, color = RoyalPurple)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CampusEventCategories.filterChips) { filter ->
                        FilterChip(
                            selected = eventFilter == filter,
                            onClick = { eventFilter = filter },
                            label = { Text(filter) },
                            modifier = Modifier.testTag("home_event_filter_$filter")
                        )
                    }
                }
            }
        }

        items(filteredAnnouncements, key = { it.id }) { event ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAnnouncement(event) }
                    .testTag("announcement_card_${event.id}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = if (event.isRunningNow) 1.5.dp else 1.dp,
                    color = if (event.isRunningNow) ParkGreen else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val posterFile = remember(event.posterPath) {
                        event.posterPath?.let { File(it) }?.takeIf { it.exists() }
                    }
                    if (posterFile != null) {
                        AsyncImage(
                            model = posterFile,
                            contentDescription = "Event poster for ${event.title}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (event.isRunningNow) {
                                Surface(color = ParkGreen, shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = "RUNNING NOW",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = event.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = event.dateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = event.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = NavyPrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(event.timeLabel, style = MaterialTheme.typography.bodySmall, color = NavyPrimary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(14.dp), tint = RoyalPurple)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(event.locationName, style = MaterialTheme.typography.bodySmall, color = RoyalPurple, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onLocateEventOnMap(event) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Map Event", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { onRouteToEvent(event) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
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

        // Sample Data Attribution Footer
        item {
            SampleDataBanner(text = strings.sampleDataNotice)
        }
    }

    // Event Detail Dialog (with Poster + Map + Navigate)
    if (selectedAnnouncement != null) {
        AlertDialog(
            onDismissRequest = onCloseAnnouncement,
            title = {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (selectedAnnouncement.isRunningNow) {
                            Surface(color = ParkGreen, shape = RoundedCornerShape(50)) {
                                Text(
                                    "RUNNING NOW",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = selectedAnnouncement.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(selectedAnnouncement.title, style = MaterialTheme.typography.titleLarge)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val posterFile = remember(selectedAnnouncement.posterPath) {
                        selectedAnnouncement.posterPath?.let { File(it) }?.takeIf { it.exists() }
                    }
                    if (posterFile != null) {
                        AsyncImage(
                            model = posterFile,
                            contentDescription = "Poster for ${selectedAnnouncement.title}",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = NavyPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${selectedAnnouncement.dateLabel} • ${selectedAnnouncement.timeLabel}", style = MaterialTheme.typography.labelMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoyalPurple)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(selectedAnnouncement.locationName, style = MaterialTheme.typography.labelMedium)
                    }
                    Text(selectedAnnouncement.details, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val ann = selectedAnnouncement
                    onCloseAnnouncement()
                    onRouteToEvent(ann)
                }) {
                    Text(strings.navigateHere)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        val ann = selectedAnnouncement
                        onCloseAnnouncement()
                        onLocateEventOnMap(ann)
                    }) {
                        Text("Show on Map")
                    }
                    TextButton(onClick = onCloseAnnouncement) {
                        Text("Close")
                    }
                }
            }
        )
    }

    if (showHomePhotoPostDialog && session.isAdmin) {
        HomeEventPhotoPostDialog(
            facilities = facilities,
            onDismiss = { showHomePhotoPostDialog = false },
            onPost = { ann, pickedUri ->
                onSaveEventWithPoster(ann, pickedUri)
                showHomePhotoPostDialog = false
            }
        )
    }

    if (selectedCampusPhoto != null) {
        val photo = selectedCampusPhoto!!
        AlertDialog(
            onDismissRequest = { selectedCampusPhoto = null },
            title = {
                Column {
                    Text(
                        text = photo.placeName,
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalPurple,
                        fontWeight = FontWeight.Bold
                    )
                    Text(photo.title, style = MaterialTheme.typography.titleLarge)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CampusPhotoImage(
                        drawableName = photo.drawableName,
                        imagePath = photo.imagePath,
                        contentDescription = photo.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Text(photo.caption, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(onClick = {
                    selectedCampusPhoto = null
                    onRouteToFacility(photo.facilityId)
                }) {
                    Text(strings.navigateHere)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        selectedCampusPhoto = null
                        onLocatePhotoOnMap(photo)
                    }) {
                        Text("Show Pin on Map")
                    }
                    TextButton(onClick = { selectedCampusPhoto = null }) {
                        Text("Close")
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeEventPhotoPostDialog(
    facilities: List<FacilityEntity>,
    onDismiss: () -> Unit,
    onPost: (AnnouncementEntity, Uri?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CampusEventCategories.CAMPUS_EVENTS) }
    var summary by remember { mutableStateOf("") }
    var timeLabel by remember { mutableStateOf("Today • 10:00 AM – 4:00 PM") }
    var isRunningNow by remember { mutableStateOf(true) }
    var selectedFacility by remember {
        mutableStateOf(facilities.firstOrNull { it.id == "fac_amphitheatre" } ?: facilities.firstOrNull())
    }
    var venueExpanded by remember { mutableStateOf(false) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var err by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Upload & Showcase Event Photo") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (pickedUri != null) {
                        AsyncImage(
                            model = pickedUri,
                            contentDescription = "Selected event photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(34.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Tap to choose Event Photo / Poster", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event Name*") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Event Filter Category*", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CampusEventCategories.adminEventCategories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Event Highlights*") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = timeLabel,
                    onValueChange = { timeLabel = it },
                    label = { Text("Schedule / Timing") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box {
                    OutlinedButton(
                        onClick = { venueExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Map Location: ${selectedFacility?.name ?: "REVA Campus"}",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = venueExpanded, onDismissRequest = { venueExpanded = false }) {
                        facilities.forEach { fac ->
                            DropdownMenuItem(
                                text = { Text(fac.name) },
                                onClick = {
                                    selectedFacility = fac
                                    venueExpanded = false
                                }
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show as Running Now on Map", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Switch(checked = isRunningNow, onCheckedChange = { isRunningNow = it })
                }
                if (err != null) {
                    Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isBlank() || summary.isBlank()) {
                    err = "Enter an event title and highlights."
                } else {
                    val fac = selectedFacility
                    onPost(
                        AnnouncementEntity(
                            id = "ann_${UUID.randomUUID().toString().take(8)}",
                            title = title.trim(),
                            category = category,
                            summary = summary.trim(),
                            details = summary.trim(),
                            dateLabel = if (isRunningNow) "Today • Live" else "Upcoming",
                            timeLabel = timeLabel.trim(),
                            locationName = fac?.name ?: "REVA Campus",
                            facilityId = fac?.id ?: "fac_amphitheatre",
                            isFeatured = true,
                            mapX = fac?.mapX ?: 0.362f,
                            mapY = fac?.mapY ?: 0.600f,
                            isRunningNow = isRunningNow
                        ),
                        pickedUri
                    )
                }
            }) { Text("Post to Home") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
