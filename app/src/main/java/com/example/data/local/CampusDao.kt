package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CampusDao {
    // Facilities
    @Query("SELECT * FROM facilities ORDER BY isPopular DESC, name ASC")
    fun observeFacilities(): Flow<List<FacilityEntity>>

    @Query("SELECT id FROM facilities")
    suspend fun getAllFacilityIds(): List<String>

    @Query("SELECT COUNT(*) FROM facilities")
    suspend fun getFacilityCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFacility(facility: FacilityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFacilities(facilities: List<FacilityEntity>)

    @Query("DELETE FROM facilities WHERE id = :id")
    suspend fun deleteFacility(id: String)

    // Departments
    @Query("SELECT * FROM departments ORDER BY name ASC")
    fun observeDepartments(): Flow<List<DepartmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDepartment(department: DepartmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDepartments(departments: List<DepartmentEntity>)

    @Query("DELETE FROM departments WHERE id = :id")
    suspend fun deleteDepartment(id: String)

    // FAQs
    @Query("SELECT * FROM faqs ORDER BY category ASC, question ASC")
    fun observeFaqs(): Flow<List<FaqEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFaq(faq: FaqEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFaqs(faqs: List<FaqEntity>)

    @Query("DELETE FROM faqs WHERE id = :id")
    suspend fun deleteFaq(id: String)

    // Announcements & Notice Board Events
    @Query("SELECT * FROM announcements ORDER BY createdAt DESC, isRunningNow DESC, isFeatured DESC, id DESC")
    fun observeAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT id FROM announcements")
    suspend fun getAllAnnouncementIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnouncement(announcement: AnnouncementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnouncements(announcements: List<AnnouncementEntity>)

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteAnnouncement(id: String)

    // Construction Zones
    @Query("SELECT * FROM construction_zones ORDER BY isActive DESC, title ASC")
    fun observeConstructionZones(): Flow<List<ConstructionZoneEntity>>

    @Query("SELECT COUNT(*) FROM construction_zones")
    suspend fun getConstructionCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConstructionZone(zone: ConstructionZoneEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConstructionZones(zones: List<ConstructionZoneEntity>)

    @Query("DELETE FROM construction_zones WHERE id = :id")
    suspend fun deleteConstructionZone(id: String)

    // Map Configuration (Upgraded Blueprint)
    @Query("SELECT * FROM campus_map_config WHERE id = 'default' LIMIT 1")
    fun observeMapConfig(): Flow<CampusMapConfigEntity?>

    @Query("SELECT * FROM campus_map_config WHERE id = 'default' LIMIT 1")
    suspend fun getMapConfig(): CampusMapConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMapConfig(config: CampusMapConfigEntity)

    // Campus Landmark Photos & Place Tags
    @Query("SELECT * FROM campus_photos ORDER BY createdAt DESC, title ASC")
    fun observeCampusPhotos(): Flow<List<CampusPhotoEntity>>

    @Query("SELECT id FROM campus_photos")
    suspend fun getAllCampusPhotoIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCampusPhoto(photo: CampusPhotoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCampusPhotos(photos: List<CampusPhotoEntity>)

    @Query("DELETE FROM campus_photos WHERE id = :id")
    suspend fun deleteCampusPhoto(id: String)

    // Bookmarks
    @Query("SELECT * FROM bookmarks WHERE userEmail = :userEmail ORDER BY createdAt DESC")
    fun observeBookmarks(userEmail: String): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE facilityId = :facilityId AND userEmail = :userEmail")
    suspend fun removeBookmark(facilityId: String, userEmail: String)

    // Search History
    @Query("SELECT * FROM search_history WHERE userEmail = :userEmail ORDER BY timestamp DESC LIMIT 12")
    fun observeSearchHistory(userEmail: String): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE userEmail = :userEmail")
    suspend fun clearSearchHistory(userEmail: String)

    // Local Users
    @Query("SELECT * FROM local_users ORDER BY createdAt DESC")
    fun observeUsers(): Flow<List<LocalUserEntity>>

    @Query("SELECT * FROM local_users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): LocalUserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: LocalUserEntity)

    @Update
    suspend fun updateUser(user: LocalUserEntity)

    @Query("DELETE FROM local_users WHERE email = :email")
    suspend fun deleteUser(email: String)
}
