package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.cloud.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.data.cloud.CloudAdminInvite
import com.example.data.cloud.CloudMappers
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CampusCategories
import com.example.data.local.CampusEventCategories
import com.example.data.local.CampusMapConfigEntity
import com.example.data.local.CampusPhotoEntity
import com.example.data.local.ConstructionZoneEntity
import com.example.data.local.DepartmentEntity
import com.example.data.local.FacilityEntity
import com.example.data.local.FaqEntity
import com.example.data.local.LocalUserEntity
import com.example.ui.components.CampusPhotoImage
import com.example.ui.components.EventPosterImage
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CampusGold
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.ParkGreen
import com.example.ui.theme.RoyalPurple
import java.io.File
import java.util.UUID

@Composable
fun AdminDashboardScreen(
    facilities: List<FacilityEntity>,
    departments: List<DepartmentEntity>,
    faqs: List<FaqEntity>,
    announcements: List<AnnouncementEntity>,
    constructionZones: List<ConstructionZoneEntity>,
    mapConfig: CampusMapConfigEntity,
    campusPhotos: List<CampusPhotoEntity>,
    users: List<LocalUserEntity>,
    adminGrantUids: Set<String> = emptySet(),
    adminInvites: List<CloudAdminInvite> = emptyList(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    initialTab: Int = 0,
    onBack: () -> Unit,
    onSaveFacility: (FacilityEntity) -> Unit,
    onUpdateFacilityNameAndPointer: (FacilityEntity, String, Float, Float) -> Unit,
    onDeleteFacility: (String) -> Unit,
    onSaveDepartment: (DepartmentEntity) -> Unit,
    onDeleteDepartment: (String) -> Unit,
    onSaveFaq: (FaqEntity) -> Unit,
    onDeleteFaq: (String) -> Unit,
    onSaveAnnouncementWithPoster: (AnnouncementEntity, Uri?) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onSaveConstruction: (ConstructionZoneEntity) -> Unit,
    onDeleteConstruction: (String) -> Unit,
    onSaveCampusPhoto: (CampusPhotoEntity, Uri?) -> Unit,
    onDeleteCampusPhoto: (String) -> Unit,
    onUpgradeCampusMap: (Uri?, String) -> Unit,
    onResetCampusMap: () -> Unit,
    onToggleUserRole: (LocalUserEntity, String) -> Unit,
    onGrantAdminByEmail: (String) -> Unit = {},
    onRevokeAdminInvite: (String) -> Unit = {},
    onDeleteUser: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 7)) }
    LaunchedEffect(initialTab) {
        selectedTab = initialTab.coerceIn(0, 7)
    }
    val tabs = listOf(
        "Facilities",
        "Constructions",
        "Events",
        "Campus Photos",
        "Map & Pointers",
        "Departments",
        "FAQs",
        "Users"
    )

    var editingFacility by remember { mutableStateOf<FacilityEntity?>(null) }
    var showFacilityEditor by remember { mutableStateOf(false) }

    var quickRenameFacility by remember { mutableStateOf<FacilityEntity?>(null) }

    var editingConstruction by remember { mutableStateOf<ConstructionZoneEntity?>(null) }
    var showConstructionEditor by remember { mutableStateOf(false) }

    var editingDepartment by remember { mutableStateOf<DepartmentEntity?>(null) }
    var showDepartmentEditor by remember { mutableStateOf(false) }

    var editingFaq by remember { mutableStateOf<FaqEntity?>(null) }
    var showFaqEditor by remember { mutableStateOf(false) }

    var editingAnnouncement by remember { mutableStateOf<AnnouncementEntity?>(null) }
    var showAnnouncementEditor by remember { mutableStateOf(false) }

    var editingCampusPhoto by remember { mutableStateOf<CampusPhotoEntity?>(null) }
    var showCampusPhotoEditor by remember { mutableStateOf(false) }

    val supportsFab = selectedTab in setOf(0, 1, 2, 3, 5, 6)

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Surface(
                color = NavyPrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Column {
                            Text("Admin Dashboard", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Campus CRUD, Constructions, Event Posters & Map Manager", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = NavyPrimary,
                        edgePadding = 12.dp
                    ) {
                        tabs.forEachIndexed { idx, title ->
                            Tab(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                text = { Text(title, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("admin_tab_$title")
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (supportsFab) {
                FloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            0 -> {
                                editingFacility = null
                                showFacilityEditor = true
                            }
                            1 -> {
                                editingConstruction = null
                                showConstructionEditor = true
                            }
                            2 -> {
                                editingAnnouncement = null
                                showAnnouncementEditor = true
                            }
                            3 -> {
                                editingCampusPhoto = null
                                showCampusPhotoEditor = true
                            }
                            5 -> {
                                editingDepartment = null
                                showDepartmentEditor = true
                            }
                            6 -> {
                                editingFaq = null
                                showFaqEditor = true
                            }
                        }
                    },
                    containerColor = RoyalPurple,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add new record")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                0 -> items(facilities, key = { it.id }) { fac ->
                    AdminCrudRowCard(
                        title = fac.name,
                        subtitle = "${fac.category} • ${fac.locationLabel}",
                        onEdit = {
                            editingFacility = fac
                            showFacilityEditor = true
                        },
                        onDelete = { onDeleteFacility(fac.id) }
                    )
                }

                1 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CampusGold.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Construction, contentDescription = null, tint = CampusGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Map construction alerts & detours. Zones marked BLOCKED automatically reroute walking paths.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    items(constructionZones, key = { it.id }) { zone ->
                        val severityColor = if (zone.severity == "BLOCKED") AlertCoral else CampusGold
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
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(shape = RoundedCornerShape(50), color = severityColor.copy(alpha = 0.16f)) {
                                            Text(
                                                text = zone.severity,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = severityColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = if (zone.isActive) "ACTIVE" else "INACTIVE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (zone.isActive) ParkGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(zone.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${zone.expectedEndDate} • Pin (${"%.2f".format(zone.mapX)}, ${"%.2f".format(zone.mapY)})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = {
                                    editingConstruction = zone
                                    showConstructionEditor = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit construction", tint = NavyPrimary)
                                }
                                IconButton(onClick = { onDeleteConstruction(zone.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete construction", tint = AlertCoral)
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = RoyalPurple.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Event Dashboard • ${announcements.size} Posts",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "New posts publish immediately to Home, Notice Board & Campus Map.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        editingAnnouncement = null
                                        showAnnouncementEditor = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("admin_add_event_btn")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Event", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    items(announcements, key = { it.id }) { ann ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EventPosterImage(
                                    posterPath = ann.posterPath,
                                    facilityId = ann.facilityId,
                                    category = ann.category,
                                    contentDescription = "Poster thumbnail for ${ann.title}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    if (ann.isRunningNow) {
                                        Text(
                                            text = "RUNNING NOW ON MAP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ParkGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${ann.category} • ${ann.locationName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = {
                                    editingAnnouncement = ann
                                    showAnnouncementEditor = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit event", tint = NavyPrimary)
                                }
                                IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete event", tint = AlertCoral)
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = RoyalPurple.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Campus Photos & Exact Place Tagging",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "Upload campus building photos, edit titles, and pin their exact location on the college map.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        editingCampusPhoto = null
                                        showCampusPhotoEditor = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("admin_upload_campus_photo_btn")
                                ) {
                                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Upload", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    items(campusPhotos, key = { it.id }) { photo ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CampusPhotoImage(
                                    drawableName = photo.drawableName,
                                    imagePath = photo.imagePath,
                                    contentDescription = photo.title,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = photo.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Tagged: ${photo.placeName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalPurple,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Pin (${"%.2f".format(photo.mapX)}, ${"%.2f".format(photo.mapY)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    editingCampusPhoto = photo
                                    showCampusPhotoEditor = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit campus photo", tint = NavyPrimary)
                                }
                                IconButton(onClick = { onDeleteCampusPhoto(photo.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete campus photo", tint = AlertCoral)
                                }
                            }
                        }
                    }
                }

                4 -> item {
                    AdminMapAndPointersColumnItems(
                        mapConfig = mapConfig,
                        facilities = facilities,
                        onUpgradeCampusMap = onUpgradeCampusMap,
                        onResetCampusMap = onResetCampusMap,
                        onRenameAndMoveFacility = { quickRenameFacility = it }
                    )
                }

                5 -> items(departments, key = { it.id }) { dept ->
                    AdminCrudRowCard(
                        title = dept.name,
                        subtitle = "${dept.schoolBlock} • ${dept.courses.size} courses",
                        onEdit = {
                            editingDepartment = dept
                            showDepartmentEditor = true
                        },
                        onDelete = { onDeleteDepartment(dept.id) }
                    )
                }

                6 -> items(faqs, key = { it.id }) { faq ->
                    AdminCrudRowCard(
                        title = faq.question,
                        subtitle = "${faq.category} • ${faq.answer}",
                        onEdit = {
                            editingFaq = faq
                            showFaqEditor = true
                        },
                        onDelete = { onDeleteFaq(faq.id) }
                    )
                }

                else -> {
                    item(key = "grant_admin_by_email_card") {
                        var inviteEmailInput by remember { mutableStateOf("") }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Grant Admin Access by Google Email",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Enter your friend's Gmail to promote them immediately or pre-approve them before they sign in.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = inviteEmailInput,
                                        onValueChange = { inviteEmailInput = it },
                                        placeholder = { Text("friend@gmail.com") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_grant_email_input")
                                    )
                                    Button(
                                        onClick = {
                                            val candidate = inviteEmailInput.trim()
                                            if (candidate.isNotEmpty()) {
                                                onGrantAdminByEmail(candidate)
                                                inviteEmailInput = ""
                                            }
                                        },
                                        modifier = Modifier.testTag("admin_grant_email_button")
                                    ) {
                                        Text("Grant")
                                    }
                                }
                                if (adminInvites.isNotEmpty()) {
                                    Text(
                                        text = "Approved Admin Emails (${adminInvites.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    adminInvites.forEach { invite ->
                                        val inviteEmail = invite.email.ifBlank { invite.id }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = inviteEmail,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (!inviteEmail.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)) {
                                                TextButton(onClick = { onRevokeAdminInvite(inviteEmail) }) {
                                                    Text("Revoke", color = AlertCoral)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(users, key = { it.passwordHash.ifBlank { it.email } }) { user ->
                        val normalizedEmail = CloudMappers.normalizeEmailKey(user.email)
                        val isBootAdminUser = normalizedEmail.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)
                        val hasCloudAdminGrant = isBootAdminUser ||
                            adminGrantUids.contains(user.passwordHash) ||
                            adminInvites.any { it.email.equals(normalizedEmail, ignoreCase = true) || it.id.equals(normalizedEmail, ignoreCase = true) }
                        val needsSyncRepair = user.role.equals("ADMIN", ignoreCase = true) && !hasCloudAdminGrant
                        val effectiveAdmin = hasCloudAdminGrant

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    val roleStatusLabel = when {
                                        effectiveAdmin -> "ADMIN (Cloud Active)"
                                        needsSyncRepair -> "ADMIN (Needs Sync)"
                                        else -> user.role
                                    }
                                    Text(
                                        "${user.email} • Role: $roleStatusLabel",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (needsSyncRepair) AlertCoral else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        val nextRole = if (effectiveAdmin) "STUDENT" else "ADMIN"
                                        onToggleUserRole(user, nextRole)
                                    }
                                ) {
                                    Text(
                                        text = when {
                                            effectiveAdmin -> "Make Student"
                                            needsSyncRepair -> "Sync Admin"
                                            else -> "Make Admin"
                                        },
                                        color = RoyalPurple
                                    )
                                }
                                IconButton(onClick = { onDeleteUser(user.email) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete user", tint = AlertCoral)
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showFacilityEditor) {
        FacilityEditorDialog(
            initial = editingFacility,
            mapConfig = mapConfig,
            facilities = facilities,
            onDismiss = { showFacilityEditor = false },
            onSave = {
                onSaveFacility(it)
                showFacilityEditor = false
            }
        )
    }
    if (quickRenameFacility != null) {
        QuickRenamePointerDialog(
            facility = quickRenameFacility!!,
            mapConfig = mapConfig,
            facilities = facilities,
            onDismiss = { quickRenameFacility = null },
            onSave = { newName, nx, ny ->
                onUpdateFacilityNameAndPointer(quickRenameFacility!!, newName, nx, ny)
                quickRenameFacility = null
            }
        )
    }
    if (showConstructionEditor) {
        ConstructionEditorDialog(
            initial = editingConstruction,
            mapConfig = mapConfig,
            facilities = facilities,
            onDismiss = { showConstructionEditor = false },
            onSave = {
                onSaveConstruction(it)
                showConstructionEditor = false
            }
        )
    }
    if (showDepartmentEditor) {
        DepartmentEditorDialog(
            initial = editingDepartment,
            onDismiss = { showDepartmentEditor = false },
            onSave = {
                onSaveDepartment(it)
                showDepartmentEditor = false
            }
        )
    }
    if (showFaqEditor) {
        FaqEditorDialog(
            initial = editingFaq,
            onDismiss = { showFaqEditor = false },
            onSave = {
                onSaveFaq(it)
                showFaqEditor = false
            }
        )
    }
    if (showAnnouncementEditor) {
        AnnouncementEditorDialog(
            initial = editingAnnouncement,
            mapConfig = mapConfig,
            facilities = facilities,
            onDismiss = { showAnnouncementEditor = false },
            onSave = { announcement, pickedUri ->
                onSaveAnnouncementWithPoster(announcement, pickedUri)
                showAnnouncementEditor = false
            }
        )
    }
    if (showCampusPhotoEditor) {
        CampusPhotoEditorDialog(
            initial = editingCampusPhoto,
            mapConfig = mapConfig,
            facilities = facilities,
            onDismiss = { showCampusPhotoEditor = false },
            onSave = { photo, pickedUri ->
                onSaveCampusPhoto(photo, pickedUri)
                showCampusPhotoEditor = false
            }
        )
    }
}

@Composable
private fun AdminCrudRowCard(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onEdit) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = NavyPrimary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = AlertCoral)
            }
        }
    }
}

@Composable
private fun FacilityEditorDialog(
    initial: FacilityEntity?,
    mapConfig: CampusMapConfigEntity,
    facilities: List<FacilityEntity>,
    onDismiss: () -> Unit,
    onSave: (FacilityEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: CampusCategories.CLASSROOMS) }
    var building by remember { mutableStateOf(initial?.building ?: "") }
    var location by remember { mutableStateOf(initial?.locationLabel ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var hours by remember { mutableStateOf(initial?.operatingHours ?: "Sample: Mon–Sat 8:30 AM – 5:30 PM") }
    var mapX by remember { mutableFloatStateOf(initial?.mapX ?: 0.35f) }
    var mapY by remember { mutableFloatStateOf(initial?.mapY ?: 0.50f) }
    var latStr by remember { mutableStateOf(initial?.latitude?.toString() ?: "") }
    var lngStr by remember { mutableStateOf(initial?.longitude?.toString() ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Campus Facility" else "Edit Facility & Pointer") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Facility Name*") }, singleLine = true)
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category*") }, singleLine = true)
                OutlinedTextField(value = building, onValueChange = { building = it }, label = { Text("Building*") }, singleLine = true)
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location Label*") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description*") }, maxLines = 3)
                OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Operating Hours") }, singleLine = true)

                BlueprintPointerPicker(
                    mapConfig = mapConfig,
                    facilities = facilities,
                    selectedX = mapX,
                    selectedY = mapY,
                    pinColor = RoyalPurple,
                    label = "Tap map to position location pointer",
                    onPickCoordinates = { nx, ny ->
                        mapX = nx
                        mapY = ny
                    }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = latStr, onValueChange = { latStr = it }, label = { Text("Latitude (opt)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = lngStr, onValueChange = { lngStr = it }, label = { Text("Longitude (opt)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                val lat = latStr.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                val lng = lngStr.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                if (name.isBlank() || building.isBlank() || description.isBlank()) {
                    err = "Please complete Name, Building, and Description."
                } else if ((latStr.isNotBlank() && lat == null) || (lngStr.isNotBlank() && lng == null)) {
                    err = "Enter valid numeric GPS coordinates or leave them blank."
                } else {
                    onSave(
                        FacilityEntity(
                            id = initial?.id ?: "fac_${UUID.randomUUID().toString().take(8)}",
                            name = name.trim(),
                            category = category.trim().ifEmpty { CampusCategories.CLASSROOMS },
                            building = building.trim(),
                            locationLabel = location.trim().ifEmpty { building.trim() },
                            description = description.trim(),
                            operatingHours = hours.trim(),
                            amenitiesCsv = initial?.amenitiesCsv ?: "Campus Wi-Fi|Accessible Entry",
                            mapX = mapX.coerceIn(0.03f, 0.97f),
                            mapY = mapY.coerceIn(0.03f, 0.97f),
                            latitude = lat,
                            longitude = lng,
                            isPopular = initial?.isPopular ?: false,
                            isSampleData = true
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun DepartmentEditorDialog(
    initial: DepartmentEntity?,
    onDismiss: () -> Unit,
    onSave: (DepartmentEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var block by remember { mutableStateOf(initial?.schoolBlock ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var courses by remember { mutableStateOf(initial?.coursesCsv ?: "B.Tech|M.Tech") }
    var location by remember { mutableStateOf(initial?.buildingLocation ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Department" else "Edit Department") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Department Name*") }, singleLine = true)
                OutlinedTextField(value = block, onValueChange = { block = it }, label = { Text("School / Block*") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description*") }, maxLines = 3)
                OutlinedTextField(value = courses, onValueChange = { courses = it }, label = { Text("Courses (separated by |)") }, maxLines = 2)
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Building Location*") }, singleLine = true)
                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isBlank() || block.isBlank() || description.isBlank()) {
                    err = "Name, block, and description are required."
                } else {
                    onSave(
                        DepartmentEntity(
                            id = initial?.id ?: "dept_${UUID.randomUUID().toString().take(8)}",
                            name = name.trim(),
                            schoolBlock = block.trim(),
                            description = description.trim(),
                            coursesCsv = courses.trim(),
                            facultyCsv = initial?.facultyCsv ?: "Department Office (Verify via reva.edu.in)",
                            buildingLocation = location.trim().ifEmpty { block.trim() },
                            contactInfo = initial?.contactInfo ?: "Verify official contact via reva.edu.in",
                            facilityId = initial?.facilityId ?: "fac_engineering",
                            isSampleData = true
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun FaqEditorDialog(
    initial: FaqEntity?,
    onDismiss: () -> Unit,
    onSave: (FaqEntity) -> Unit
) {
    var category by remember { mutableStateOf(initial?.category ?: "Admissions") }
    var question by remember { mutableStateOf(initial?.question ?: "") }
    var answer by remember { mutableStateOf(initial?.answer ?: "") }
    var keywords by remember { mutableStateOf(initial?.keywords ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add FAQ Entry" else "Edit FAQ") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category*") }, singleLine = true)
                OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Question*") }, maxLines = 2)
                OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("Grounded Answer*") }, maxLines = 4)
                OutlinedTextField(value = keywords, onValueChange = { keywords = it }, label = { Text("Search Keywords") }, singleLine = true)
                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                if (question.isBlank() || answer.isBlank()) {
                    err = "Question and answer are required."
                } else {
                    onSave(
                        FaqEntity(
                            id = initial?.id ?: "faq_${UUID.randomUUID().toString().take(8)}",
                            category = category.trim().ifEmpty { "General" },
                            question = question.trim(),
                            answer = answer.trim(),
                            keywords = keywords.trim()
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnnouncementEditorDialog(
    initial: AnnouncementEntity?,
    mapConfig: CampusMapConfigEntity,
    facilities: List<FacilityEntity>,
    onDismiss: () -> Unit,
    onSave: (AnnouncementEntity, Uri?) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: CampusEventCategories.CAMPUS_EVENTS) }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var details by remember { mutableStateOf(initial?.details ?: "") }
    var location by remember { mutableStateOf(initial?.locationName ?: "Open Amphitheatre") }
    var selectedFacilityId by remember { mutableStateOf(initial?.facilityId ?: "fac_amphitheatre") }
    var dateLabel by remember { mutableStateOf(initial?.dateLabel ?: "Today • Live") }
    var time by remember { mutableStateOf(initial?.timeLabel ?: "10:00 AM – 12:00 PM") }
    var isRunningNow by remember { mutableStateOf(initial?.isRunningNow ?: true) }
    var existingPosterPath by remember { mutableStateOf(initial?.posterPath) }
    var pickedPosterUri by remember { mutableStateOf<Uri?>(null) }

    val defaultFac = facilities.firstOrNull { it.id == selectedFacilityId }
    var mapX by remember { mutableFloatStateOf(initial?.mapX ?: defaultFac?.mapX ?: 0.362f) }
    var mapY by remember { mutableFloatStateOf(initial?.mapY ?: defaultFac?.mapY ?: 0.600f) }
    var facilityMenuExpanded by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    val posterPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedPosterUri = uri
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Post Event & Upload Poster" else "Edit Notice Board Event") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event / Notice Title*") }, singleLine = true)
                Text("Event Filter Category*", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CampusEventCategories.adminEventCategories.forEach { cat ->
                        FilterChip(
                            selected = category.equals(cat, ignoreCase = true),
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Short Summary*") }, maxLines = 2)
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Full Details") }, maxLines = 3)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dateLabel, onValueChange = { dateLabel = it }, label = { Text("Date") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time") }, modifier = Modifier.weight(1f), singleLine = true)
                }

                // Running Now Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Running Live on Campus", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Highlights on Notice Board & plots live marker on map", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = isRunningNow, onCheckedChange = { isRunningNow = it })
                }

                // Admin-Only Event Poster Upload
                Text("Event Poster (Admin Upload)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
                val existingFile = com.example.ui.components.rememberResolvedImageModel(existingPosterPath)
                if (pickedPosterUri != null || existingFile != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = pickedPosterUri ?: existingFile,
                            contentDescription = "Uploaded event poster preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        IconButton(
                            onClick = {
                                pickedPosterUri = null
                                existingPosterPath = null
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(50))
                                .size(28.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove poster", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        posterPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_upload_poster_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (pickedPosterUri != null || existingFile != null) "Replace Event Poster" else "Upload Event Poster Image")
                }

                // Venue Quick Selector + Blueprint Map Tap Picker
                Box {
                    OutlinedButton(
                        onClick = { facilityMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Venue Link: $location", maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = facilityMenuExpanded, onDismissRequest = { facilityMenuExpanded = false }) {
                        facilities.forEach { fac ->
                            DropdownMenuItem(
                                text = { Text(fac.name) },
                                onClick = {
                                    selectedFacilityId = fac.id
                                    location = fac.name
                                    mapX = fac.mapX
                                    mapY = fac.mapY
                                    facilityMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Venue Display Name") }, singleLine = true)

                BlueprintPointerPicker(
                    mapConfig = mapConfig,
                    facilities = facilities,
                    selectedX = mapX,
                    selectedY = mapY,
                    pinColor = ParkGreen,
                    label = "Tap map to pin exact event location",
                    onPickCoordinates = { nx, ny ->
                        mapX = nx
                        mapY = ny
                    }
                )

                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isBlank() || summary.isBlank()) {
                    err = "Title and summary are required."
                } else {
                    onSave(
                        AnnouncementEntity(
                            id = initial?.id ?: "ann_${UUID.randomUUID().toString().take(8)}",
                            title = title.trim(),
                            category = category.trim().ifEmpty { CampusEventCategories.CAMPUS_EVENTS },
                            summary = summary.trim(),
                            details = details.trim().ifEmpty { summary.trim() },
                            dateLabel = dateLabel.trim().ifEmpty { if (isRunningNow) "Today • Live" else "Upcoming" },
                            timeLabel = time.trim(),
                            locationName = location.trim().ifEmpty { "REVA Campus" },
                            facilityId = selectedFacilityId,
                            isFeatured = initial?.isFeatured ?: true,
                            posterPath = existingPosterPath,
                            mapX = mapX,
                            mapY = mapY,
                            isRunningNow = isRunningNow,
                            createdAt = initial?.createdAt?.takeIf { it > 0L } ?: System.currentTimeMillis()
                        ),
                        pickedPosterUri
                    )
                }
            }) { Text("Save Event") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CampusPhotoEditorDialog(
    initial: CampusPhotoEntity?,
    mapConfig: CampusMapConfigEntity,
    facilities: List<FacilityEntity>,
    onDismiss: () -> Unit,
    onSave: (CampusPhotoEntity, Uri?) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var caption by remember { mutableStateOf(initial?.caption ?: "") }
    val defaultFac = facilities.firstOrNull { it.id == initial?.facilityId } ?: facilities.firstOrNull()
    var selectedFacilityId by remember { mutableStateOf(initial?.facilityId ?: (defaultFac?.id ?: "fac_main_gate")) }
    var placeName by remember { mutableStateOf(initial?.placeName ?: (defaultFac?.name ?: "REVA University")) }
    var mapX by remember { mutableFloatStateOf(initial?.mapX ?: (defaultFac?.mapX ?: 0.35f)) }
    var mapY by remember { mutableFloatStateOf(initial?.mapY ?: (defaultFac?.mapY ?: 0.50f)) }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    var facilityMenuExpanded by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedImageUri = uri
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Upload & Tag Campus Photo" else "Edit Campus Photo & Pin") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                ) {
                    if (pickedImageUri != null) {
                        AsyncImage(
                            model = pickedImageUri,
                            contentDescription = "Selected campus photo preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (initial != null) {
                        CampusPhotoImage(
                            drawableName = initial.drawableName,
                            imagePath = initial.imagePath,
                            contentDescription = initial.title,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = RoyalPurple, modifier = Modifier.size(34.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Select Campus Photo", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pick_campus_photo_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (pickedImageUri != null || initial != null) "Replace Photo Image" else "Choose Photo Image")
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Photo Title*") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Description / Caption") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Box {
                    OutlinedButton(
                        onClick = { facilityMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Tag Place: $placeName",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = facilityMenuExpanded, onDismissRequest = { facilityMenuExpanded = false }) {
                        facilities.forEach { fac ->
                            DropdownMenuItem(
                                text = { Text(fac.name) },
                                onClick = {
                                    selectedFacilityId = fac.id
                                    placeName = fac.name
                                    mapX = fac.mapX
                                    mapY = fac.mapY
                                    facilityMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = placeName,
                    onValueChange = { placeName = it },
                    label = { Text("Tagged Place Name*") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                BlueprintPointerPicker(
                    mapConfig = mapConfig,
                    facilities = facilities,
                    selectedX = mapX,
                    selectedY = mapY,
                    pinColor = RoyalPurple,
                    label = "Tap blueprint to tag exact photo spot",
                    onPickCoordinates = { nx, ny ->
                        mapX = nx
                        mapY = ny
                    }
                )

                if (err != null) {
                    Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val hasMedia = pickedImageUri != null || initial?.drawableName != null || initial?.imagePath != null
                if (!hasMedia) {
                    err = "Please select a campus photo image."
                } else if (title.isBlank() || placeName.isBlank()) {
                    err = "Photo title and tagged place name are required."
                } else {
                    onSave(
                        CampusPhotoEntity(
                            id = initial?.id ?: "photo_${UUID.randomUUID().toString().take(8)}",
                            title = title.trim(),
                            caption = caption.trim().ifEmpty { placeName.trim() },
                            facilityId = selectedFacilityId,
                            placeName = placeName.trim(),
                            mapX = mapX,
                            mapY = mapY,
                            drawableName = if (pickedImageUri != null) null else initial?.drawableName,
                            imagePath = initial?.imagePath,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis()
                        ),
                        pickedImageUri
                    )
                }
            }) { Text("Save Photo") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

