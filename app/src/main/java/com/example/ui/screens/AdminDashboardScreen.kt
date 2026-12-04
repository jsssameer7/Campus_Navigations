package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CampusCategories
import com.example.data.local.DepartmentEntity
import com.example.data.local.FacilityEntity
import com.example.data.local.FaqEntity
import com.example.data.local.LocalUserEntity
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalPurple
import java.util.UUID

@Composable
fun AdminDashboardScreen(
    facilities: List<FacilityEntity>,
    departments: List<DepartmentEntity>,
    faqs: List<FaqEntity>,
    announcements: List<AnnouncementEntity>,
    users: List<LocalUserEntity>,
    onBack: () -> Unit,
    onSaveFacility: (FacilityEntity) -> Unit,
    onDeleteFacility: (String) -> Unit,
    onSaveDepartment: (DepartmentEntity) -> Unit,
    onDeleteDepartment: (String) -> Unit,
    onSaveFaq: (FaqEntity) -> Unit,
    onDeleteFaq: (String) -> Unit,
    onSaveAnnouncement: (AnnouncementEntity) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onToggleUserRole: (LocalUserEntity, String) -> Unit,
    onDeleteUser: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Facilities", "Departments", "FAQs", "Events", "Users")

    var editingFacility by remember { mutableStateOf<FacilityEntity?>(null) }
    var showFacilityEditor by remember { mutableStateOf(false) }

    var editingDepartment by remember { mutableStateOf<DepartmentEntity?>(null) }
    var showDepartmentEditor by remember { mutableStateOf(false) }

    var editingFaq by remember { mutableStateOf<FaqEntity?>(null) }
    var showFaqEditor by remember { mutableStateOf(false) }

    var editingAnnouncement by remember { mutableStateOf<AnnouncementEntity?>(null) }
    var showAnnouncementEditor by remember { mutableStateOf(false) }

    Scaffold(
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
                            Text("Role-Protected Campus CRUD Manager", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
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
            if (selectedTab < 4) {
                FloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            0 -> {
                                editingFacility = null
                                showFacilityEditor = true
                            }
                            1 -> {
                                editingDepartment = null
                                showDepartmentEditor = true
                            }
                            2 -> {
                                editingFaq = null
                                showFaqEditor = true
                            }
                            3 -> {
                                editingAnnouncement = null
                                showAnnouncementEditor = true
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
                1 -> items(departments, key = { it.id }) { dept ->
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
                2 -> items(faqs, key = { it.id }) { faq ->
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
                3 -> items(announcements, key = { it.id }) { ann ->
                    AdminCrudRowCard(
                        title = ann.title,
                        subtitle = "${ann.category} • ${ann.locationName}",
                        onEdit = {
                            editingAnnouncement = ann
                            showAnnouncementEditor = true
                        },
                        onDelete = { onDeleteAnnouncement(ann.id) }
                    )
                }
                else -> items(users, key = { it.email }) { user ->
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
                                Text("${user.email} • Role: ${user.role}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(
                                onClick = {
                                    val nextRole = if (user.role == "ADMIN") "STUDENT" else "ADMIN"
                                    onToggleUserRole(user, nextRole)
                                }
                            ) {
                                Text(if (user.role == "ADMIN") "Make Student" else "Make Admin", color = RoyalPurple)
                            }
                            IconButton(onClick = { onDeleteUser(user.email) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete user", tint = AlertCoral)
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
            onDismiss = { showFacilityEditor = false },
            onSave = {
                onSaveFacility(it)
                showFacilityEditor = false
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
            onDismiss = { showAnnouncementEditor = false },
            onSave = {
                onSaveAnnouncement(it)
                showAnnouncementEditor = false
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
    onDismiss: () -> Unit,
    onSave: (FacilityEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: CampusCategories.CLASSROOMS) }
    var building by remember { mutableStateOf(initial?.building ?: "") }
    var location by remember { mutableStateOf(initial?.locationLabel ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var hours by remember { mutableStateOf(initial?.operatingHours ?: "Sample: Mon–Sat 8:30 AM – 5:30 PM") }
    var mapXStr by remember { mutableStateOf((initial?.mapX ?: 0.35f).toString()) }
    var mapYStr by remember { mutableStateOf((initial?.mapY ?: 0.50f).toString()) }
    var latStr by remember { mutableStateOf(initial?.latitude?.toString() ?: "") }
    var lngStr by remember { mutableStateOf(initial?.longitude?.toString() ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Campus Facility" else "Edit Facility") },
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = mapXStr, onValueChange = { mapXStr = it }, label = { Text("Map X (0-1)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = mapYStr, onValueChange = { mapYStr = it }, label = { Text("Map Y (0-1)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = latStr, onValueChange = { latStr = it }, label = { Text("Latitude (opt)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = lngStr, onValueChange = { lngStr = it }, label = { Text("Longitude (opt)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                val x = mapXStr.toFloatOrNull()?.coerceIn(0.05f, 0.92f)
                val y = mapYStr.toFloatOrNull()?.coerceIn(0.04f, 0.94f)
                val lat = latStr.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                val lng = lngStr.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                if (name.isBlank() || building.isBlank() || description.isBlank() || x == null || y == null) {
                    err = "Please complete all required fields with valid blueprint X/Y coordinates."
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
                            mapX = x,
                            mapY = y,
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

@Composable
private fun AnnouncementEditorDialog(
    initial: AnnouncementEntity?,
    onDismiss: () -> Unit,
    onSave: (AnnouncementEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Campus Event") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var details by remember { mutableStateOf(initial?.details ?: "") }
    var location by remember { mutableStateOf(initial?.locationName ?: "Open Amphitheatre") }
    var time by remember { mutableStateOf(initial?.timeLabel ?: "10:00 AM – 12:00 PM") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Announcement / Event" else "Edit Announcement") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title*") }, singleLine = true)
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category*") }, singleLine = true)
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Short Summary*") }, maxLines = 2)
                OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Full Details*") }, maxLines = 3)
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, singleLine = true)
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time") }, singleLine = true)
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
                            category = category.trim().ifEmpty { "Campus Event" },
                            summary = summary.trim(),
                            details = details.trim().ifEmpty { summary.trim() },
                            dateLabel = initial?.dateLabel ?: "Upcoming",
                            timeLabel = time.trim(),
                            locationName = location.trim(),
                            facilityId = initial?.facilityId ?: "fac_amphitheatre",
                            isFeatured = initial?.isFeatured ?: false
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
