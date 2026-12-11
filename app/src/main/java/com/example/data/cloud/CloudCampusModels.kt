package com.example.data.cloud

import androidx.annotation.Keep
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CampusMapConfigEntity
import com.example.data.local.CampusPhotoEntity
import com.example.data.local.ConstructionZoneEntity
import com.example.data.local.DepartmentEntity
import com.example.data.local.FacilityEntity
import com.example.data.local.FaqEntity
import com.example.data.local.LocalUserEntity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val REVA_CAMPUS_ID = "REVA001"
const val BOOTSTRAPPED_ADMIN_EMAIL = "jss.shameena@gmail.com"
const val DATA_BASE64_PREFIX = "base64:"

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val fullName: String = "",
    val role: String = "STUDENT",
    val languageCode: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toLocalUserEntity(): LocalUserEntity = LocalUserEntity(
        email = email.ifBlank { id },
        fullName = fullName.ifBlank { "REVA User" },
        passwordHash = id, // Stores UID reference for admin role listing
        role = role.ifBlank { "STUDENT" },
        languageCode = languageCode.ifBlank { "en" },
        createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}

@Keep
@IgnoreExtraProperties
data class CloudAdminGrant(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAdminInvite(
    @DocumentId val id: String = "",
    val email: String = "",
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudBookmark(
    @DocumentId val id: String = "",
    val facilityId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudSearchHistory(
    @DocumentId val id: String = "",
    val query: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudFacility(
    @DocumentId val id: String = "",
    val campusId: String = REVA_CAMPUS_ID,
    val name: String = "",
    val category: String = "",
    val building: String = "",
    val locationLabel: String = "",
    val description: String = "",
    val operatingHours: String = "",
    val amenitiesCsv: String = "",
    val mapX: Double = 0.5,
    val mapY: Double = 0.5,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val popular: Boolean = false,
    val sampleData: Boolean = true,
    val deleted: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toRoomEntity(): FacilityEntity = FacilityEntity(
        id = id,
        name = name,
        category = category,
        building = building,
        locationLabel = locationLabel,
        description = description,
        operatingHours = operatingHours,
        amenitiesCsv = amenitiesCsv,
        mapX = mapX.toFloat().coerceIn(0f, 1f),
        mapY = mapY.toFloat().coerceIn(0f, 1f),
        latitude = latitude,
        longitude = longitude,
        isPopular = popular,
        isSampleData = sampleData
    )
}

@Keep
@IgnoreExtraProperties
data class CloudDepartment(
    @DocumentId val id: String = "",
    val campusId: String = REVA_CAMPUS_ID,
    val name: String = "",
    val schoolBlock: String = "",
    val description: String = "",
    val coursesCsv: String = "",
    val facultyCsv: String = "",
    val buildingLocation: String = "",
    val contactInfo: String = "",
    val facilityId: String = "",
    val sampleData: Boolean = true,
    val deleted: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toRoomEntity(): DepartmentEntity = DepartmentEntity(
        id = id,
        name = name,
        schoolBlock = schoolBlock,
        description = description,
        coursesCsv = coursesCsv,
        facultyCsv = facultyCsv,
        buildingLocation = buildingLocation,
        contactInfo = contactInfo,
        facilityId = facilityId,
        isSampleData = sampleData
    )
}

@Keep
@IgnoreExtraProperties
data class CloudFaq(
    @DocumentId val id: String = "",
    val campusId: String = REVA_CAMPUS_ID,
    val category: String = "",
    val question: String = "",
    val answer: String = "",
    val keywords: String = "",
    val deleted: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toRoomEntity(): FaqEntity = FaqEntity(
        id = id,
        category = category,
        question = question,
        answer = answer,
        keywords = keywords
    )
}

@Keep
@IgnoreExtraProperties
data class CloudAnnouncement(
    @DocumentId val id: String = "",
    val campusId: String = REVA_CAMPUS_ID,
    val title: String = "",
    val category: String = "",
    val summary: String = "",
    val details: String = "",
    val dateLabel: String = "",
    val timeLabel: String = "",
    val locationName: String = "",
    val facilityId: String = "",
    val featured: Boolean = false,
    val runningNow: Boolean = false,
    val posterBase64: String? = null,
    val mapX: Double? = null,
    val mapY: Double? = null,
    val deleted: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toRoomEntity(): AnnouncementEntity = AnnouncementEntity(
        id = id,
        title = title,
        category = category,
        summary = summary,
        details = details,
        dateLabel = dateLabel,
        timeLabel = timeLabel,
        locationName = locationName,
        facilityId = facilityId,
        isFeatured = featured,
        posterPath = posterBase64?.takeIf { it.isNotBlank() }?.let { "$DATA_BASE64_PREFIX$it" },
        mapX = mapX?.toFloat()?.coerceIn(0f, 1f),
        mapY = mapY?.toFloat()?.coerceIn(0f, 1f),
        isRunningNow = runningNow,
        createdAt = updatedAt?.toDate()?.time ?: createdAt?.toDate()?.time ?: 0L
    )
}

@Keep
@IgnoreExtraProperties
data class CloudConstructionZone(
    @DocumentId val id: String = "",
    val campusId: String = REVA_CAMPUS_ID,
    val title: String = "",
    val description: String = "",
    val severity: String = "CAUTION",
    val mapX: Double = 0.5,
    val mapY: Double = 0.5,
    val expectedEndDate: String = "Ongoing",
    val active: Boolean = true,
    val deleted: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toRoomEntity(): ConstructionZoneEntity = ConstructionZoneEntity(
        id = id,
        title = title,
        description = description,
        severity = severity,
        mapX = mapX.toFloat().coerceIn(0f, 1f),
        mapY = mapY.toFloat().coerceIn(0f, 1f),
        expectedEndDate = expectedEndDate,
        isActive = active
    )
}

@Keep
@IgnoreExtraProperties
data class CloudCampusPhoto(
    @DocumentId val id: String = "",
    val campusId: String = REVA_CAMPUS_ID,
    val title: String = "",
    val caption: String = "",
    val facilityId: String = "",
    val placeName: String = "",
    val mapX: Double = 0.5,
    val mapY: Double = 0.5,
    val drawableName: String? = null,
    val imageBase64: String? = null,
    val deleted: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toRoomEntity(): CampusPhotoEntity = CampusPhotoEntity(
        id = id,
        title = title,
        caption = caption,
        facilityId = facilityId,
        placeName = placeName,
        mapX = mapX.toFloat().coerceIn(0f, 1f),
        mapY = mapY.toFloat().coerceIn(0f, 1f),
        drawableName = drawableName,
        imagePath = imageBase64?.takeIf { it.isNotBlank() }?.let { "$DATA_BASE64_PREFIX$it" },
        createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}

@Keep
@IgnoreExtraProperties
data class CloudCampusMapConfig(
    @DocumentId val id: String = "default",
    val campusId: String = REVA_CAMPUS_ID,
    val customBlueprintBase64: String? = null,
    val blueprintAspectRatio: Double = (1199.0 / 1312.0),
    val mapTitle: String = "REVA University Campus Blueprint",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toRoomEntity(): CampusMapConfigEntity = CampusMapConfigEntity(
        id = id.ifBlank { "default" },
        customBlueprintPath = customBlueprintBase64?.takeIf { it.isNotBlank() }?.let { "$DATA_BASE64_PREFIX$it" },
        blueprintAspectRatio = blueprintAspectRatio.toFloat().coerceIn(0.4f, 2.2f),
        mapTitle = mapTitle,
        updatedAt = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}

object CloudMappers {

    @Suppress("UNCHECKED_CAST")
    private fun cleanMap(raw: Map<String, Any?>): Map<String, Any> =
        raw.filterValues { it != null } as Map<String, Any>

    fun sanitizeId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { "doc_${System.currentTimeMillis()}" }
    }

    fun normalizeEmailKey(rawEmail: String): String =
        rawEmail.trim().lowercase().replace(Regex("\\s+"), "").take(200)

    fun isValidEmailKey(emailKey: String): Boolean =
        emailKey.length in 3..200 && emailKey.matches(Regex("^[^/\\s]+@[^/\\s]+\\.[^/\\s]+$"))

    fun resolveSessionRole(
        profileRole: String?,
        hasAdminGrant: Boolean,
        hasEmailInvite: Boolean,
        isBootAdmin: Boolean,
        fallbackRole: String = "STUDENT"
    ): String {
        if (isBootAdmin || hasAdminGrant || hasEmailInvite) {
            return "ADMIN"
        }
        val normalized = profileRole?.trim()?.uppercase().orEmpty()
        return when (normalized) {
            // Do not display ADMIN UI when neither admins/{uid} nor admin_invites/{email} nor boot admin is active,
            // because Firestore security rules gate admin writes on those authoritative grants.
            "VISITOR" -> "VISITOR"
            "STUDENT" -> "STUDENT"
            "ADMIN" -> "STUDENT"
            else -> if (fallbackRole == "VISITOR") "VISITOR" else "STUDENT"
        }
    }

    fun sanitizeBase64Field(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val cleaned = raw.removePrefix(DATA_BASE64_PREFIX).trim()
        if (cleaned.isEmpty() || cleaned.startsWith("/") || cleaned.startsWith("content://") || cleaned.startsWith("file://")) {
            return null
        }
        return cleaned.takeIf { it.length <= 450_000 }
    }

    fun facilityWriteMap(
        facility: FacilityEntity,
        updatedBy: String,
        isCreate: Boolean,
        deleted: Boolean = false
    ): Map<String, Any> {
        val base = mutableMapOf<String, Any?>(
            "name" to facility.name.trim().ifBlank { "Campus Location" }.take(120),
            "category" to facility.category.trim().ifBlank { "Academic" }.take(80),
            "building" to facility.building.trim().take(160),
            "locationLabel" to facility.locationLabel.trim().take(240),
            "description" to facility.description.trim().take(2000),
            "operatingHours" to facility.operatingHours.trim().take(240),
            "amenitiesCsv" to facility.amenitiesCsv.trim().take(1000),
            "mapX" to (facility.mapX.toDouble().takeIf { it.isFinite() } ?: 0.5).coerceIn(0.0, 1.0),
            "mapY" to (facility.mapY.toDouble().takeIf { it.isFinite() } ?: 0.5).coerceIn(0.0, 1.0),
            "latitude" to facility.latitude?.takeIf { it.isFinite() && it in -90.0..90.0 },
            "longitude" to facility.longitude?.takeIf { it.isFinite() && it in -180.0..180.0 },
            "popular" to facility.isPopular,
            "sampleData" to facility.isSampleData,
            "deleted" to deleted,
            "updatedBy" to updatedBy,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            base["campusId"] = REVA_CAMPUS_ID
            base["createdAt"] = FieldValue.serverTimestamp()
        }
        return cleanMap(base)
    }

    fun departmentWriteMap(
        department: DepartmentEntity,
        updatedBy: String,
        isCreate: Boolean,
        deleted: Boolean = false
    ): Map<String, Any> {
        val base = mutableMapOf<String, Any?>(
            "name" to department.name.trim().ifBlank { "Department" }.take(160),
            "schoolBlock" to department.schoolBlock.trim().take(160),
            "description" to department.description.trim().take(2000),
            "coursesCsv" to department.coursesCsv.trim().take(1500),
            "facultyCsv" to department.facultyCsv.trim().take(1500),
            "buildingLocation" to department.buildingLocation.trim().take(240),
            "contactInfo" to department.contactInfo.trim().take(300),
            "facilityId" to department.facilityId.trim().take(128),
            "sampleData" to department.isSampleData,
            "deleted" to deleted,
            "updatedBy" to updatedBy,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            base["campusId"] = REVA_CAMPUS_ID
            base["createdAt"] = FieldValue.serverTimestamp()
        }
        return cleanMap(base)
    }

    fun faqWriteMap(
        faq: FaqEntity,
        updatedBy: String,
        isCreate: Boolean,
        deleted: Boolean = false
    ): Map<String, Any> {
        val base = mutableMapOf<String, Any?>(
            "category" to faq.category.trim().ifBlank { "General" }.take(80),
            "question" to faq.question.trim().ifBlank { "Campus Question" }.take(400),
            "answer" to faq.answer.trim().ifBlank { "Contact Administration Block." }.take(3000),
            "keywords" to faq.keywords.trim().take(500),
            "deleted" to deleted,
            "updatedBy" to updatedBy,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            base["campusId"] = REVA_CAMPUS_ID
            base["createdAt"] = FieldValue.serverTimestamp()
        }
        return cleanMap(base)
    }

    fun announcementWriteMap(
        announcement: AnnouncementEntity,
        posterBase64: String?,
        updatedBy: String,
        isCreate: Boolean,
        deleted: Boolean = false
    ): Map<String, Any> {
        val cleanBase64 = sanitizeBase64Field(posterBase64)
        val base = mutableMapOf<String, Any?>(
            "title" to announcement.title.trim().ifBlank { "Campus Event" }.take(160),
            "category" to announcement.category.trim().ifBlank { "Campus Events" }.take(80),
            "summary" to announcement.summary.trim().take(600),
            "details" to announcement.details.trim().take(3000),
            "dateLabel" to announcement.dateLabel.trim().take(80),
            "timeLabel" to announcement.timeLabel.trim().take(80),
            "locationName" to announcement.locationName.trim().take(160),
            "facilityId" to announcement.facilityId.trim().take(128),
            "featured" to announcement.isFeatured,
            "runningNow" to announcement.isRunningNow,
            "posterBase64" to (cleanBase64 ?: if (!isCreate) FieldValue.delete() else null),
            "mapX" to announcement.mapX?.toDouble()?.takeIf { it.isFinite() }?.coerceIn(0.0, 1.0),
            "mapY" to announcement.mapY?.toDouble()?.takeIf { it.isFinite() }?.coerceIn(0.0, 1.0),
            "deleted" to deleted,
            "updatedBy" to updatedBy,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            base["campusId"] = REVA_CAMPUS_ID
            base["createdAt"] = FieldValue.serverTimestamp()
        }
        return cleanMap(base)
    }

    fun constructionWriteMap(
        zone: ConstructionZoneEntity,
        updatedBy: String,
        isCreate: Boolean,
        deleted: Boolean = false
    ): Map<String, Any> {
        val safeSeverity = when (zone.severity.uppercase()) {
            "BLOCKED", "CAUTION", "DETOUR" -> zone.severity.uppercase()
            else -> "CAUTION"
        }
        val base = mutableMapOf<String, Any?>(
            "title" to zone.title.trim().ifBlank { "Construction Zone" }.take(160),
            "description" to zone.description.trim().take(1500),
            "severity" to safeSeverity,
            "mapX" to (zone.mapX.toDouble().takeIf { it.isFinite() } ?: 0.5).coerceIn(0.0, 1.0),
            "mapY" to (zone.mapY.toDouble().takeIf { it.isFinite() } ?: 0.5).coerceIn(0.0, 1.0),
            "expectedEndDate" to zone.expectedEndDate.trim().ifBlank { "Ongoing" }.take(80),
            "active" to zone.isActive,
            "deleted" to deleted,
            "updatedBy" to updatedBy,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            base["campusId"] = REVA_CAMPUS_ID
            base["createdAt"] = FieldValue.serverTimestamp()
        }
        return cleanMap(base)
    }

    fun campusPhotoWriteMap(
        photo: CampusPhotoEntity,
        imageBase64: String?,
        updatedBy: String,
        isCreate: Boolean,
        deleted: Boolean = false
    ): Map<String, Any> {
        val cleanBase64 = sanitizeBase64Field(imageBase64)
        val base = mutableMapOf<String, Any?>(
            "title" to photo.title.trim().ifBlank { "Campus Photo" }.take(160),
            "caption" to photo.caption.trim().take(800),
            "facilityId" to photo.facilityId.trim().ifBlank { "fac_main_gate" }.take(128),
            "placeName" to photo.placeName.trim().ifBlank { "REVA Campus" }.take(160),
            "mapX" to (photo.mapX.toDouble().takeIf { it.isFinite() } ?: 0.5).coerceIn(0.0, 1.0),
            "mapY" to (photo.mapY.toDouble().takeIf { it.isFinite() } ?: 0.5).coerceIn(0.0, 1.0),
            "drawableName" to photo.drawableName?.takeIf { it.isNotBlank() }?.take(120),
            "imageBase64" to (cleanBase64 ?: if (!isCreate) FieldValue.delete() else null),
            "deleted" to deleted,
            "updatedBy" to updatedBy,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            base["campusId"] = REVA_CAMPUS_ID
            base["createdAt"] = FieldValue.serverTimestamp()
        }
        return cleanMap(base)
    }

    fun mapConfigWriteMap(
        config: CampusMapConfigEntity,
        blueprintBase64: String?,
        updatedBy: String,
        isCreate: Boolean
    ): Map<String, Any> {
        val cleanBase64 = sanitizeBase64Field(blueprintBase64)
        val base = mutableMapOf<String, Any?>(
            "customBlueprintBase64" to (cleanBase64 ?: if (!isCreate) FieldValue.delete() else null),
            "blueprintAspectRatio" to (config.blueprintAspectRatio.toDouble().takeIf { it.isFinite() } ?: (1199.0 / 1312.0)).coerceIn(0.4, 2.2),
            "mapTitle" to config.mapTitle.trim().ifBlank { "REVA University Campus Blueprint" }.take(160),
            "updatedBy" to updatedBy,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            base["campusId"] = REVA_CAMPUS_ID
            base["createdAt"] = FieldValue.serverTimestamp()
        }
        return cleanMap(base)
    }
}
