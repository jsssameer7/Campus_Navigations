package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.i18n.AppLanguage
import com.example.data.local.CampusCategories
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.BlueprintBlue
import com.example.ui.theme.CampusGold
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.ParkGreen
import com.example.ui.theme.RoyalPurple
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Official REVA University emblem & full logo using the uploaded university branding assets.
 */
@Composable
fun RevaGeometricEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    primaryColor: Color = NavyPrimary,
    accentColor: Color = RoyalPurple
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.ic_reva_campus_fg),
            contentDescription = "REVA University logo",
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp)
        )
    }
}

@Composable
fun RevaUniversityLogo(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        tonalElevation = 2.dp,
        shadowElevation = 3.dp
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.reva_college_logo),
            contentDescription = "REVA University Official Logo",
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
        )
    }
}

/**
 * Subtle geometric architectural hex grid inspired by the TechGo welcome layout & REVA blueprint.
 */
@Composable
fun BlueprintHexAccentCanvas(
    modifier: Modifier = Modifier,
    lineColor: Color = NavyPrimary.copy(alpha = 0.10f),
    accentColor: Color = RoyalPurple.copy(alpha = 0.12f)
) {
    Canvas(modifier = modifier) {
        val hexRadius = 38.dp.toPx()
        val centers = listOf(
            Offset(size.width * 0.88f, size.height * 0.14f) to lineColor,
            Offset(size.width * 0.96f, size.height * 0.24f) to accentColor,
            Offset(size.width * 0.78f, size.height * 0.22f) to lineColor,
            Offset(size.width * 0.08f, size.height * 0.72f) to lineColor,
            Offset(size.width * 0.17f, size.height * 0.80f) to accentColor,
            Offset(size.width * 0.06f, size.height * 0.87f) to lineColor,
            Offset(size.width * 0.88f, size.height * 0.88f) to accentColor
        )
        centers.forEach { (center, color) ->
            val path = Path()
            for (i in 0 until 6) {
                val angle = (60.0 * i - 30.0) * PI / 180.0
                val px = center.x + (hexRadius * cos(angle)).toFloat()
                val py = center.y + (hexRadius * sin(angle)).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, color = color, style = Stroke(width = 1.6.dp.toPx()))
        }
    }
}

