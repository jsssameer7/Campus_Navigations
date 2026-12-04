package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Straight
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TurnLeft
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.i18n.LocalizedStrings
import com.example.data.local.CampusCategories
import com.example.data.local.FacilityEntity
import com.example.data.routing.ComputedCampusRoute
import com.example.data.routing.RoutePreference
import com.example.data.routing.TurnDirection
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.BlueprintBlue
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.ParkGreen
import com.example.ui.theme.RoyalPurple
import com.example.viewmodel.MapViewMode
import kotlin.math.roundToInt

@Composable
fun CampusMapScreen(
    strings: LocalizedStrings,
    facilities: List<FacilityEntity>,
    bookmarkedIds: Set<String>,
    mapMode: MapViewMode,
    selectedFacilityId: String?,
    routeOriginId: String,
    routeDestinationId: String,
    routePreference: RoutePreference,
    computedRoute: ComputedCampusRoute?,
    isNavigating: Boolean,
    activeStepIndex: Int,
    onSetMapMode: (MapViewMode) -> Unit,
    onSelectFacility: (String?) -> Unit,
    onOpenFacilityDetail: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSetOrigin: (String) -> Unit,
    onSetDestination: (String) -> Unit,
    onSwapEndpoints: () -> Unit,
    onSetRoutePreference: (RoutePreference) -> Unit,
    onStartNavigation: () -> Unit,
    onStopNavigation: () -> Unit,
    onAdvanceStep: (Int) -> Unit,
    onRouteToFacility: (String) -> Unit
) {
    val context = LocalContext.current
    var zoom by remember { mutableFloatStateOf(1.15f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var mapFilterCategory by remember { mutableStateOf(CampusCategories.ALL) }
    var searchFilter by remember { mutableStateOf("") }
    var sheetExpanded by remember { mutableStateOf(true) }
    var showLegendDialog by remember { mutableStateOf(false) }

    val visibleFacilities = remember(facilities, mapFilterCategory, searchFilter) {
        facilities.filter { fac ->
            val catMatch = mapFilterCategory == CampusCategories.ALL || fac.category == mapFilterCategory
            val q = searchFilter.trim().lowercase()
            val textMatch = q.isEmpty() ||
                fac.name.lowercase().contains(q) ||
                fac.building.lowercase().contains(q) ||
                fac.category.lowercase().contains(q)
            catMatch && textMatch
        }
    }

    val selectedFacility = remember(facilities, selectedFacilityId) {
        facilities.firstOrNull { it.id == selectedFacilityId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Upper Interactive Map Area (Zoomable REVA University Blueprint + Pins + Route Canvas)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
                .background(Color(0xFFEEF3FC))
        ) {
            // Zoomable & Pannable Campus Blueprint Surface
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            val newZoom = (zoom * gestureZoom).coerceIn(1.0f, 3.2f)
                            zoom = newZoom
                            val maxOffset = 460f * (newZoom - 0.85f)
                            panOffset = Offset(
                                x = (panOffset.x + pan.x).coerceIn(-maxOffset, maxOffset),
                                y = (panOffset.y + pan.y).coerceIn(-maxOffset, maxOffset)
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = zoom,
                            scaleY = zoom,
                            translationX = panOffset.x,
                            translationY = panOffset.y
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Exact aspect ratio of updated REVA_University_Campus_Blueprint (1199x1312)
                    val blueprintAspect = 1199f / 1312f
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .aspectRatio(blueprintAspect, matchHeightConstraintsFirst = maxWidth / maxHeight > blueprintAspect)
                    ) {
                        val mapWidthPx = constraints.maxWidth.toFloat()
                        val mapHeightPx = constraints.maxHeight.toFloat()

                        Image(
                            painter = painterResource(id = R.drawable.reva_campus_blueprint),
                            contentDescription = "Interactive REVA University Campus Blueprint Map",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Glowing Campus Route Path Overlay (when in Routes Mode)
                        if (mapMode == MapViewMode.ROUTES && computedRoute != null && computedRoute.pathPoints.size >= 2) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val path = Path()
                                computedRoute.pathPoints.forEachIndexed { idx, (nx, ny) ->
                                    val px = nx * size.width
                                    val py = ny * size.height
                                    if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                                }
                                // Outer white halo for contrast against blue roads
                                drawPath(
                                    path = path,
                                    color = Color.White.copy(alpha = 0.92f),
                                    style = Stroke(
                                        width = 8.dp.toPx() / zoom.coerceAtLeast(1f),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                                // Active Royal Purple / Electric Blue route line
                                drawPath(
                                    path = path,
                                    color = RoyalPurple,
                                    style = Stroke(
                                        width = 4.6.dp.toPx() / zoom.coerceAtLeast(1f),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f)
                                    )
                                )
                            }
                        }

                        // Interactive Building Markers plotted onto the Blueprint
                        val density = LocalDensity.current
                        visibleFacilities.forEach { facility ->
                            val isOrigin = mapMode == MapViewMode.ROUTES && facility.id == routeOriginId
                            val isDestination = mapMode == MapViewMode.ROUTES && facility.id == routeDestinationId
                            val isSelected = mapMode == MapViewMode.EXPLORE && facility.id == selectedFacilityId
                            val highlighted = isOrigin || isDestination || isSelected

                            val pinTint = when {
                                isOrigin -> ParkGreen
                                isDestination -> AlertCoral
                                isSelected -> RoyalPurple
                                else -> categoryColor(facility.category)
                            }

                            val pinSize = if (highlighted) 26.dp else 20.dp
                            val halfPinPx = with(density) { (pinSize / 2f).roundToPx() }
                            val px = (facility.mapX * mapWidthPx).roundToInt()
                            val py = (facility.mapY * mapHeightPx).roundToInt()

                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(px - halfPinPx, py - halfPinPx) }
                                    .clickable {
                                        onSelectFacility(facility.id)
                                        sheetExpanded = true
                                    }
                                    .testTag("map_pin_${facility.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = pinTint,
                                    border = BorderStroke(
                                        width = if (highlighted) 2.5.dp else 1.5.dp,
                                        color = Color.White
                                    ),
                                    shadowElevation = if (highlighted) 6.dp else 2.dp,
                                    modifier = Modifier.size(pinSize)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = when {
                                                isOrigin -> Icons.Rounded.MyLocation
                                                isDestination -> Icons.Rounded.Flag
                                                else -> categoryIcon(facility.category)
                                            },
                                            contentDescription = facility.name,
                                            tint = Color.White,
                                            modifier = Modifier.size(if (highlighted) 14.dp else 11.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TOP OVERLAY: Either Active Turn-by-Turn Navigation Banner (TechGo blue bar) OR Explore/Routes Segmented Toggle
            if (isNavigating && computedRoute != null) {
                val currentStep = computedRoute.steps.getOrNull(activeStepIndex) ?: computedRoute.steps.first()
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(12.dp)
                        .testTag("active_nav_banner"),
                    shape = RoundedCornerShape(18.dp),
                    color = NavyPrimary,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = turnIcon(currentStep.direction),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentStep.instruction,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Step ${activeStepIndex + 1} of ${computedRoute.steps.size} • ${currentStep.distanceMeters} m",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(
                            onClick = { onAdvanceStep(-1) },
                            enabled = activeStepIndex > 0
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous step", tint = Color.White)
                        }
                        IconButton(
                            onClick = { onAdvanceStep(1) },
                            enabled = activeStepIndex < computedRoute.steps.lastIndex
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next step", tint = Color.White)
                        }
                    }
                }
            } else {
                // Floating Mode Switcher (Explore | Routes) matching TechGo top map pills
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            MapModeChip(
                                label = strings.mapModeExplore,
                                selected = mapMode == MapViewMode.EXPLORE,
                                onClick = { onSetMapMode(MapViewMode.EXPLORE) },
                                tag = "map_mode_explore"
                            )
                            MapModeChip(
                                label = strings.mapModeRoutes,
                                selected = mapMode == MapViewMode.ROUTES,
                                onClick = { onSetMapMode(MapViewMode.ROUTES) },
                                tag = "map_mode_routes"
                            )
                        }
                    }
                }
            }

            // Right-Side Floating Zoom & Utility Controls
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MapFloatingControl(icon = Icons.Rounded.Add, contentDescription = "Zoom in") {
                    zoom = (zoom + 0.35f).coerceAtMost(3.2f)
                }
                MapFloatingControl(icon = Icons.Rounded.Remove, contentDescription = "Zoom out") {
                    zoom = (zoom - 0.35f).coerceAtLeast(1.0f)
                }
                MapFloatingControl(icon = Icons.Rounded.MyLocation, contentDescription = "Reset blueprint view") {
                    zoom = 1.15f
                    panOffset = Offset.Zero
                }
                MapFloatingControl(icon = Icons.Rounded.Info, contentDescription = "Map legend") {
                    showLegendDialog = true
                }
                MapFloatingControl(icon = Icons.Rounded.OpenInNew, contentDescription = "Open in Google Maps") {
                    val lat = selectedFacility?.latitude ?: 13.114092
                    val lng = selectedFacility?.longitude ?: 77.634993
                    val label = Uri.encode(selectedFacility?.name ?: "REVA University")
                    val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($label)")
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    runCatching { context.startActivity(intent) }
                }
            }
        }

        // Bottom Interactive Sheet (TechGo Explore / Routes / Turn-by-Turn Panel)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                // Drag / Expand Toggle Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { sheetExpanded = !sheetExpanded }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            isNavigating -> strings.stepByStepDirections
                            mapMode == MapViewMode.ROUTES -> "Campus Route Finder"
                            selectedFacility != null -> selectedFacility.name
                            else -> "Explore Blueprint (${visibleFacilities.size})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = if (sheetExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                        contentDescription = "Toggle map panel"
                    )
                }

                if (sheetExpanded) {
                    Spacer(modifier = Modifier.height(6.dp))
                    if (mapMode == MapViewMode.EXPLORE) {
                        ExploreBottomSheetContent(
                            strings = strings,
                            selectedFacility = selectedFacility,
                            visibleFacilities = visibleFacilities,
                            bookmarkedIds = bookmarkedIds,
                            searchFilter = searchFilter,
                            selectedCategory = mapFilterCategory,
                            onSearchChange = { searchFilter = it },
                            onCategorySelect = { mapFilterCategory = it },
                            onSelectFacility = onSelectFacility,
                            onOpenDetail = onOpenFacilityDetail,
                            onToggleBookmark = onToggleBookmark,
                            onRouteHere = onRouteToFacility
                        )
                    } else {
                        RoutesBottomSheetContent(
                            strings = strings,
                            facilities = facilities,
                            originId = routeOriginId,
                            destinationId = routeDestinationId,
                            preference = routePreference,
                            computedRoute = computedRoute,
                            isNavigating = isNavigating,
                            activeStepIndex = activeStepIndex,
                            onSetOrigin = onSetOrigin,
                            onSetDestination = onSetDestination,
                            onSwap = onSwapEndpoints,
                            onSelectPreference = onSetRoutePreference,
                            onStartNavigation = onStartNavigation,
                            onStopNavigation = onStopNavigation
                        )
                    }
                }
            }
        }
    }

    if (showLegendDialog) {
        AlertDialog(
            onDismissRequest = { showLegendDialog = false },
            title = { Text("REVA Blueprint Map Legend") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Pin positions align with the REVA University Campus Blueprint at Rukmini Knowledge Park, Yelahanka, Bengaluru, Karnataka 560064. Locations with verified GPS coordinates also open directly in Google Maps.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    listOf(
                        CampusCategories.DEPARTMENTS to "Academic Blocks & Schools",
                        CampusCategories.LIBRARY to "Central Library & Research",
                        CampusCategories.MEDICAL to "Health Centre & Medical",
                        CampusCategories.SHOPPING to "Brand Store & Campus Retail",
                        CampusCategories.GARDEN to "Administration Garden & Green Park",
                        CampusCategories.SPORTS to "Sports Ground, Courts & REVA Playground",
                        CampusCategories.HOSTELS to "Hostels, Zagreb House & News Centre",
                        CampusCategories.CAFETERIA to "Food Court & Dining"
                    ).forEach { (cat, desc) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(categoryColor(cat))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(desc, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLegendDialog = false }) { Text("Got it") }
            }
        )
    }
}

