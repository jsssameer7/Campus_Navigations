package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Straight
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TurnLeft
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.Warning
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.i18n.LocalizedStrings
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CampusCategories
import com.example.data.local.CampusMapConfigEntity
import com.example.data.local.CampusPhotoEntity
import com.example.data.local.ConstructionZoneEntity
import com.example.data.local.FacilityEntity
import com.example.data.location.CampusLocationTracker
import com.example.data.location.LiveLocationState
import com.example.data.routing.ComputedCampusRoute
import com.example.data.routing.RoutePreference
import com.example.data.routing.TurnDirection
import com.example.ui.components.CampusBlueprintImage
import com.example.ui.components.CampusPhotoImage
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.EventPosterImage
import com.example.ui.components.categoryColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.BlueprintBlue
import com.example.ui.theme.CampusGold
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.ParkGreen
import com.example.ui.theme.RoyalPurple
import com.example.viewmodel.CampusViewModel
import com.example.viewmodel.MapViewMode
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val FILTER_EVENTS = "Events"
private const val FILTER_CONSTRUCTIONS = "Constructions"
private const val FILTER_PHOTOS = "Photos"

@Composable
fun CampusMapScreen(
    strings: LocalizedStrings,
    facilities: List<FacilityEntity>,
    announcements: List<AnnouncementEntity>,
    constructionZones: List<ConstructionZoneEntity>,
    mapConfig: CampusMapConfigEntity,
    campusPhotos: List<CampusPhotoEntity>,
    liveLocation: LiveLocationState,
    bookmarkedIds: Set<String>,
    mapMode: MapViewMode,
    selectedFacilityId: String?,
    selectedEventId: String?,
    selectedConstructionId: String?,
    selectedPhotoId: String?,
    routeOriginId: String,
    routeDestinationId: String,
    routePreference: RoutePreference,
    computedRoute: ComputedCampusRoute?,
    isNavigating: Boolean,
    activeStepIndex: Int,
    onSetMapMode: (MapViewMode) -> Unit,
    onSelectFacility: (String?) -> Unit,
    onSelectEvent: (String?) -> Unit,
    onSelectConstruction: (String?) -> Unit,
    onSelectPhoto: (String?) -> Unit,
    onOpenFacilityDetail: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSetOrigin: (String) -> Unit,
    onSetDestination: (String) -> Unit,
    onSwapEndpoints: () -> Unit,
    onSetRoutePreference: (RoutePreference) -> Unit,
    onStartNavigation: () -> Unit,
    onStopNavigation: () -> Unit,
    onAdvanceStep: (Int) -> Unit,
    onRouteToFacility: (String) -> Unit,
    onRouteToEvent: (AnnouncementEntity) -> Unit,
    onRouteToPhoto: (CampusPhotoEntity) -> Unit,
    onStartLiveTracking: (Boolean) -> Unit,
    onStopLiveTracking: () -> Unit,
    onUseLiveLocationOrigin: () -> Unit,
    searchHistory: List<String> = emptyList(),
    onRecordSearch: (String) -> Unit = {},
    showBookmarkActions: Boolean = true
) {
    val context = LocalContext.current
    var zoom by remember { mutableFloatStateOf(1.15f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var mapFilterCategory by remember { mutableStateOf(CampusCategories.ALL) }
    var searchFilter by remember { mutableStateOf("") }
    var sheetExpanded by remember { mutableStateOf(true) }
    var showLegendDialog by remember { mutableStateOf(false) }
    var offCampusCardDismissed by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }

    LaunchedEffect(searchFilter) {
        val trimmed = searchFilter.trim()
        if (trimmed.length >= 3) {
            delay(950)
            onRecordSearch(trimmed)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
            (grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
        offCampusCardDismissed = false
        onStartLiveTracking(granted)
    }

    fun triggerLocationTracking() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            offCampusCardDismissed = false
            onStartLiveTracking(true)
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    fun openCampusGoogleMaps() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(CampusLocationTracker.REVA_GOOGLE_MAPS_URL))
        runCatching { context.startActivity(intent) }
    }

    val facilityMap = remember(facilities) { facilities.associateBy { it.id } }

    val visibleFacilities = remember(facilities, mapFilterCategory, searchFilter) {
        if (mapFilterCategory == FILTER_EVENTS || mapFilterCategory == FILTER_CONSTRUCTIONS || mapFilterCategory == FILTER_PHOTOS) {
            emptyList()
        } else {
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
    }

    val mappedEvents = remember(announcements, facilityMap, mapFilterCategory, searchFilter) {
        if (mapFilterCategory != CampusCategories.ALL && mapFilterCategory != FILTER_EVENTS) {
            emptyList()
        } else {
            val q = searchFilter.trim().lowercase()
            announcements.mapNotNull { ann ->
                val linked = facilityMap[ann.facilityId]
                val x = ann.mapX ?: linked?.mapX
                val y = ann.mapY ?: linked?.mapY
                if (x != null && y != null && (q.isEmpty() || ann.title.lowercase().contains(q) || ann.locationName.lowercase().contains(q))) {
                    Triple(ann, x, y)
                } else null
            }
        }
    }

    val visibleConstructions = remember(constructionZones, mapFilterCategory, searchFilter) {
        val active = constructionZones.filter { it.isActive }
        if (mapFilterCategory != CampusCategories.ALL && mapFilterCategory != FILTER_CONSTRUCTIONS) {
            emptyList()
        } else {
            val q = searchFilter.trim().lowercase()
            active.filter { q.isEmpty() || it.title.lowercase().contains(q) || it.severity.lowercase().contains(q) }
        }
    }

    val visiblePhotos = remember(campusPhotos, mapFilterCategory, searchFilter, selectedPhotoId) {
        val q = searchFilter.trim().lowercase()
        val matches = campusPhotos.filter {
            q.isEmpty() || it.title.lowercase().contains(q) || it.placeName.lowercase().contains(q)
        }
        when {
            mapFilterCategory == FILTER_PHOTOS -> matches
            selectedPhotoId != null -> campusPhotos.filter { it.id == selectedPhotoId }
            else -> emptyList()
        }
    }

    val selectedFacility = remember(facilities, selectedFacilityId) {
        facilities.firstOrNull { it.id == selectedFacilityId }
    }
    val selectedEvent = remember(announcements, selectedEventId) {
        announcements.firstOrNull { it.id == selectedEventId }
    }
    val selectedConstruction = remember(constructionZones, selectedConstructionId) {
        constructionZones.firstOrNull { it.id == selectedConstructionId }
    }
    val selectedPhoto = remember(campusPhotos, selectedPhotoId) {
        campusPhotos.firstOrNull { it.id == selectedPhotoId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Upper Interactive Map Area (Zoomable Campus Blueprint + Pins + Live GPS Dot + Route Canvas)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clipToBounds()
                .background(Color(0xFFEEF3FC))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            val newZoom = (zoom * gestureZoom).coerceIn(1.0f, 3.4f)
                            zoom = newZoom
                            val maxOffset = 520f * (newZoom - 0.85f)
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
                    val blueprintAspect = mapConfig.blueprintAspectRatio.coerceIn(0.4f, 2.2f)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .aspectRatio(blueprintAspect, matchHeightConstraintsFirst = maxWidth / maxHeight > blueprintAspect)
                    ) {
                        val mapWidthPx = constraints.maxWidth.toFloat()
                        val mapHeightPx = constraints.maxHeight.toFloat()
                        val density = LocalDensity.current

                        CampusBlueprintImage(
                            customPath = mapConfig.customBlueprintPath,
                            contentDescription = mapConfig.mapTitle,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Glowing Campus Route Path Overlay (Routes Mode)
                        if (mapMode == MapViewMode.ROUTES && computedRoute != null && computedRoute.pathPoints.size >= 2) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val path = Path()
                                computedRoute.pathPoints.forEachIndexed { idx, (nx, ny) ->
                                    val px = nx * size.width
                                    val py = ny * size.height
                                    if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                                }
                                drawPath(
                                    path = path,
                                    color = Color.White.copy(alpha = 0.92f),
                                    style = Stroke(
                                        width = 8.dp.toPx() / zoom.coerceAtLeast(1f),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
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

                        // Facility Markers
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

                        // Active Construction Zone Markers
                        visibleConstructions.forEach { zone ->
                            val isSelected = selectedConstructionId == zone.id
                            val pinSize = if (isSelected) 28.dp else 22.dp
                            val halfPinPx = with(density) { (pinSize / 2f).roundToPx() }
                            val px = (zone.mapX * mapWidthPx).roundToInt()
                            val py = (zone.mapY * mapHeightPx).roundToInt()
                            val zoneColor = if (zone.severity == "BLOCKED") AlertCoral else CampusGold

                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(px - halfPinPx, py - halfPinPx) }
                                    .clickable {
                                        onSelectConstruction(zone.id)
                                        sheetExpanded = true
                                    }
                                    .testTag("map_construction_${zone.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = zoneColor,
                                    border = BorderStroke(2.dp, Color.White),
                                    shadowElevation = if (isSelected) 6.dp else 3.dp,
                                    modifier = Modifier.size(pinSize)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (zone.severity == "BLOCKED") Icons.Rounded.Warning else Icons.Rounded.Construction,
                                            contentDescription = zone.title,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Notice Board & Running Event Markers
                        mappedEvents.forEach { (event, ex, ey) ->
                            val isSelected = selectedEventId == event.id
                            val pinSize = if (isSelected || event.isRunningNow) 26.dp else 20.dp
                            val halfPinPx = with(density) { (pinSize / 2f).roundToPx() }
                            val px = (ex * mapWidthPx).roundToInt()
                            val py = (ey * mapHeightPx).roundToInt()
                            val ringColor = if (event.isRunningNow) ParkGreen else Color.White

                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(px - halfPinPx, py - halfPinPx) }
                                    .clickable {
                                        onSelectEvent(event.id)
                                        sheetExpanded = true
                                    }
                                    .testTag("map_event_${event.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (event.isRunningNow) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = ParkGreen,
                                            shadowElevation = 2.dp
                                        ) {
                                            Text(
                                                text = "LIVE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = RoyalPurple,
                                        border = BorderStroke(if (event.isRunningNow) 2.5.dp else 1.5.dp, ringColor),
                                        shadowElevation = 5.dp,
                                        modifier = Modifier.size(pinSize)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Event,
                                                contentDescription = event.title,
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Tagged Campus Photo Pins (Photos filter or selected photo pin)
                        visiblePhotos.forEach { photo ->
                            val isSelected = selectedPhotoId == photo.id
                            val pinSize = if (isSelected) 28.dp else 22.dp
                            val halfPinPx = with(density) { (pinSize / 2f).roundToPx() }
                            val px = (photo.mapX * mapWidthPx).roundToInt()
                            val py = (photo.mapY * mapHeightPx).roundToInt()

                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(px - halfPinPx, py - halfPinPx) }
                                    .clickable {
                                        onSelectPhoto(photo.id)
                                        sheetExpanded = true
                                    }
                                    .testTag("map_photo_${photo.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) CampusGold else NavyPrimary,
                                    border = BorderStroke(2.dp, Color.White),
                                    shadowElevation = if (isSelected) 7.dp else 3.dp,
                                    modifier = Modifier.size(pinSize)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhotoCamera,
                                            contentDescription = photo.title,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Live User GPS Movement Dot (On Campus)
                        if (liveLocation.isOnCampus && liveLocation.blueprintX != null && liveLocation.blueprintY != null) {
                            val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
                            val pulseRadius by infiniteTransition.animateFloat(
                                initialValue = 1.0f,
                                targetValue = 1.65f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1100),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "pulse_scale"
                            )
                            val px = (liveLocation.blueprintX * mapWidthPx).roundToInt()
                            val py = (liveLocation.blueprintY * mapHeightPx).roundToInt()
                            val outerPx = with(density) { 18.dp.roundToPx() }

                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(px - outerPx, py - outerPx) }
                                    .size(36.dp)
                                    .testTag("map_live_user_dot"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size((20 * pulseRadius).dp)
                                        .clip(CircleShape)
                                        .background(BlueprintBlue.copy(alpha = 0.28f))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(BlueprintBlue)
                                        .border(2.5.dp, Color.White, CircleShape)
                                )
                            }
                        }
                    }
                }
            }

            // TOP OVERLAY: Turn-by-Turn Banner OR Explore/Routes + Live Tracking Pill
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
                        IconButton(onClick = { onAdvanceStep(-1) }, enabled = activeStepIndex > 0) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous step", tint = Color.White)
                        }
                        IconButton(onClick = { onAdvanceStep(1) }, enabled = activeStepIndex < computedRoute.steps.lastIndex) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next step", tint = Color.White)
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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

                    // Live Movement Status Pill
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                if (liveLocation.isTracking) onStopLiveTracking() else triggerLocationTracking()
                            }
                            .testTag("live_tracking_pill"),
                        shape = RoundedCornerShape(50),
                        color = when {
                            liveLocation.isOnCampus -> ParkGreen
                            liveLocation.isOutsideCampus -> AlertCoral
                            liveLocation.isTracking -> BlueprintBlue
                            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                        },
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (liveLocation.isTracking) Icons.Rounded.GpsFixed else Icons.Rounded.GpsNotFixed,
                                contentDescription = "Live GPS status",
                                tint = if (liveLocation.isTracking) Color.White else NavyPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = liveLocation.statusMessage,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (liveLocation.isTracking) Color.White else NavyPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // OUTSIDE CAMPUS GOOGLE MAPS REDIRECT BANNER (with Go to College & Re-search College Map)
            if (liveLocation.isOutsideCampus && !offCampusCardDismissed) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(12.dp)
                        .testTag("outside_campus_banner"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.5.dp, AlertCoral)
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
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = AlertCoral, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Outside REVA Campus",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = AlertCoral
                                )
                            }
                            IconButton(onClick = { offCampusCardDismissed = true }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Dismiss outside notice", modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(
                            text = "You appear to be outside the college perimeter. Open REVA University directly in Google Maps for road directions, or re-search the indoor college map.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { openCampusGoogleMaps() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("outside_open_google_maps"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BlueprintBlue)
                            ) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Google Maps", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = {
                                    offCampusCardDismissed = true
                                    onSetMapMode(MapViewMode.EXPLORE)
                                    mapFilterCategory = CampusCategories.ALL
                                    searchFilter = ""
                                    sheetExpanded = true
                                    runCatching { searchFocusRequester.requestFocus() }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("research_college_map_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Re-search Map", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Right-Side Floating Zoom, Live Track & Google Maps Controls
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MapFloatingControl(
                    icon = if (liveLocation.isTracking) Icons.Rounded.GpsFixed else Icons.Rounded.MyLocation,
                    contentDescription = "Track my movement on campus",
                    tint = if (liveLocation.isOnCampus) ParkGreen else if (liveLocation.isOutsideCampus) AlertCoral else NavyPrimary
                ) {
                    if (liveLocation.isTracking && liveLocation.isOnCampus) {
                        zoom = 1.6f
                        panOffset = Offset.Zero
                    } else {
                        triggerLocationTracking()
                    }
                }
                MapFloatingControl(icon = Icons.Rounded.Add, contentDescription = "Zoom in") {
                    zoom = (zoom + 0.35f).coerceAtMost(3.4f)
                }
                MapFloatingControl(icon = Icons.Rounded.Remove, contentDescription = "Zoom out") {
                    zoom = (zoom - 0.35f).coerceAtLeast(1.0f)
                }
                MapFloatingControl(icon = Icons.Rounded.Info, contentDescription = "Map legend") {
                    showLegendDialog = true
                }
                MapFloatingControl(icon = Icons.Rounded.OpenInNew, contentDescription = "Open REVA Campus in Google Maps") {
                    openCampusGoogleMaps()
                }
            }
        }

        // Bottom Interactive Sheet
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
                            selectedPhoto != null -> selectedPhoto.title
                            selectedEvent != null -> selectedEvent.title
                            selectedConstruction != null -> selectedConstruction.title
                            selectedFacility != null -> selectedFacility.name
                            else -> "Explore Campus (${visibleFacilities.size} places • ${campusPhotos.size} photos)"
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
                            selectedEvent = selectedEvent,
                            selectedConstruction = selectedConstruction,
                            selectedPhoto = selectedPhoto,
                            campusPhotos = campusPhotos,
                            visibleFacilities = visibleFacilities,
                            mappedEvents = mappedEvents.map { it.first },
                            visibleConstructions = visibleConstructions,
                            bookmarkedIds = bookmarkedIds,
                            searchFilter = searchFilter,
                            searchHistory = searchHistory,
                            showBookmarkActions = showBookmarkActions,
                            selectedCategory = mapFilterCategory,
                            searchFocusRequester = searchFocusRequester,
                            onSearchChange = { searchFilter = it },
                            onSubmitSearch = { q -> if (q.isNotBlank()) onRecordSearch(q.trim()) },
                            onCategorySelect = { mapFilterCategory = it },
                            onSelectFacility = { id ->
                                if (id != null && searchFilter.isNotBlank()) onRecordSearch(searchFilter.trim())
                                onSelectFacility(id)
                            },
                            onSelectEvent = { id ->
                                if (id != null && searchFilter.isNotBlank()) onRecordSearch(searchFilter.trim())
                                onSelectEvent(id)
                            },
                            onSelectConstruction = onSelectConstruction,
                            onSelectPhoto = { id ->
                                if (id != null && searchFilter.isNotBlank()) onRecordSearch(searchFilter.trim())
                                onSelectPhoto(id)
                            },
                            onOpenDetail = onOpenFacilityDetail,
                            onToggleBookmark = onToggleBookmark,
                            onRouteHere = onRouteToFacility,
                            onRouteToEvent = onRouteToEvent,
                            onRouteToPhoto = onRouteToPhoto,
                            onOpenGoogleMaps = { openCampusGoogleMaps() }
                        )
                    } else {
                        RoutesBottomSheetContent(
                            strings = strings,
                            facilities = facilities,
                            liveLocation = liveLocation,
                            originId = routeOriginId,
                            destinationId = routeDestinationId,
                            preference = routePreference,
                            computedRoute = computedRoute,
                            isNavigating = isNavigating,
                            activeStepIndex = activeStepIndex,
                            onSetOrigin = onSetOrigin,
                            onSetDestination = onSetDestination,
                            onUseLiveOrigin = {
                                if (!liveLocation.isTracking) {
                                    triggerLocationTracking()
                                } else {
                                    onUseLiveLocationOrigin()
                                }
                            },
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
                        "Blue pulsing dot = Your live GPS movement on campus. Purple star = Running/Upcoming Campus Event. Amber cone = Active Construction/Detour.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    listOf(
                        BlueprintBlue to "Your Live Moving GPS Location",
                        RoyalPurple to "Campus Events & Notice Board Pins",
                        CampusGold to "Construction / Pathway Caution",
                        AlertCoral to "Blocked Zone / Medical / Destination",
                        ParkGreen to "Gardens, Sports & Route Origin",
                        NavyPrimary to "Academic & Administrative Blocks"
                    ).forEach { (color, desc) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(desc, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showLegendDialog = false
                    openCampusGoogleMaps()
                }) {
                    Text("Open Google Maps")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLegendDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ExploreBottomSheetContent(
    strings: LocalizedStrings,
    selectedFacility: FacilityEntity?,
    selectedEvent: AnnouncementEntity?,
    selectedConstruction: ConstructionZoneEntity?,
    selectedPhoto: CampusPhotoEntity?,
    campusPhotos: List<CampusPhotoEntity>,
    visibleFacilities: List<FacilityEntity>,
    mappedEvents: List<AnnouncementEntity>,
    visibleConstructions: List<ConstructionZoneEntity>,
    bookmarkedIds: Set<String>,
    searchFilter: String,
    searchHistory: List<String>,
    showBookmarkActions: Boolean,
    selectedCategory: String,
    searchFocusRequester: FocusRequester,
    onSearchChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onSelectFacility: (String?) -> Unit,
    onSelectEvent: (String?) -> Unit,
    onSelectConstruction: (String?) -> Unit,
    onSelectPhoto: (String?) -> Unit,
    onOpenDetail: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onRouteHere: (String) -> Unit,
    onRouteToEvent: (AnnouncementEntity) -> Unit,
    onRouteToPhoto: (CampusPhotoEntity) -> Unit,
    onOpenGoogleMaps: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (selectedPhoto != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.5f))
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
                        Text(
                            text = "Tagged Place: ${selectedPhoto.placeName}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = RoyalPurple,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onSelectPhoto(null) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close photo card")
                        }
                    }
                    CampusPhotoImage(
                        drawableName = selectedPhoto.drawableName,
                        imagePath = selectedPhoto.imagePath,
                        contentDescription = selectedPhoto.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Text(
                        text = selectedPhoto.caption,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Button(
                        onClick = { onRouteToPhoto(selectedPhoto) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                    ) {
                        Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Navigate to ${selectedPhoto.placeName}")
                    }
                }
            }
        } else if (selectedEvent != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, RoyalPurple.copy(alpha = 0.45f))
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
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (selectedEvent.isRunningNow) {
                                Surface(shape = RoundedCornerShape(50), color = ParkGreen) {
                                    Text(
                                        "RUNNING NOW",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            CategoryBadgePill(selectedEvent.category)
                        }
                        IconButton(onClick = { onSelectEvent(null) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close event card")
                        }
                    }

                    EventPosterImage(
                        posterPath = selectedEvent.posterPath,
                        facilityId = selectedEvent.facilityId,
                        category = selectedEvent.category,
                        contentDescription = "Event poster for ${selectedEvent.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )

                    Text(
                        text = "${selectedEvent.dateLabel} • ${selectedEvent.timeLabel} • ${selectedEvent.locationName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = selectedEvent.summary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Button(
                        onClick = { onRouteToEvent(selectedEvent) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                    ) {
                        Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Navigate to Event")
                    }
                }
            }
        } else if (selectedConstruction != null) {
            val isBlocked = selectedConstruction.severity.equals("BLOCKED", ignoreCase = true)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = (if (isBlocked) AlertCoral else CampusGold).copy(alpha = 0.14f),
                border = BorderStroke(1.dp, if (isBlocked) AlertCoral else CampusGold)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isBlocked) AlertCoral else CampusGold
                        ) {
                            Text(
                                text = "CONSTRUCTION • ${selectedConstruction.severity}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        IconButton(onClick = { onSelectConstruction(null) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close construction notice")
                        }
                    }
                    Text(selectedConstruction.description, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "Timeline: ${selectedConstruction.expectedEndDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (selectedFacility != null) {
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
                            if (showBookmarkActions) {
                                IconButton(onClick = { onToggleBookmark(selectedFacility.id) }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Bookmark",
                                        tint = if (isBookmarked) RoyalPurple else NavyPrimary
                                    )
                                }
                            }
                            IconButton(onClick = { onSelectFacility(null) }, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = "Deselect building")
                            }
                        }
                    }
                    Text(
                        text = "${selectedFacility.building} • ${selectedFacility.locationLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val facPhotos = remember(campusPhotos, selectedFacility.id) {
                        campusPhotos.filter { it.facilityId == selectedFacility.id }
                    }
                    if (facPhotos.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(facPhotos, key = { it.id }) { photo ->
                                CampusPhotoImage(
                                    drawableName = photo.drawableName,
                                    imagePath = photo.imagePath,
                                    contentDescription = photo.title,
                                    modifier = Modifier
                                        .size(width = 136.dp, height = 78.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectPhoto(photo.id) }
                                )
                            }
                        }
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchFilter,
                onValueChange = onSearchChange,
                placeholder = { Text("Search or re-search college map...", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchFilter.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(16.dp))
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(searchFilter) }),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(searchFocusRequester)
                    .testTag("map_search_input")
            )
            OutlinedButton(
                onClick = onOpenGoogleMaps,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = "Google Maps", modifier = Modifier.size(18.dp))
            }
        }

        if (searchFilter.isBlank() && searchHistory.isNotEmpty() && selectedFacility == null && selectedEvent == null && selectedConstruction == null && selectedPhoto == null) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(searchHistory.take(5)) { query ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                onSearchChange(query)
                                onSubmitSearch(query)
                            },
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(13.dp), tint = NavyPrimary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(query, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val mapFilters = listOf(CampusCategories.ALL, FILTER_PHOTOS, FILTER_EVENTS, FILTER_CONSTRUCTIONS) + CampusCategories.quickFilterOrder
            items(mapFilters) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onCategorySelect(cat) },
                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        if (selectedFacility == null && selectedEvent == null && selectedConstruction == null && selectedPhoto == null) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 155.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (selectedCategory) {
                    FILTER_PHOTOS -> {
                        val q = searchFilter.trim().lowercase()
                        val filteredPhotos = campusPhotos.filter {
                            q.isEmpty() || it.title.lowercase().contains(q) || it.placeName.lowercase().contains(q)
                        }
                        items(filteredPhotos, key = { it.id }) { photo ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectPhoto(photo.id) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CampusPhotoImage(
                                    drawableName = photo.drawableName,
                                    imagePath = photo.imagePath,
                                    contentDescription = photo.title,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(photo.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(photo.placeName, style = MaterialTheme.typography.bodySmall, color = RoyalPurple, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                TextButton(onClick = { onRouteToPhoto(photo) }) {
                                    Text("Route", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    FILTER_EVENTS -> {
                        items(mappedEvents, key = { it.id }) { ev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectEvent(ev.id) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EventPosterImage(
                                    posterPath = ev.posterPath,
                                    facilityId = ev.facilityId,
                                    category = ev.category,
                                    contentDescription = ev.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (ev.isRunningNow) "LIVE • ${ev.title}" else ev.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (ev.isRunningNow) ParkGreen else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ev.locationName} • ${ev.timeLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(onClick = { onRouteToEvent(ev) }) {
                                    Text("Route", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    FILTER_CONSTRUCTIONS -> {
                        items(visibleConstructions, key = { it.id }) { zone ->
                            val isBlocked = zone.severity.equals("BLOCKED", ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectConstruction(zone.id) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isBlocked) Icons.Rounded.Warning else Icons.Rounded.Construction,
                                    contentDescription = null,
                                    tint = if (isBlocked) AlertCoral else CampusGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(zone.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${zone.severity} • ${zone.expectedEndDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    else -> {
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
    }
}

@Composable
private fun RoutesBottomSheetContent(
    strings: LocalizedStrings,
    facilities: List<FacilityEntity>,
    liveLocation: LiveLocationState,
    originId: String,
    destinationId: String,
    preference: RoutePreference,
    computedRoute: ComputedCampusRoute?,
    isNavigating: Boolean,
    activeStepIndex: Int,
    onSetOrigin: (String) -> Unit,
    onSetDestination: (String) -> Unit,
    onUseLiveOrigin: () -> Unit,
    onSwap: () -> Unit,
    onSelectPreference: (RoutePreference) -> Unit,
    onStartNavigation: () -> Unit,
    onStopNavigation: () -> Unit
) {
    val originName = if (originId == CampusViewModel.ORIGIN_LIVE_LOCATION) {
        "My Live Campus Location"
    } else {
        facilities.firstOrNull { it.id == originId }?.name ?: "Select origin"
    }
    val destinationName = computedRoute?.destination?.name
        ?: facilities.firstOrNull { it.id == destinationId }?.name
        ?: "Select destination"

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
                        selectedName = originName,
                        dotColor = if (originId == CampusViewModel.ORIGIN_LIVE_LOCATION) BlueprintBlue else ParkGreen,
                        facilities = facilities,
                        includeLiveOption = liveLocation.isOnCampus,
                        onSelect = onSetOrigin,
                        tag = "route_origin_selector"
                    )
                    FacilityDropdownSelector(
                        label = strings.routeTo,
                        selectedName = destinationName,
                        dotColor = AlertCoral,
                        facilities = facilities,
                        includeLiveOption = false,
                        onSelect = onSetDestination,
                        tag = "route_destination_selector"
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onSwap,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .testTag("route_swap_button")
                    ) {
                        Icon(Icons.Rounded.SwapVert, contentDescription = "Swap start and destination", tint = NavyPrimary)
                    }
                    IconButton(
                        onClick = onUseLiveOrigin,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(BlueprintBlue.copy(alpha = 0.14f))
                            .testTag("route_use_live_origin")
                    ) {
                        Icon(Icons.Rounded.GpsFixed, contentDescription = "Start from my live GPS location", tint = BlueprintBlue)
                    }
                }
            }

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
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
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
                                    text = buildString {
                                        append("${computedRoute.preference.label} • ${computedRoute.steps.size} steps")
                                        if (computedRoute.bypassedConstructionCount > 0) {
                                            append(" • Detour active")
                                        }
                                    },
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
            Text(
                text = "${computedRoute.estimatedMinutes} min • ${computedRoute.totalDistanceMeters} m to ${computedRoute.destination.name}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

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
    includeLiveOption: Boolean,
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
            if (includeLiveOption) {
                DropdownMenuItem(
                    text = {
                        Column {
                            Text("My Live Campus Location", fontWeight = FontWeight.Bold, color = BlueprintBlue)
                            Text("Tracks your GPS movement", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(CampusViewModel.ORIGIN_LIVE_LOCATION)
                    }
                )
            }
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
    tint: Color = NavyPrimary,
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
                tint = tint,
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
