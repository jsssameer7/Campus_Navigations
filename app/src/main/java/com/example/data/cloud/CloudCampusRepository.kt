package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CampusMapConfigEntity
import com.example.data.local.CampusPhotoEntity
import com.example.data.local.CampusSeedData
import com.example.data.local.ConstructionZoneEntity
import com.example.data.local.DepartmentEntity
import com.example.data.local.FacilityEntity
import com.example.data.local.FaqEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudCampusRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing cloud sync.")
        }
        return uid
    }

    // --- Real-Time Campus Catalog Streams (Filtered strictly by campusId == REVA001) ---

    fun observeFacilities(): Flow<List<CloudFacility>> = flow {
        requireUserId()
        emitAll(
            db.collection("facilities")
                .whereEqualTo("campusId", REVA_CAMPUS_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudFacility::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeDepartments(): Flow<List<CloudDepartment>> = flow {
        requireUserId()
        emitAll(
            db.collection("departments")
                .whereEqualTo("campusId", REVA_CAMPUS_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudDepartment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeFaqs(): Flow<List<CloudFaq>> = flow {
        requireUserId()
        emitAll(
            db.collection("faqs")
                .whereEqualTo("campusId", REVA_CAMPUS_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudFaq::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeAnnouncements(): Flow<List<CloudAnnouncement>> = flow {
        requireUserId()
        emitAll(
            db.collection("announcements")
                .whereEqualTo("campusId", REVA_CAMPUS_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeConstructionZones(): Flow<List<CloudConstructionZone>> = flow {
        requireUserId()
        emitAll(
            db.collection("construction_zones")
                .whereEqualTo("campusId", REVA_CAMPUS_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudConstructionZone::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeCampusPhotos(): Flow<List<CloudCampusPhoto>> = flow {
        requireUserId()
        emitAll(
            db.collection("campus_photos")
                .whereEqualTo("campusId", REVA_CAMPUS_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudCampusPhoto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeMapConfig(): Flow<CloudCampusMapConfig?> = flow {
        requireUserId()
        emitAll(
            db.collection("campus_map_config")
                .whereEqualTo("campusId", REVA_CAMPUS_ID)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudCampusMapConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .firstOrNull()
                }
        )
    }.flowOn(Dispatchers.Default)

    // --- User Profile, Admin Allowlist, Bookmarks & Search History ---

    fun observeUserProfile(userId: String): Flow<CloudUserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { doc ->
                    doc.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeIsAdminGrant(userId: String): Flow<Boolean> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        emitAll(
            db.collection("admins").document(userId)
                .snapshots()
                .map { doc -> doc.exists() }
        )
    }.flowOn(Dispatchers.Default)

    fun observeAdminEmailInvite(email: String, isEmailVerified: Boolean): Flow<Boolean> = flow {
        requireUserId()
        val emailKey = CloudMappers.normalizeEmailKey(email)
        if (!isEmailVerified || !CloudMappers.isValidEmailKey(emailKey)) {
            emit(false)
            return@flow
        }
        emitAll(
            db.collection("admin_invites").document(emailKey)
                .snapshots()
                .map { doc -> doc.exists() }
        )
    }.flowOn(Dispatchers.Default)

    fun observeAllUsersForAdmin(): Flow<List<CloudUserProfile>> = flow {
        requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeAdminGrantUidsForAdmin(): Flow<Set<String>> = flow {
        requireUserId()
        emitAll(
            db.collection("admins")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { it.id.takeIf(String::isNotBlank) }.toSet()
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeAdminInvitesForAdmin(): Flow<List<CloudAdminInvite>> = flow {
        requireUserId()
        emitAll(
            db.collection("admin_invites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudAdminInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.email }
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeBookmarks(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.facilityId.ifBlank { it.id } }
                        .filter { it.isNotBlank() }
                        .toSet()
                }
        )
    }.flowOn(Dispatchers.Default)

    fun observeSearchHistory(userId: String): Flow<List<String>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        emitAll(
            db.collection("users").document(userId).collection("search_history")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudSearchHistory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                        .map { it.query }
                        .distinct()
                        .take(15)
                }
        )
    }.flowOn(Dispatchers.Default)

    suspend fun ensureUserProfile(user: FirebaseUser, languageCode: String): Result<CloudUserProfile> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val email = (user.email ?: "").trim().ifBlank { "$uid@google.local" }.take(200)
            val emailKey = CloudMappers.normalizeEmailKey(email)
            val name = (user.displayName ?: email.substringBefore("@")).trim().ifBlank { "REVA User" }.take(100)
            val isBootAdmin = user.isEmailVerified && email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)
            val hasAdminGrant = runCatching {
                db.collection("admins").document(uid).get().await().exists()
            }.getOrDefault(false)
            val hasEmailInvite = if (user.isEmailVerified && CloudMappers.isValidEmailKey(emailKey)) {
                runCatching {
                    db.collection("admin_invites").document(emailKey).get().await().exists()
                }.getOrDefault(false)
            } else {
                false
            }
            val isEffectiveAdmin = isBootAdmin || hasAdminGrant || hasEmailInvite
            val resolvedRole = if (isEffectiveAdmin) "ADMIN" else "STUDENT"
            val safeLang = if (languageCode in listOf("en", "kn", "te", "hi")) languageCode else "en"

            if (isEffectiveAdmin && !hasAdminGrant) {
                runCatching {
                    db.collection("admins").document(uid).set(
                        mapOf(
                            "uid" to uid,
                            "email" to emailKey.ifBlank { email }.take(200),
                            "grantedBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "email" to email,
                    "fullName" to name,
                    "role" to resolvedRole,
                    "languageCode" to safeLang,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(
                    CloudUserProfile(
                        id = uid,
                        userId = uid,
                        email = email,
                        fullName = name,
                        role = resolvedRole,
                        languageCode = safeLang
                    )
                )
            } else {
                val existing = snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: CloudUserProfile(id = uid, userId = uid, email = email, fullName = name, role = resolvedRole, languageCode = safeLang)
                val targetRole = CloudMappers.resolveSessionRole(
                    profileRole = existing.role,
                    hasAdminGrant = hasAdminGrant,
                    hasEmailInvite = hasEmailInvite,
                    isBootAdmin = isBootAdmin
                )
                if (targetRole != existing.role || existing.fullName != name) {
                    val updates = if (isEffectiveAdmin && targetRole != existing.role) {
                        mapOf("fullName" to name, "role" to targetRole, "updatedAt" to FieldValue.serverTimestamp())
                    } else {
                        mapOf("fullName" to name, "updatedAt" to FieldValue.serverTimestamp())
                    }
                    docRef.update(updates).await()
                }
                Result.success(existing.copy(role = targetRole, fullName = name))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun claimEmailAdminInvite(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val path = "admins/$uid"
        return try {
            if (!user.isEmailVerified) return Result.success(Unit)
            val rawEmail = (user.email ?: "").trim()
            val emailKey = CloudMappers.normalizeEmailKey(rawEmail)
            if (!CloudMappers.isValidEmailKey(emailKey)) return Result.success(Unit)

            val inviteExists = db.collection("admin_invites").document(emailKey).get().await().exists()
            if (!inviteExists) return Result.success(Unit)

            val adminRef = db.collection("admins").document(uid)
            val userRef = db.collection("users").document(uid)
            val batch = db.batch()
            if (!adminRef.get().await().exists()) {
                batch.set(
                    adminRef,
                    mapOf(
                        "uid" to uid,
                        "email" to emailKey,
                        "grantedBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val userSnap = userRef.get().await()
            if (userSnap.exists() && userSnap.getString("role") != "ADMIN") {
                batch.update(
                    userRef,
                    mapOf(
                        "role" to "ADMIN",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserLanguage(userId: String, languageCode: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeLang = if (languageCode in listOf("en", "kn", "te", "hi")) languageCode else "en"
            db.collection("users").document(userId).update(
                mapOf(
                    "languageCode" to safeLang,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserRoleAsAdmin(targetUid: String, targetEmail: String, newRole: String): Result<Unit> {
        val cleanUid = CloudMappers.sanitizeId(targetUid)
        val normalizedEmail = CloudMappers.normalizeEmailKey(targetEmail)
        val path = "users/$cleanUid"
        return try {
            val adminUid = requireUserId()
            val safeRole = if (newRole in listOf("STUDENT", "VISITOR", "ADMIN")) newRole else "STUDENT"
            val batch = db.batch()

            // Update this user document and any duplicate user docs sharing the same Google email
            val targetUserRef = db.collection("users").document(cleanUid)
            if (targetUserRef.get().await().exists()) {
                batch.update(
                    targetUserRef,
                    mapOf(
                        "role" to safeRole,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val matchingDocs = if (CloudMappers.isValidEmailKey(normalizedEmail)) {
                runCatching {
                    db.collection("users").get().await().documents.filter { doc ->
                        doc.id != cleanUid &&
                            (doc.getString("email") ?: "").trim().equals(normalizedEmail, ignoreCase = true)
                    }
                }.getOrDefault(emptyList())
            } else {
                emptyList()
            }
            matchingDocs.forEach { doc ->
                batch.update(
                    doc.reference,
                    mapOf(
                        "role" to safeRole,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val affectedUids = (listOf(cleanUid) + matchingDocs.map { it.id }).distinct()
            if (safeRole == "ADMIN") {
                affectedUids.forEach { uid ->
                    batch.set(
                        db.collection("admins").document(uid),
                        mapOf(
                            "uid" to uid,
                            "email" to normalizedEmail.ifBlank { targetEmail }.take(200),
                            "grantedBy" to adminUid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (CloudMappers.isValidEmailKey(normalizedEmail)) {
                    batch.set(
                        db.collection("admin_invites").document(normalizedEmail),
                        mapOf(
                            "email" to normalizedEmail,
                            "grantedBy" to adminUid,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            } else {
                affectedUids.forEach { uid ->
                    batch.delete(db.collection("admins").document(uid))
                }
                if (CloudMappers.isValidEmailKey(normalizedEmail)) {
                    batch.delete(db.collection("admin_invites").document(normalizedEmail))
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun grantAdminByEmailAsAdmin(rawEmail: String): Result<String> {
        val normalizedEmail = CloudMappers.normalizeEmailKey(rawEmail)
        val path = "admin_invites/$normalizedEmail"
        if (!CloudMappers.isValidEmailKey(normalizedEmail)) {
            return Result.failure(IllegalArgumentException("Enter a valid Google email (e.g. friend@gmail.com)."))
        }
        return try {
            val adminUid = requireUserId()
            val allUsers = db.collection("users").get().await().documents
            val matchingDocs = allUsers.filter { doc ->
                (doc.getString("email") ?: "").trim().equals(normalizedEmail, ignoreCase = true)
            }

            val batch = db.batch()
            batch.set(
                db.collection("admin_invites").document(normalizedEmail),
                mapOf(
                    "email" to normalizedEmail,
                    "grantedBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            matchingDocs.forEach { doc ->
                batch.update(
                    doc.reference,
                    mapOf(
                        "role" to "ADMIN",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    db.collection("admins").document(doc.id),
                    mapOf(
                        "uid" to doc.id,
                        "email" to normalizedEmail,
                        "grantedBy" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()

            val message = if (matchingDocs.isNotEmpty()) {
                "Granted Admin access to $normalizedEmail (active immediately)"
            } else {
                "Admin access pre-approved for $normalizedEmail — unlocks automatically when they sign in with Google"
            }
            Result.success(message)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun revokeAdminInviteByEmailAsAdmin(rawEmail: String): Result<Unit> {
        val normalizedEmail = CloudMappers.normalizeEmailKey(rawEmail)
        val path = "admin_invites/$normalizedEmail"
        if (!CloudMappers.isValidEmailKey(normalizedEmail)) {
            return Result.failure(IllegalArgumentException("Invalid email address."))
        }
        return try {
            val adminUid = requireUserId()
            val matchingDocs = db.collection("users").get().await().documents.filter { doc ->
                doc.id != adminUid &&
                    (doc.getString("email") ?: "").trim().equals(normalizedEmail, ignoreCase = true)
            }
            val batch = db.batch()
            batch.delete(db.collection("admin_invites").document(normalizedEmail))
            matchingDocs.forEach { doc ->
                batch.update(
                    doc.reference,
                    mapOf(
                        "role" to "STUDENT",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.delete(db.collection("admins").document(doc.id))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUserAsAdmin(targetUid: String): Result<Unit> {
        val cleanUid = CloudMappers.sanitizeId(targetUid)
        val path = "users/$cleanUid"
        return try {
            requireUserId()
            db.collection("users").document(cleanUid).delete().await()
            runCatching { db.collection("admins").document(cleanUid).delete().await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Bookmarks & Search History Mutations ---

    suspend fun toggleBookmark(facilityId: String, currentlyBookmarked: Boolean): Result<Unit> {
        val safeId = CloudMappers.sanitizeId(facilityId)
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/bookmarks/$safeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("bookmarks").document(safeId)
            if (currentlyBookmarked) {
                docRef.delete().await()
            } else {
                docRef.set(
                    mapOf(
                        "facilityId" to safeId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun recordSearch(query: String): Result<Unit> {
        val cleaned = query.trim().take(120)
        if (cleaned.length < 2) return Result.success(Unit)
        val docId = "q_${System.currentTimeMillis()}"
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/search_history/$docId"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid).collection("search_history").document(docId)
                .set(
                    mapOf(
                        "query" to cleaned,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearSearchHistory(): Result<Unit> {
        val path = "users/${auth.currentUser?.uid ?: "unauth"}/search_history"
        return try {
            val uid = requireUserId()
            val docs = db.collection("users").document(uid).collection("search_history").get().await()
            if (!docs.isEmpty) {
                val batch = db.batch()
                docs.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Admin Cloud Sync Mutations (Propagated to ALL connected devices) ---

    suspend fun upsertFacility(facility: FacilityEntity, deleted: Boolean = false): Result<Unit> {
        val docId = CloudMappers.sanitizeId(facility.id)
        val path = "facilities/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("facilities").document(docId)
            val exists = ref.get().await().exists()
            val payload = CloudMappers.facilityWriteMap(facility, uid, isCreate = !exists, deleted = deleted)
            if (exists) ref.update(payload).await() else ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFacility(id: String, existingLocal: FacilityEntity?): Result<Unit> {
        val docId = CloudMappers.sanitizeId(id)
        val path = "facilities/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("facilities").document(docId)
            val isSeeded = CampusSeedData.facilities.any { it.id == docId }
            if (isSeeded && existingLocal != null) {
                val exists = ref.get().await().exists()
                val payload = CloudMappers.facilityWriteMap(existingLocal, uid, isCreate = !exists, deleted = true)
                if (exists) ref.update(payload).await() else ref.set(payload).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertDepartment(department: DepartmentEntity, deleted: Boolean = false): Result<Unit> {
        val docId = CloudMappers.sanitizeId(department.id)
        val path = "departments/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("departments").document(docId)
            val exists = ref.get().await().exists()
            val payload = CloudMappers.departmentWriteMap(department, uid, isCreate = !exists, deleted = deleted)
            if (exists) ref.update(payload).await() else ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDepartment(id: String, existingLocal: DepartmentEntity?): Result<Unit> {
        val docId = CloudMappers.sanitizeId(id)
        val path = "departments/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("departments").document(docId)
            val isSeeded = CampusSeedData.departments.any { it.id == docId }
            if (isSeeded && existingLocal != null) {
                val exists = ref.get().await().exists()
                val payload = CloudMappers.departmentWriteMap(existingLocal, uid, isCreate = !exists, deleted = true)
                if (exists) ref.update(payload).await() else ref.set(payload).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertFaq(faq: FaqEntity, deleted: Boolean = false): Result<Unit> {
        val docId = CloudMappers.sanitizeId(faq.id)
        val path = "faqs/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("faqs").document(docId)
            val exists = ref.get().await().exists()
            val payload = CloudMappers.faqWriteMap(faq, uid, isCreate = !exists, deleted = deleted)
            if (exists) ref.update(payload).await() else ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFaq(id: String, existingLocal: FaqEntity?): Result<Unit> {
        val docId = CloudMappers.sanitizeId(id)
        val path = "faqs/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("faqs").document(docId)
            val isSeeded = CampusSeedData.faqs.any { it.id == docId }
            if (isSeeded && existingLocal != null) {
                val exists = ref.get().await().exists()
                val payload = CloudMappers.faqWriteMap(existingLocal, uid, isCreate = !exists, deleted = true)
                if (exists) ref.update(payload).await() else ref.set(payload).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertAnnouncement(
        announcement: AnnouncementEntity,
        posterBase64: String?,
        deleted: Boolean = false
    ): Result<Unit> {
        val docId = CloudMappers.sanitizeId(announcement.id)
        val path = "announcements/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("announcements").document(docId)
            val exists = ref.get().await().exists()
            val payload = CloudMappers.announcementWriteMap(announcement, posterBase64, uid, isCreate = !exists, deleted = deleted)
            if (exists) ref.update(payload).await() else ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(id: String, existingLocal: AnnouncementEntity?): Result<Unit> {
        val docId = CloudMappers.sanitizeId(id)
        val path = "announcements/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("announcements").document(docId)
            val isSeeded = CampusSeedData.announcements.any { it.id == docId }
            if (isSeeded && existingLocal != null) {
                val exists = ref.get().await().exists()
                val payload = CloudMappers.announcementWriteMap(existingLocal, null, uid, isCreate = !exists, deleted = true)
                if (exists) ref.update(payload).await() else ref.set(payload).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertConstructionZone(zone: ConstructionZoneEntity, deleted: Boolean = false): Result<Unit> {
        val docId = CloudMappers.sanitizeId(zone.id)
        val path = "construction_zones/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("construction_zones").document(docId)
            val exists = ref.get().await().exists()
            val payload = CloudMappers.constructionWriteMap(zone, uid, isCreate = !exists, deleted = deleted)
            if (exists) ref.update(payload).await() else ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteConstructionZone(id: String, existingLocal: ConstructionZoneEntity?): Result<Unit> {
        val docId = CloudMappers.sanitizeId(id)
        val path = "construction_zones/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("construction_zones").document(docId)
            val isSeeded = CampusSeedData.constructionZones.any { it.id == docId }
            if (isSeeded && existingLocal != null) {
                val exists = ref.get().await().exists()
                val payload = CloudMappers.constructionWriteMap(existingLocal, uid, isCreate = !exists, deleted = true)
                if (exists) ref.update(payload).await() else ref.set(payload).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertCampusPhoto(
        photo: CampusPhotoEntity,
        imageBase64: String?,
        deleted: Boolean = false
    ): Result<Unit> {
        val docId = CloudMappers.sanitizeId(photo.id)
        val path = "campus_photos/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("campus_photos").document(docId)
            val exists = ref.get().await().exists()
            val payload = CloudMappers.campusPhotoWriteMap(photo, imageBase64, uid, isCreate = !exists, deleted = deleted)
            if (exists) ref.update(payload).await() else ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCampusPhoto(id: String, existingLocal: CampusPhotoEntity?): Result<Unit> {
        val docId = CloudMappers.sanitizeId(id)
        val path = "campus_photos/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("campus_photos").document(docId)
            val isSeeded = CampusSeedData.campusPhotos.any { it.id == docId }
            if (isSeeded && existingLocal != null) {
                val exists = ref.get().await().exists()
                val payload = CloudMappers.campusPhotoWriteMap(existingLocal, null, uid, isCreate = !exists, deleted = true)
                if (exists) ref.update(payload).await() else ref.set(payload).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertMapConfig(config: CampusMapConfigEntity, blueprintBase64: String?): Result<Unit> {
        val path = "campus_map_config/default"
        return try {
            val uid = requireUserId()
            val ref = db.collection("campus_map_config").document("default")
            val exists = ref.get().await().exists()
            val payload = CloudMappers.mapConfigWriteMap(config, blueprintBase64, uid, isCreate = !exists)
            if (exists) ref.update(payload).await() else ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncBaselineCampusIfEmpty(): Result<Int> {
        return try {
            val uid = requireUserId()
            var pushedCount = 0

            val existingFac = db.collection("facilities").whereEqualTo("campusId", REVA_CAMPUS_ID).get().await()
            if (existingFac.isEmpty) {
                val batch = db.batch()
                CampusSeedData.facilities.forEach { fac ->
                    val ref = db.collection("facilities").document(CloudMappers.sanitizeId(fac.id))
                    batch.set(ref, CloudMappers.facilityWriteMap(fac, uid, isCreate = true))
                    pushedCount++
                }
                batch.commit().await()
            }

            val existingDepts = db.collection("departments").whereEqualTo("campusId", REVA_CAMPUS_ID).get().await()
            if (existingDepts.isEmpty) {
                val batch = db.batch()
                CampusSeedData.departments.forEach { dept ->
                    val ref = db.collection("departments").document(CloudMappers.sanitizeId(dept.id))
                    batch.set(ref, CloudMappers.departmentWriteMap(dept, uid, isCreate = true))
                    pushedCount++
                }
                batch.commit().await()
            }

            val existingFaqs = db.collection("faqs").whereEqualTo("campusId", REVA_CAMPUS_ID).get().await()
            if (existingFaqs.isEmpty) {
                val batch = db.batch()
                CampusSeedData.faqs.forEach { faq ->
                    val ref = db.collection("faqs").document(CloudMappers.sanitizeId(faq.id))
                    batch.set(ref, CloudMappers.faqWriteMap(faq, uid, isCreate = true))
                    pushedCount++
                }
                batch.commit().await()
            }

            val existingAnns = db.collection("announcements").whereEqualTo("campusId", REVA_CAMPUS_ID).get().await()
            if (existingAnns.isEmpty) {
                val batch = db.batch()
                CampusSeedData.announcements.forEach { ann ->
                    val ref = db.collection("announcements").document(CloudMappers.sanitizeId(ann.id))
                    batch.set(ref, CloudMappers.announcementWriteMap(ann, null, uid, isCreate = true))
                    pushedCount++
                }
                batch.commit().await()
            }

            val existingCons = db.collection("construction_zones").whereEqualTo("campusId", REVA_CAMPUS_ID).get().await()
            if (existingCons.isEmpty) {
                val batch = db.batch()
                CampusSeedData.constructionZones.forEach { zone ->
                    val ref = db.collection("construction_zones").document(CloudMappers.sanitizeId(zone.id))
                    batch.set(ref, CloudMappers.constructionWriteMap(zone, uid, isCreate = true))
                    pushedCount++
                }
                batch.commit().await()
            }

            val existingPhotos = db.collection("campus_photos").whereEqualTo("campusId", REVA_CAMPUS_ID).get().await()
            if (existingPhotos.isEmpty) {
                val batch = db.batch()
                CampusSeedData.campusPhotos.forEach { photo ->
                    val ref = db.collection("campus_photos").document(CloudMappers.sanitizeId(photo.id))
                    batch.set(ref, CloudMappers.campusPhotoWriteMap(photo, null, uid, isCreate = true))
                    pushedCount++
                }
                batch.commit().await()
            }

            val existingMap = db.collection("campus_map_config").whereEqualTo("campusId", REVA_CAMPUS_ID).get().await()
            if (existingMap.isEmpty) {
                val ref = db.collection("campus_map_config").document("default")
                ref.set(CloudMappers.mapConfigWriteMap(CampusMapConfigEntity(), null, uid, isCreate = true)).await()
                pushedCount++
            }

            Result.success(pushedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "campus_seed")
            Result.failure(e)
        }
    }
}