@Composable
private fun ExploreBottomSheetContent(
    strings: LocalizedStrings,
    selectedFacility: FacilityEntity?,
    visibleFacilities: List<FacilityEntity>,
    bookmarkedIds: Set<String>,
    searchFilter: String,
    selectedCategory: String,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onSelectFacility: (String?) -> Unit,
    onOpenDetail: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onRouteHere: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (selectedFacility != null) {
            val isBookmarked = bookmarkedIds.contains(selectedFacility.id)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryBadgePill(selectedFacility.category)
                        Row {
                            IconButton(
                                onClick = { onToggleBookmark(selectedFacility.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (isBookmarked) RoyalPurple else NavyPrimary
                                )
                            }
                            IconButton(
                                onClick = { onSelectFacility(null) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Deselect building")
                            }
                        }
                    }
                    Text(
                        text = "${selectedFacility.building} • ${selectedFacility.locationLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (selectedFacility.hasGpsCoordinates) {
                        Text(
                            text = "GPS: ${"%.6f".format(selectedFacility.latitude)}, ${"%.6f".format(selectedFacility.longitude)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ParkGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = selectedFacility.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onOpenDetail(selectedFacility.id) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Details")
                        }
                        Button(
                            onClick = { onRouteHere(selectedFacility.id) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                        ) {
                            Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.navigateHere)
                        }
                    }
                }
            }
        }

        // Quick Search & Category Filter Row
        OutlinedTextField(
            value = searchFilter,
            onValueChange = onSearchChange,
            placeholder = { Text("Filter blueprint pins...", style = MaterialTheme.typography.bodySmall) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("map_search_input")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf(CampusCategories.ALL) + CampusCategories.quickFilterOrder) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onCategorySelect(cat) },
                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        if (selectedFacility == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 155.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(visibleFacilities, key = { it.id }) { fac ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectFacility(fac.id) }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = categoryIcon(fac.category),
                            contentDescription = null,
                            tint = categoryColor(fac.category),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fac.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(fac.locationLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        TextButton(onClick = { onRouteHere(fac.id) }) {
                            Text("Route", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutesBottomSheetContent(
    strings: LocalizedStrings,
    facilities: List<FacilityEntity>,
    originId: String,
    destinationId: String,
    preference: RoutePreference,
    computedRoute: ComputedCampusRoute?,
    isNavigating: Boolean,
    activeStepIndex: Int,
    onSetOrigin: (String) -> Unit,
    onSetDestination: (String) -> Unit,
    onSwap: () -> Unit,
    onSelectPreference: (RoutePreference) -> Unit,
    onStartNavigation: () -> Unit,
    onStopNavigation: () -> Unit
) {
    val origin = facilities.firstOrNull { it.id == originId }
    val destination = facilities.firstOrNull { it.id == destinationId }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!isNavigating) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FacilityDropdownSelector(
                        label = strings.routeFrom,
                        selectedName = origin?.name ?: "Select origin",
                        dotColor = ParkGreen,
                        facilities = facilities,
                        onSelect = onSetOrigin,
                        tag = "route_origin_selector"
                    )
                    FacilityDropdownSelector(
                        label = strings.routeTo,
                        selectedName = destination?.name ?: "Select destination",
                        dotColor = AlertCoral,
                        facilities = facilities,
                        onSelect = onSetDestination,
                        tag = "route_destination_selector"
                    )
                }

                IconButton(
                    onClick = onSwap,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .testTag("route_swap_button")
                ) {
                    Icon(Icons.Rounded.SwapVert, contentDescription = "Swap start and destination", tint = NavyPrimary)
                }
            }

            // Route Preference Chips (like TechGo: Quickest, Shaded Walk, Accessible)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RoutePreference.entries) { pref ->
                    FilterChip(
                        selected = preference == pref,
                        onClick = { onSelectPreference(pref) },
                        label = { Text(pref.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            if (computedRoute != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, tint = NavyPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${computedRoute.estimatedMinutes} min walk (${computedRoute.totalDistanceMeters} m)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "${computedRoute.preference.label} • ${computedRoute.steps.size} steps",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = onStartNavigation,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BlueprintBlue),
                            modifier = Modifier.testTag("start_route_button")
                        ) {
                            Text(strings.startNavigation)
                        }
                    }
                }
            }
        } else if (computedRoute != null) {
            // Active Navigation Step-by-Step List + End Route CTA (TechGo style)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${computedRoute.estimatedMinutes} min • ${computedRoute.totalDistanceMeters} m to ${computedRoute.destination.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 170.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(computedRoute.steps) { index, step ->
                    val isCurrent = index == activeStepIndex
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCurrent) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = turnIcon(step.direction),
                                contentDescription = null,
                                tint = if (isCurrent) RoyalPurple else NavyPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.instruction,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = "${step.roadName} • ${step.distanceMeters} m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onStopNavigation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("end_route_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AlertCoral)
            ) {
                Text(strings.endRoute, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FacilityDropdownSelector(
    label: String,
    selectedName: String,
    dotColor: Color,
    facilities: List<FacilityEntity>,
    onSelect: (String) -> Unit,
    tag: String
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = true }
                .testTag(tag),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = selectedName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 320.dp)
        ) {
            facilities.forEach { fac ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(fac.name, fontWeight = FontWeight.Medium)
                            Text(fac.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(fac.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun MapModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(50),
        color = if (selected) NavyPrimary else Color.Transparent
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun MapFloatingControl(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = NavyPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun turnIcon(direction: TurnDirection) = when (direction) {
    TurnDirection.LEFT -> Icons.Rounded.TurnLeft
    TurnDirection.RIGHT -> Icons.Rounded.TurnRight
    TurnDirection.ARRIVE -> Icons.Rounded.Flag
    TurnDirection.START -> Icons.Rounded.DirectionsWalk
    TurnDirection.STRAIGHT -> Icons.Rounded.Straight
}
