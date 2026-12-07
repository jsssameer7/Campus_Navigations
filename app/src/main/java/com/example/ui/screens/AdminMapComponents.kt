package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.CampusMapConfigEntity
import com.example.data.local.ConstructionZoneEntity
import com.example.data.local.FacilityEntity
import com.example.ui.components.CampusBlueprintImage
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CampusGold
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.ParkGreen
import com.example.ui.theme.RoyalPurple
import java.util.UUID
import kotlin.math.roundToInt

/**
 * Visual tap-on-blueprint coordinate picker for Admin editors (Facilities, Events, Constructions).
 */
@Composable
fun BlueprintPointerPicker(
    mapConfig: CampusMapConfigEntity,
    facilities: List<FacilityEntity>,
    selectedX: Float,
    selectedY: Float,
    pinColor: Color = RoyalPurple,
    label: String = "Tap anywhere on blueprint to move pointer",
    onPickCoordinates: (Float, Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = NavyPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "X: ${"%.3f".format(selectedX)} • Y: ${"%.3f".format(selectedY)}",
                style = MaterialTheme.typography.labelSmall,
                color = RoyalPurple,
                fontWeight = FontWeight.Bold
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(mapConfig.blueprintAspectRatio.coerceIn(0.6f, 1.5f))
                .clip(RoundedCornerShape(14.dp))
                .border(1.5.dp, NavyPrimary.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val nx = (offset.x / size.width.toFloat()).coerceIn(0.03f, 0.97f)
                        val ny = (offset.y / size.height.toFloat()).coerceIn(0.03f, 0.97f)
                        onPickCoordinates(nx, ny)
                    }
                }
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val pinHalfPx = with(density) { 12.dp.toPx() }
            val refHalfPx = with(density) { 4.dp.toPx() }

            CampusBlueprintImage(
                customPath = mapConfig.customBlueprintPath,
                contentDescription = "Blueprint pointer picker",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )

            // Reference markers for existing campus landmarks
            facilities.forEach { fac ->
                val rx = (fac.mapX * widthPx - refHalfPx).roundToInt()
                val ry = (fac.mapY * heightPx - refHalfPx).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(rx, ry) }
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(NavyPrimary.copy(alpha = 0.55f))
                        .border(1.dp, Color.White, CircleShape)
                )
            }

            // Selected active pointer pin
            val sx = (selectedX * widthPx - pinHalfPx).roundToInt()
            val sy = (selectedY * heightPx - pinHalfPx).roundToInt()
            Box(
                modifier = Modifier
                    .offset { IntOffset(sx, sy) }
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(pinColor)
                    .border(2.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Place,
                    contentDescription = "Selected pointer",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun AdminMapAndPointersColumnItems(
    mapConfig: CampusMapConfigEntity,
    facilities: List<FacilityEntity>,
    onUpgradeCampusMap: (Uri?, String) -> Unit,
    onResetCampusMap: () -> Unit,
    onRenameAndMoveFacility: (FacilityEntity) -> Unit
) {
    var mapTitle by remember(mapConfig.mapTitle) { mutableStateOf(mapConfig.mapTitle) }
    var pickedMapUri by remember { mutableStateOf<Uri?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val mapPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedMapUri = uri
        }
    }

    val filteredFacilities = remember(facilities, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) facilities
        else facilities.filter {
            it.name.lowercase().contains(q) ||
                it.building.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Upgrade Campus Blueprint Map Card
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
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = RoyalPurple)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Upgrade College Blueprint Map",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Upload an updated campus map image and title, or restore the built-in REVA University blueprint.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                ) {
                    if (pickedMapUri != null) {
                        AsyncImage(
                            model = pickedMapUri,
                            contentDescription = "Selected upgraded map preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CampusBlueprintImage(
                            customPath = mapConfig.customBlueprintPath,
                            contentDescription = "Current active campus blueprint",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                OutlinedTextField(
                    value = mapTitle,
                    onValueChange = { mapTitle = it },
                    label = { Text("Map Header Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            mapPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_pick_map_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (pickedMapUri == null) "Select New Map" else "Change Image")
                    }

                    Button(
                        onClick = {
                            onUpgradeCampusMap(pickedMapUri, mapTitle)
                            pickedMapUri = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_save_map_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                    ) {
                        Text("Apply Map Upgrade")
                    }
                }

                if (mapConfig.customBlueprintPath != null || pickedMapUri != null) {
                    TextButton(
                        onClick = {
                            pickedMapUri = null
                            onResetCampusMap()
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Restore Default REVA Blueprint", color = AlertCoral)
                    }
                }
            }
        }

        // 2. Rename Locations & Move Map Pointers
        Text(
            text = "Rename Locations & Reposition Map Pointers",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = NavyPrimary
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Filter campus locations...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        filteredFacilities.forEach { fac ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = fac.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${fac.category} • Pin (${"%.2f".format(fac.mapX)}, ${"%.2f".format(fac.mapY)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { onRenameAndMoveFacility(fac) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.EditLocationAlt, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Name & Pin", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickRenamePointerDialog(
    facility: FacilityEntity,
    mapConfig: CampusMapConfigEntity,
    facilities: List<FacilityEntity>,
    onDismiss: () -> Unit,
    onSave: (String, Float, Float) -> Unit
) {
    var name by remember { mutableStateOf(facility.name) }
    var mapX by remember { mutableFloatStateOf(facility.mapX) }
    var mapY by remember { mutableFloatStateOf(facility.mapY) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename & Move Pointer") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Location Name*") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                BlueprintPointerPicker(
                    mapConfig = mapConfig,
                    facilities = facilities,
                    selectedX = mapX,
                    selectedY = mapY,
                    pinColor = RoyalPurple,
                    label = "Tap map to reposition this building's pointer",
                    onPickCoordinates = { x, y ->
                        mapX = x
                        mapY = y
                    }
                )
                if (err != null) {
                    Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isBlank()) {
                    err = "Location name cannot be empty."
                } else {
                    onSave(name.trim(), mapX, mapY)
                }
            }) { Text("Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ConstructionEditorDialog(
    initial: ConstructionZoneEntity?,
    mapConfig: CampusMapConfigEntity,
    facilities: List<FacilityEntity>,
    onDismiss: () -> Unit,
    onSave: (ConstructionZoneEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var severity by remember { mutableStateOf(initial?.severity ?: "CAUTION") }
    var expectedEndDate by remember { mutableStateOf(initial?.expectedEndDate ?: "Ongoing") }
    var isActive by remember { mutableStateOf(initial?.isActive ?: true) }
    var mapX by remember { mutableFloatStateOf(initial?.mapX ?: 0.36f) }
    var mapY by remember { mutableFloatStateOf(initial?.mapY ?: 0.45f) }
    var err by remember { mutableStateOf<String?>(null) }

    val severities = listOf("CAUTION", "DETOUR", "BLOCKED")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Construction, contentDescription = null, tint = CampusGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (initial == null) "Map Construction Zone" else "Edit Construction Zone")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Zone / Work Title*") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Advisory Details*") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Severity Level (BLOCKED auto-detours routes):", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    severities.forEach { level ->
                        FilterChip(
                            selected = severity == level,
                            onClick = { severity = level },
                            label = { Text(level, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = expectedEndDate,
                    onValueChange = { expectedEndDate = it },
                    label = { Text("Timeline / Expected Completion") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active on Campus Map", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }

                BlueprintPointerPicker(
                    mapConfig = mapConfig,
                    facilities = facilities,
                    selectedX = mapX,
                    selectedY = mapY,
                    pinColor = if (severity == "BLOCKED") AlertCoral else CampusGold,
                    label = "Tap blueprint to mark construction location",
                    onPickCoordinates = { x, y ->
                        mapX = x
                        mapY = y
                    }
                )
                if (err != null) {
                    Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isBlank() || description.isBlank()) {
                    err = "Title and advisory description are required."
                } else {
                    onSave(
                        ConstructionZoneEntity(
                            id = initial?.id ?: "con_${UUID.randomUUID().toString().take(8)}",
                            title = title.trim(),
                            description = description.trim(),
                            severity = severity,
                            mapX = mapX,
                            mapY = mapY,
                            expectedEndDate = expectedEndDate.trim().ifEmpty { "Ongoing" },
                            isActive = isActive
                        )
                    )
                }
            }) { Text("Save Zone") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
