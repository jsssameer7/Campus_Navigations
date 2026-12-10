package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "facilities")
data class FacilityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val building: String,
    val locationLabel: String,
    val description: String,
    val operatingHours: String,
    val amenitiesCsv: String,
    val mapX: Float,
    val mapY: Float,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isPopular: Boolean = false,
    val isSampleData: Boolean = true
) {
    val amenities: List<String>
        get() = amenitiesCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    val hasGpsCoordinates: Boolean
        get() = latitude != null && longitude != null
}

@Entity(tableName = "departments")
data class DepartmentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val schoolBlock: String,
    val description: String,
    val coursesCsv: String,
    val facultyCsv: String,
    val buildingLocation: String,
    val contactInfo: String,
    val facilityId: String,
    val isSampleData: Boolean = true
) {
    val courses: List<String>
        get() = coursesCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    val facultyMembers: List<String>
        get() = facultyCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "faqs")
data class FaqEntity(
    @PrimaryKey val id: String,
    val category: String,
    val question: String,
    val answer: String,
    val keywords: String
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val details: String,
    val dateLabel: String,
    val timeLabel: String,
    val locationName: String,
    val facilityId: String,
    val isFeatured: Boolean = false,
    val posterPath: String? = null,
    val mapX: Float? = null,
    val mapY: Float? = null,
    val isRunningNow: Boolean = false,
    val createdAt: Long = 0L
)

@Entity(tableName = "construction_zones")
data class ConstructionZoneEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val severity: String = "CAUTION", // BLOCKED, CAUTION, DETOUR
    val mapX: Float,
    val mapY: Float,
    val expectedEndDate: String = "Ongoing",
    val isActive: Boolean = true
)

@Entity(tableName = "campus_map_config")
data class CampusMapConfigEntity(
    @PrimaryKey val id: String = "default",
    val customBlueprintPath: String? = null,
    val blueprintAspectRatio: Float = 1199f / 1312f,
    val mapTitle: String = "REVA University Campus Blueprint",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "campus_photos")
data class CampusPhotoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val caption: String,
    val facilityId: String,
    val placeName: String,
    val mapX: Float,
    val mapY: Float,
    val drawableName: String? = null,
    val imagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks", primaryKeys = ["facilityId", "userEmail"])
data class BookmarkEntity(
    val facilityId: String,
    val userEmail: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val query: String,
    val userEmail: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_users")
data class LocalUserEntity(
    @PrimaryKey val email: String,
    val fullName: String,
    val passwordHash: String,
    val role: String = "STUDENT", // STUDENT, VISITOR, ADMIN
    val languageCode: String = "en",
    val createdAt: Long = System.currentTimeMillis()
)
