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
        BookmarkEntity::class,
        SearchHistoryEntity::class,
        LocalUserEntity::class
    ],
    version = 2,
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

        fun getInstance(context: Context): CampusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CampusDatabase::class.java,
                    "reva_campus_db"
                )
                    .addMigrations(MIGRATION_1_2)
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
    val users = dao.observeUsers()

    fun observeBookmarks(userEmail: String) = dao.observeBookmarks(userEmail)
    fun observeSearchHistory(userEmail: String) = dao.observeSearchHistory(userEmail)

    suspend fun ensureSeeded() {
        val existingIds = dao.getAllFacilityIds().toSet()
        // Always sync official blueprint landmarks & updated map coordinates while keeping user-created facilities
        dao.upsertFacilities(CampusSeedData.facilities)
        dao.deleteFacility("fac_sports_complex")
        if (existingIds.isEmpty()) {
            dao.upsertDepartments(CampusSeedData.departments)
            dao.upsertFaqs(CampusSeedData.faqs)
            dao.upsertAnnouncements(CampusSeedData.announcements)
            CampusSeedData.defaultUsers.forEach { dao.upsertUser(it) }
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