@Composable
fun RevaTopBrandBar(
    universityTitle: String,
    currentLanguage: AppLanguage,
    isAdmin: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var langMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RevaGeometricEmblem(size = 36.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = universityTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Campus Navigation",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isAdmin) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onOpenAdmin() }
                                .testTag("top_bar_admin_button"),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = "Admin Dashboard",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Admin",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }

                    Box {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { langMenuExpanded = true }
                                .testTag("top_bar_language_button"),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = "Select language",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = currentLanguage.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = langMenuExpanded,
                            onDismissRequest = { langMenuExpanded = false }
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${lang.nativeName} (${lang.shortLabel})",
                                            fontWeight = if (lang == currentLanguage) FontWeight.Bold else FontWeight.Normal,
                                            color = if (lang == currentLanguage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        langMenuExpanded = false
                                        onSelectLanguage(lang)
                                    }
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun SampleDataBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

fun categoryIcon(category: String): ImageVector = when (category) {
    CampusCategories.LIBRARY -> Icons.Rounded.LocalLibrary
    CampusCategories.LABORATORIES -> Icons.Rounded.Biotech
    CampusCategories.CLASSROOMS -> Icons.Rounded.Class
    CampusCategories.CAFETERIA -> Icons.Rounded.Restaurant
    CampusCategories.AUDITORIUM -> Icons.Rounded.TheaterComedy
    CampusCategories.ADMIN -> Icons.Rounded.AccountBalance
    CampusCategories.SPORTS -> Icons.Rounded.SportsSoccer
    CampusCategories.PARKING -> Icons.Rounded.LocalParking
    CampusCategories.HOSTELS -> Icons.Rounded.Bed
    CampusCategories.DEPARTMENTS -> Icons.Rounded.School
    CampusCategories.MEDICAL -> Icons.Rounded.LocalHospital
    CampusCategories.SHOPPING -> Icons.Rounded.ShoppingBag
    CampusCategories.GARDEN -> Icons.Rounded.Park
    else -> Icons.Rounded.Place
}

fun categoryColor(category: String): Color = when (category) {
    CampusCategories.LIBRARY -> RoyalPurple
    CampusCategories.LABORATORIES -> Color(0xFF4F46E5)
    CampusCategories.CLASSROOMS -> BlueprintBlue
    CampusCategories.CAFETERIA -> CampusGold
    CampusCategories.AUDITORIUM -> Color(0xFF9333EA)
    CampusCategories.ADMIN -> NavyPrimary
    CampusCategories.SPORTS -> ParkGreen
    CampusCategories.PARKING -> Color(0xFF0284C7)
    CampusCategories.HOSTELS -> Color(0xFF0F766E)
    CampusCategories.DEPARTMENTS -> NavyPrimary
    CampusCategories.MEDICAL -> AlertCoral
    CampusCategories.SHOPPING -> Color(0xFFD97706)
    CampusCategories.GARDEN -> ParkGreen
    else -> AlertCoral
}

@Composable
fun CategoryBadgePill(
    category: String,
    modifier: Modifier = Modifier
) {
    val tint = categoryColor(category)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(tint)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = category,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = tint
        )
    }
}

@Composable
fun CampusBlueprintImage(
    customPath: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: androidx.compose.ui.layout.ContentScale = androidx.compose.ui.layout.ContentScale.FillBounds
) {
    val file = remember(customPath) {
        customPath?.let { java.io.File(it) }?.takeIf { it.exists() }
    }
    if (file != null) {
        coil.compose.AsyncImage(
            model = file,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.reva_campus_blueprint),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

fun campusPhotoDrawableRes(drawableName: String?): Int? = when (drawableName) {
    "campus_photo_aerial_sunset" -> com.example.R.drawable.campus_photo_aerial_sunset
    "campus_photo_science_block" -> com.example.R.drawable.campus_photo_science_block
    "campus_photo_vivekananda_sunset" -> com.example.R.drawable.campus_photo_vivekananda_sunset
    "campus_photo_business_school" -> com.example.R.drawable.campus_photo_business_school
    "campus_photo_central_library" -> com.example.R.drawable.campus_photo_central_library
    "campus_photo_campus_aerial" -> com.example.R.drawable.campus_photo_campus_aerial
    "campus_photo_eng_atrium" -> com.example.R.drawable.campus_photo_eng_atrium
    "campus_photo_saugandhika" -> com.example.R.drawable.campus_photo_saugandhika
    "campus_photo_cv_raman" -> com.example.R.drawable.campus_photo_cv_raman
    "campus_photo_visvesvaraya" -> com.example.R.drawable.campus_photo_visvesvaraya
    "campus_photo_vivekananda_day" -> com.example.R.drawable.campus_photo_vivekananda_day
    "campus_photo_admin_block" -> com.example.R.drawable.campus_photo_admin_block
    "campus_photo_courtyard_panorama" -> com.example.R.drawable.campus_photo_courtyard_panorama
    "campus_photo_main_gate" -> com.example.R.drawable.campus_photo_main_gate
    else -> null
}

@Composable
fun CampusPhotoImage(
    drawableName: String?,
    imagePath: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: androidx.compose.ui.layout.ContentScale = androidx.compose.ui.layout.ContentScale.Crop
) {
    val file = remember(imagePath) {
        imagePath?.let { java.io.File(it) }?.takeIf { it.exists() }
    }
    val resId = remember(drawableName) { campusPhotoDrawableRes(drawableName) }
    when {
        file != null -> coil.compose.AsyncImage(
            model = file,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
        resId != null -> androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = resId),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
        else -> Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Place,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


