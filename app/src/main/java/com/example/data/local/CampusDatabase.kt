package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FacilityEntity::class,
        DepartmentEntity::class,
        FaqEntity::class,
        AnnouncementEntity::class,
        ConstructionZoneEntity::class,
        CampusMapConfigEntity::class,
        CampusPhotoEntity::class,
        BookmarkEntity::class,
        SearchHistoryEntity::class,
        LocalUserEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class CampusDatabase : RoomDatabase() {
    abstract fun campusDao(): CampusDao

    companion object {
        @Volatile
        private var INSTANCE: CampusDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE facilities ADD COLUMN latitude REAL")
                db.execSQL("ALTER TABLE facilities ADD COLUMN longitude REAL")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE announcements ADD COLUMN posterPath TEXT")
                db.execSQL("ALTER TABLE announcements ADD COLUMN mapX REAL")
                db.execSQL("ALTER TABLE announcements ADD COLUMN mapY REAL")
                db.execSQL("ALTER TABLE announcements ADD COLUMN isRunningNow INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `construction_zones` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `severity` TEXT NOT NULL,
                        `mapX` REAL NOT NULL,
                        `mapY` REAL NOT NULL,
                        `expectedEndDate` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `campus_map_config` (
                        `id` TEXT NOT NULL,
                        `customBlueprintPath` TEXT,
                        `blueprintAspectRatio` REAL NOT NULL,
                        `mapTitle` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `campus_photos` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `caption` TEXT NOT NULL,
                        `facilityId` TEXT NOT NULL,
                        `placeName` TEXT NOT NULL,
                        `mapX` REAL NOT NULL,
                        `mapY` REAL NOT NULL,
                        `drawableName` TEXT,
                        `imagePath` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE announcements ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): CampusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CampusDatabase::class.java,
                    "reva_campus_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class CampusRepository(private val dao: CampusDao) {
    val facilities = dao.observeFacilities()
    val departments = dao.observeDepartments()
    val faqs = dao.observeFaqs()
    val announcements = dao.observeAnnouncements()
    val constructionZones = dao.observeConstructionZones()
    val mapConfig = dao.observeMapConfig()
    val campusPhotos = dao.observeCampusPhotos()
    val users = dao.observeUsers()

    fun observeBookmarks(userEmail: String) = dao.observeBookmarks(userEmail)
    fun observeSearchHistory(userEmail: String) = dao.observeSearchHistory(userEmail)

    suspend fun ensureSeeded() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val existingIds = dao.getAllFacilityIds().toSet()
        // Sync official blueprint landmarks while preserving custom user/admin additions or renames if needed
        val missingSeeds = CampusSeedData.facilities.filter { !existingIds.contains(it.id) }
        if (existingIds.isEmpty()) {
            dao.upsertFacilities(CampusSeedData.facilities)
            dao.upsertDepartments(CampusSeedData.departments)
            dao.upsertFaqs(CampusSeedData.faqs)
            dao.upsertAnnouncements(CampusSeedData.announcements)
            dao.upsertConstructionZones(CampusSeedData.constructionZones)
            dao.upsertMapConfig(CampusMapConfigEntity())
            dao.upsertCampusPhotos(CampusSeedData.campusPhotos)
            CampusSeedData.defaultUsers.forEach { dao.upsertUser(it) }
        } else {
            if (missingSeeds.isNotEmpty()) {
                dao.upsertFacilities(missingSeeds)
            }
            dao.deleteFacility("fac_sports_complex")
            val existingAnnIds = dao.getAllAnnouncementIds().toSet()
            val missingAnnouncements = CampusSeedData.announcements.filter { !existingAnnIds.contains(it.id) }
            if (missingAnnouncements.isNotEmpty()) {
                dao.upsertAnnouncements(missingAnnouncements)
            }
            val existingPhotoIds = dao.getAllCampusPhotoIds().toSet()
            val missingPhotos = CampusSeedData.campusPhotos.filter { !existingPhotoIds.contains(it.id) }
            if (missingPhotos.isNotEmpty()) {
                dao.upsertCampusPhotos(missingPhotos)
            }
            if (dao.getConstructionCount() == 0) {
                dao.upsertConstructionZones(CampusSeedData.constructionZones)
            }
            if (dao.getMapConfig() == null) {
                dao.upsertMapConfig(CampusMapConfigEntity())
            }
        }
    }

    suspend fun upsertFacility(facility: FacilityEntity) = dao.upsertFacility(facility)
    suspend fun deleteFacility(id: String) = dao.deleteFacility(id)

    suspend fun upsertDepartment(department: DepartmentEntity) = dao.upsertDepartment(department)
    suspend fun deleteDepartment(id: String) = dao.deleteDepartment(id)

    suspend fun upsertFaq(faq: FaqEntity) = dao.upsertFaq(faq)
    suspend fun deleteFaq(id: String) = dao.deleteFaq(id)

    suspend fun upsertAnnouncement(announcement: AnnouncementEntity) = dao.upsertAnnouncement(announcement)
    suspend fun deleteAnnouncement(id: String) = dao.deleteAnnouncement(id)

    suspend fun upsertConstructionZone(zone: ConstructionZoneEntity) = dao.upsertConstructionZone(zone)
    suspend fun deleteConstructionZone(id: String) = dao.deleteConstructionZone(id)

    suspend fun upsertMapConfig(config: CampusMapConfigEntity) = dao.upsertMapConfig(config)

    suspend fun upsertCampusPhoto(photo: CampusPhotoEntity) = dao.upsertCampusPhoto(photo)
    suspend fun deleteCampusPhoto(id: String) = dao.deleteCampusPhoto(id)

    suspend fun toggleBookmark(facilityId: String, userEmail: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.removeBookmark(facilityId, userEmail)
        } else {
            dao.addBookmark(BookmarkEntity(facilityId = facilityId, userEmail = userEmail))
        }
    }

    suspend fun recordSearch(query: String, userEmail: String) {
        val cleaned = query.trim()
        if (cleaned.length >= 2) {
            dao.insertSearchHistory(SearchHistoryEntity(query = cleaned, userEmail = userEmail))
        }
    }

    suspend fun clearSearchHistory(userEmail: String) = dao.clearSearchHistory(userEmail)

    suspend fun getUserByEmail(email: String) = dao.getUserByEmail(email.trim().lowercase())
    suspend fun upsertUser(user: LocalUserEntity) = dao.upsertUser(user)
    suspend fun updateUser(user: LocalUserEntity) = dao.updateUser(user)
    suspend fun deleteUser(email: String) = dao.deleteUser(email)
}
