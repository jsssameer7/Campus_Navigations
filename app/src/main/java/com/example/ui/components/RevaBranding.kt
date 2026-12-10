package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Map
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
import androidx.compose.runtime.produceState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
fun rememberResolvedImageModel(path: String?): Any? {
    val context = LocalContext.current
    val fastModel = remember(path) {
        com.example.data.media.MediaStorageHelper.peekCachedImageModel(context, path)
    }
    val resolved by produceState<Any?>(initialValue = fastModel, key1 = path) {
        value = if (fastModel != null || path.isNullOrBlank()) {
            fastModel
        } else {
            withContext(Dispatchers.IO) {
                com.example.data.media.MediaStorageHelper.resolveImageModel(context, path)
            }
        }
    }
    return resolved
}

@Composable
fun CampusBlueprintImage(
    customPath: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: androidx.compose.ui.layout.ContentScale = androidx.compose.ui.layout.ContentScale.FillBounds
) {
    val imageModel = rememberResolvedImageModel(customPath)
    if (imageModel != null) {
        coil.compose.SubcomposeAsyncImage(
            model = imageModel,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            },
            error = {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.reva_campus_blueprint),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize()
                )
            }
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
    val imageModel = rememberResolvedImageModel(imagePath)
    val resId = remember(drawableName) { campusPhotoDrawableRes(drawableName) }
    when {
        imageModel != null -> coil.compose.SubcomposeAsyncImage(
            model = imageModel,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            },
            error = {
                if (resId != null) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = resId),
                        contentDescription = contentDescription,
                        contentScale = contentScale,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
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

fun fallbackVenueDrawableRes(facilityId: String?, category: String?): Int = when (facilityId) {
    "fac_amphitheatre" -> com.example.R.drawable.campus_photo_saugandhika
    "fac_library", "fac_reva_library_west" -> com.example.R.drawable.campus_photo_central_library
    "fac_reva_nest" -> com.example.R.drawable.campus_photo_eng_atrium
    "fac_engineering" -> com.example.R.drawable.campus_photo_aerial_sunset
    "fac_labs" -> com.example.R.drawable.campus_photo_eng_atrium
    "fac_cv_raman_block" -> com.example.R.drawable.campus_photo_cv_raman
    "fac_visvesvaraya_block" -> com.example.R.drawable.campus_photo_visvesvaraya
    "fac_vivekananda_block" -> com.example.R.drawable.campus_photo_vivekananda_day
    "fac_science_block" -> com.example.R.drawable.campus_photo_science_block
    "fac_management", "fac_commerce" -> com.example.R.drawable.campus_photo_business_school
    "fac_admin_office", "fac_brand_store", "fac_admin_garden" -> com.example.R.drawable.campus_photo_admin_block
    "fac_main_gate", "fac_parking" -> com.example.R.drawable.campus_photo_main_gate
    "fac_sports_ground", "fac_volleyball_court", "fac_basketball_court", "fac_playground" ->
        com.example.R.drawable.campus_photo_campus_aerial
    "fac_central_park" -> com.example.R.drawable.campus_photo_courtyard_panorama
    else -> when (category) {
        "Sports Event" -> com.example.R.drawable.campus_photo_campus_aerial
        "Hackathons" -> com.example.R.drawable.campus_photo_eng_atrium
        "Culture Programs" -> com.example.R.drawable.campus_photo_saugandhika
        "Brand Events" -> com.example.R.drawable.campus_photo_admin_block
        "College Events" -> com.example.R.drawable.campus_photo_central_library
        else -> com.example.R.drawable.campus_photo_courtyard_panorama
    }
}

@Composable
fun EventPosterImage(
    posterPath: String?,
    facilityId: String?,
    category: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: androidx.compose.ui.layout.ContentScale = androidx.compose.ui.layout.ContentScale.Crop
) {
    val imageModel = rememberResolvedImageModel(posterPath)
    val fallbackRes = remember(facilityId, category) {
        fallbackVenueDrawableRes(facilityId, category)
    }
    if (imageModel != null) {
        coil.compose.SubcomposeAsyncImage(
            model = imageModel,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            },
            error = {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = fallbackRes),
                    contentDescription = contentDescription,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    } else {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun InstagramCampusPostCard(
    event: com.example.data.local.AnnouncementEntity,
    isBookmarked: Boolean,
    navigateLabel: String,
    onOpenDetail: () -> Unit,
    onLocateOnMap: () -> Unit,
    onRouteHere: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasCustomPoster = remember(event.posterPath) {
        com.example.data.media.MediaStorageHelper.hasCustomImage(event.posterPath)
    }
    val headerIcon = remember(event.category) {
        when (event.category) {
            "Sports Event" -> Icons.Rounded.SportsSoccer
            "Culture Programs" -> Icons.Rounded.TheaterComedy
            "Hackathons" -> Icons.Rounded.Biotech
            "Brand Events" -> Icons.Rounded.ShoppingBag
            "College Events" -> Icons.Rounded.School
            else -> Icons.Rounded.Place
        }
    }

    androidx.compose.material3.Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenDetail() },
        shape = RoundedCornerShape(20.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = if (event.isRunningNow) 1.5.dp else 1.dp,
            color = if (event.isRunningNow) ParkGreen else MaterialTheme.colorScheme.outline
        ),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Instagram-style Post Header (Avatar Ring + Venue & Category + Status Pill)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    if (event.isRunningNow) listOf(ParkGreen, RoyalPurple, CampusGold)
                                    else listOf(NavyPrimary, RoyalPurple)
                                )
                            )
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = headerIcon,
                                contentDescription = null,
                                tint = RoyalPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.locationName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${event.category} • ${event.dateLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))
                if (event.isRunningNow) {
                    Surface(color = ParkGreen, shape = RoundedCornerShape(50)) {
                        Text(
                            text = "LIVE NOW",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = event.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Full-Width Edge-to-Edge Media Frame (Instagram Post Photo)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(272.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                EventPosterImage(
                    posterPath = event.posterPath,
                    facilityId = event.facilityId,
                    category = event.category,
                    contentDescription = "Event poster for ${event.title}",
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                if (!hasCustomPoster) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.56f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Venue View",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Instagram-Style Action Row (Map Pin, Details, Bookmark + Route Here CTA)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.IconButton(onClick = onLocateOnMap) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = "Pin event on map",
                            tint = RoyalPurple
                        )
                    }
                    androidx.compose.material3.IconButton(onClick = onOpenDetail) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "View event details",
                            tint = NavyPrimary
                        )
                    }
                    androidx.compose.material3.IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark venue",
                            tint = if (isBookmarked) RoyalPurple else NavyPrimary
                        )
                    }
                }

                androidx.compose.material3.Button(
                    onClick = onRouteHere,
                    shape = RoundedCornerShape(50),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Directions,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(navigateLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }

            // Instagram-style Caption + Time Metadata
            Column(
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = androidx.compose.ui.text.buildAnnotatedString {
                        withStyle(androidx.compose.ui.text.SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
                            append(event.title)
                        }
                        append("  ")
                        withStyle(androidx.compose.ui.text.SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                            append(event.summary)
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    text = "${event.timeLabel} • ${event.locationName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalPurple,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}



