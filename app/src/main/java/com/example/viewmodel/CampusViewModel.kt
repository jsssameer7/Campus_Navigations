package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiFaqRepository
import com.example.data.ai.SampleCampusFaqAiRepository
import com.example.data.cloud.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.data.cloud.CloudAdminInvite
import com.example.data.cloud.CloudAnnouncement
import com.example.data.cloud.CloudCampusMapConfig
import com.example.data.cloud.CloudCampusPhoto
import com.example.data.cloud.CloudCampusRepository
import com.example.data.cloud.CloudConstructionZone
import com.example.data.cloud.CloudDepartment
import com.example.data.cloud.CloudFacility
import com.example.data.cloud.CloudFaq
import com.example.data.cloud.CloudMappers
import com.example.data.cloud.OperationType
import com.example.data.cloud.handleFirestoreError
import com.example.data.cloud.unwrapFirestoreMessage
import com.example.data.i18n.AppLanguage
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CampusCategories
import com.example.data.local.CampusDatabase
import com.example.data.local.CampusMapConfigEntity
import com.example.data.local.CampusPhotoEntity
import com.example.data.local.CampusRepository
import com.example.data.local.CampusSeedData
import com.example.data.local.ConstructionZoneEntity
import com.example.data.local.DepartmentEntity
import com.example.data.local.FacilityEntity
import com.example.data.local.FaqEntity
import com.example.data.local.LocalUserEntity
import com.example.data.local.SessionCookieStore
import com.example.data.location.CampusLocationTracker
import com.example.data.location.LiveLocationState
import com.example.data.media.MediaStorageHelper
import com.example.data.routing.CampusRouteEngine
import com.example.data.routing.ComputedCampusRoute
import com.example.data.routing.RoutePreference
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class AuthScreenMode {
    WELCOME,
    LOGIN,
    REGISTER
}

enum class MainTab {
    HOME,
    MAP,
    DISCOVER,
    FAQ,
    PROFILE
}

enum class MapViewMode {
    EXPLORE,
    ROUTES
}

data class ActiveSession(
    val email: String,
    val fullName: String,
    val role: String, // STUDENT, VISITOR, ADMIN
    val isGuest: Boolean,
    val uid: String = ""
) {
    val isAdmin: Boolean get() = role.equals("ADMIN", ignoreCase = true)
}

data class FaqChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val categoryTag: String? = null,
    val isSamplePlaceholder: Boolean = false
)

data class RouteSettings(
    val roadClosuresAlert: Boolean = true,
    val eventAlerts: Boolean = true,
    val campusAnnouncementsAlert: Boolean = true,
    val defaultPreference: RoutePreference = RoutePreference.QUICKEST
)

@OptIn(ExperimentalCoroutinesApi::class)
class CampusViewModel(
    application: Application,
    private val cloudRepository: CloudCampusRepository,
    private val currentUserId: String,
    private val currentUserEmail: String,
    private val currentUserDisplayName: String,
    private val isEmailVerified: Boolean,
    private val firebaseUser: FirebaseUser?
) : AndroidViewModel(application) {

    companion object {
        const val ORIGIN_LIVE_LOCATION = "__live_location__"
    }

    private val database = CampusDatabase.getInstance(application)
    private val repository = CampusRepository(database.campusDao())
    private val aiFaqRepository: AiFaqRepository = SampleCampusFaqAiRepository()
    private val locationTracker = CampusLocationTracker(application)
    private val cookieStore = SessionCookieStore(application)

    val requiresFirebaseAiNotice: Boolean = aiFaqRepository.requiresFirebaseNotice

    private val initialIsBootAdmin = isEmailVerified &&
        currentUserEmail.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)

    private val _session = MutableStateFlow<ActiveSession?>(
        ActiveSession(
            email = currentUserEmail.ifBlank { "$currentUserId@google.local" },
            fullName = currentUserDisplayName.ifBlank {
                currentUserEmail.substringBefore("@").ifBlank { "REVA Campus User" }
            },
            role = if (initialIsBootAdmin) "ADMIN" else "STUDENT",
            isGuest = false,
            uid = currentUserId
        )
    )
    val session: StateFlow<ActiveSession?> = _session.asStateFlow()

    private val _cloudSyncStatus = MutableStateFlow("Connecting to Google Cloud...")
    val cloudSyncStatus: StateFlow<String> = _cloudSyncStatus.asStateFlow()

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _selectedFacilityDetailId = MutableStateFlow<String?>(null)
    val selectedFacilityDetailId: StateFlow<String?> = _selectedFacilityDetailId.asStateFlow()

    private val _selectedDepartmentDetailId = MutableStateFlow<String?>(null)
    val selectedDepartmentDetailId: StateFlow<String?> = _selectedDepartmentDetailId.asStateFlow()

    private val _selectedAnnouncementDetail = MutableStateFlow<AnnouncementEntity?>(null)
    val selectedAnnouncementDetail: StateFlow<AnnouncementEntity?> = _selectedAnnouncementDetail.asStateFlow()

    private val _showAdminDashboard = MutableStateFlow(false)
    val showAdminDashboard: StateFlow<Boolean> = _showAdminDashboard.asStateFlow()

    private val _adminInitialTab = MutableStateFlow(0)
    val adminInitialTab: StateFlow<Int> = _adminInitialTab.asStateFlow()

    private val _discoverInitialTab = MutableStateFlow(0)
    val discoverInitialTab: StateFlow<Int> = _discoverInitialTab.asStateFlow()

    private val _discoverCategoryFilter = MutableStateFlow("All")
    val discoverCategoryFilter: StateFlow<String> = _discoverCategoryFilter.asStateFlow()

    private val _pendingDiscoverSearch = MutableStateFlow("")
    val pendingDiscoverSearch: StateFlow<String> = _pendingDiscoverSearch.asStateFlow()

    // Preferences & Localization
    private val _language = MutableStateFlow(cookieStore.loadLanguage())
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _darkMode = MutableStateFlow(cookieStore.loadDarkMode())
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    private val _routeSettings = MutableStateFlow(RouteSettings())
    val routeSettings: StateFlow<RouteSettings> = _routeSettings.asStateFlow()

    // Toast / Snackbar
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Cloud Snapshot States (null until first cloud emission; Room serves instant offline cache)
    private val _cloudFacilities = MutableStateFlow<List<CloudFacility>?>(null)
    private val _cloudDepartments = MutableStateFlow<List<CloudDepartment>?>(null)
    private val _cloudFaqs = MutableStateFlow<List<CloudFaq>?>(null)
    private val _cloudAnnouncements = MutableStateFlow<List<CloudAnnouncement>?>(null)
    private val _cloudConstructionZones = MutableStateFlow<List<CloudConstructionZone>?>(null)
    private val _cloudCampusPhotos = MutableStateFlow<List<CloudCampusPhoto>?>(null)
    private val _cloudMapConfig = MutableStateFlow<CloudCampusMapConfig?>(null)
    private val _hasLoadedMapConfigFromCloud = MutableStateFlow(false)
    private val _cloudBookmarks = MutableStateFlow<Set<String>?>(null)
    private val _cloudSearchHistory = MutableStateFlow<List<String>?>(null)
    private val _pendingAnnouncements = MutableStateFlow<Map<String, AnnouncementEntity>>(emptyMap())
    private val _deletedAnnouncementIds = MutableStateFlow<Set<String>>(emptySet())
    private val _pendingCampusPhotos = MutableStateFlow<Map<String, CampusPhotoEntity>>(emptyMap())
    private val _deletedCampusPhotoIds = MutableStateFlow<Set<String>>(emptySet())
    private val _pendingMapConfig = MutableStateFlow<CampusMapConfigEntity?>(null)

    val facilities: StateFlow<List<FacilityEntity>> = combine(
        repository.facilities,
        _cloudFacilities
    ) { local, cloud ->
        if (cloud == null) {
            local
        } else {
            val cloudMap = cloud.associateBy { it.id }
            val merged = linkedMapOf<String, FacilityEntity>()
            CampusSeedData.facilities.forEach { seed ->
                val override = cloudMap[seed.id]
                if (override == null) {
                    merged[seed.id] = seed
                } else if (!override.deleted) {
                    merged[seed.id] = override.toRoomEntity()
                }
            }
            cloud.forEach { c ->
                if (!c.deleted && c.id.isNotBlank()) {
                    merged[c.id] = c.toRoomEntity()
                }
            }
            merged.values.sortedWith(compareByDescending<FacilityEntity> { it.isPopular }.thenBy { it.name })
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val departments: StateFlow<List<DepartmentEntity>> = combine(
        repository.departments,
        _cloudDepartments
    ) { local, cloud ->
        if (cloud == null) {
            local
        } else {
            val cloudMap = cloud.associateBy { it.id }
            val merged = linkedMapOf<String, DepartmentEntity>()
            CampusSeedData.departments.forEach { seed ->
                val override = cloudMap[seed.id]
                if (override == null) {
                    merged[seed.id] = seed
                } else if (!override.deleted) {
                    merged[seed.id] = override.toRoomEntity()
                }
            }
            cloud.forEach { c ->
                if (!c.deleted && c.id.isNotBlank()) {
                    merged[c.id] = c.toRoomEntity()
                }
            }
            merged.values.sortedBy { it.name }
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val faqs: StateFlow<List<FaqEntity>> = combine(
        repository.faqs,
        _cloudFaqs
    ) { local, cloud ->
        if (cloud == null) {
            local
        } else {
            val cloudMap = cloud.associateBy { it.id }
            val merged = linkedMapOf<String, FaqEntity>()
            CampusSeedData.faqs.forEach { seed ->
                val override = cloudMap[seed.id]
                if (override == null) {
                    merged[seed.id] = seed
                } else if (!override.deleted) {
                    merged[seed.id] = override.toRoomEntity()
                }
            }
            cloud.forEach { c ->
                if (!c.deleted && c.id.isNotBlank()) {
                    merged[c.id] = c.toRoomEntity()
                }
            }
            merged.values.sortedWith(compareBy<FaqEntity> { it.category }.thenBy { it.question })
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = combine(
        repository.announcements,
        _cloudAnnouncements,
        _pendingAnnouncements,
        _deletedAnnouncementIds
    ) { local, cloud, pending, deletedIds ->
        val seedIds = CampusSeedData.announcements.map { it.id }.toSet()
        val localById = local.associateBy { it.id }
        val merged = linkedMapOf<String, AnnouncementEntity>()
        if (cloud == null) {
            local.forEach { if (!deletedIds.contains(it.id)) merged[it.id] = it }
        } else {
            val cloudMap = cloud.associateBy { it.id }
            CampusSeedData.announcements.forEach { seed ->
                val override = cloudMap[seed.id]
                if (override == null) {
                    if (!deletedIds.contains(seed.id)) merged[seed.id] = seed
                } else if (!override.deleted && !deletedIds.contains(seed.id)) {
                    val roomEntity = override.toRoomEntity()
                    val wasEdited = override.updatedAt != null && override.createdAt != null &&
                        override.updatedAt.toDate().time > override.createdAt.toDate().time + 2_000L
                    merged[seed.id] = if (wasEdited) roomEntity else roomEntity.copy(createdAt = 0L)
                }
            }
            cloud.forEach { c ->
                if (!c.deleted && c.id.isNotBlank() && !deletedIds.contains(c.id) && c.id !in seedIds) {
                    val roomEntity = c.toRoomEntity()
                    val localFallback = localById[c.id]
                    val resolvedPoster = if (roomEntity.posterPath == null && localFallback?.posterPath != null && !localFallback.posterPath.startsWith("base64:")) {
                        localFallback.posterPath
                    } else {
                        roomEntity.posterPath
                    }
                    val resolvedCreatedAt = if (roomEntity.createdAt > 0L) roomEntity.createdAt else (localFallback?.createdAt ?: 0L)
                    merged[c.id] = roomEntity.copy(
                        posterPath = resolvedPoster,
                        createdAt = resolvedCreatedAt
                    )
                }
            }
            local.forEach { loc ->
                if (loc.id !in seedIds && cloudMap[loc.id] == null && !deletedIds.contains(loc.id)) {
                    merged[loc.id] = loc
                }
            }
        }
        pending.forEach { (id, pendingAnn) ->
            if (!deletedIds.contains(id)) {
                merged[id] = pendingAnn
            }
        }
        merged.values.sortedWith(
            compareByDescending<AnnouncementEntity> { it.createdAt }
                .thenByDescending { it.isRunningNow }
                .thenByDescending { it.isFeatured }
                .thenByDescending { it.id }
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val constructionZones: StateFlow<List<ConstructionZoneEntity>> = combine(
        repository.constructionZones,
        _cloudConstructionZones
    ) { local, cloud ->
        if (cloud == null) {
            local
        } else {
            val cloudMap = cloud.associateBy { it.id }
            val merged = linkedMapOf<String, ConstructionZoneEntity>()
            CampusSeedData.constructionZones.forEach { seed ->
                val override = cloudMap[seed.id]
                if (override == null) {
                    merged[seed.id] = seed
                } else if (!override.deleted) {
                    merged[seed.id] = override.toRoomEntity()
                }
            }
            cloud.forEach { c ->
                if (!c.deleted && c.id.isNotBlank()) {
                    merged[c.id] = c.toRoomEntity()
                }
            }
            merged.values.sortedWith(compareByDescending<ConstructionZoneEntity> { it.isActive }.thenBy { it.title })
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mapConfig: StateFlow<CampusMapConfigEntity> = combine(
        repository.mapConfig,
        _cloudMapConfig,
        _hasLoadedMapConfigFromCloud,
        _pendingMapConfig
    ) { local, cloud, hasLoaded, pending ->
        when {
            pending != null -> pending
            hasLoaded -> {
                val cloudEntity = cloud?.toRoomEntity()
                when {
                    cloudEntity == null -> local ?: CampusMapConfigEntity()
                    cloudEntity.customBlueprintPath == null &&
                        local?.customBlueprintPath != null &&
                        !local.customBlueprintPath.startsWith("base64:") ->
                        cloudEntity.copy(
                            customBlueprintPath = local.customBlueprintPath,
                            blueprintAspectRatio = local.blueprintAspectRatio
                        )
                    else -> cloudEntity
                }
            }
            else -> local ?: CampusMapConfigEntity()
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CampusMapConfigEntity())

    val campusPhotos: StateFlow<List<CampusPhotoEntity>> = combine(
        repository.campusPhotos,
        _cloudCampusPhotos,
        _pendingCampusPhotos,
        _deletedCampusPhotoIds
    ) { local, cloud, pending, deletedIds ->
        val seedIds = CampusSeedData.campusPhotos.map { it.id }.toSet()
        val localById = local.associateBy { it.id }
        val merged = linkedMapOf<String, CampusPhotoEntity>()
        if (cloud == null) {
            local.forEach { if (!deletedIds.contains(it.id)) merged[it.id] = it }
        } else {
            val cloudMap = cloud.associateBy { it.id }
            CampusSeedData.campusPhotos.forEach { seed ->
                val override = cloudMap[seed.id]
                if (override == null) {
                    if (!deletedIds.contains(seed.id)) merged[seed.id] = seed
                } else if (!override.deleted && !deletedIds.contains(seed.id)) {
                    val roomEntity = override.toRoomEntity()
                    val localFallback = localById[seed.id]
                    val resolvedImage = roomEntity.imagePath ?: localFallback?.imagePath
                    merged[seed.id] = roomEntity.copy(imagePath = resolvedImage)
                }
            }
            cloud.forEach { c ->
                if (!c.deleted && c.id.isNotBlank() && !deletedIds.contains(c.id) && c.id !in seedIds) {
                    val roomEntity = c.toRoomEntity()
                    val localFallback = localById[c.id]
                    val resolvedImage = if (roomEntity.imagePath == null && localFallback?.imagePath != null) {
                        localFallback.imagePath
                    } else {
                        roomEntity.imagePath
                    }
                    val resolvedCreatedAt = if (roomEntity.createdAt > 0L) roomEntity.createdAt else (localFallback?.createdAt ?: 0L)
                    merged[c.id] = roomEntity.copy(
                        imagePath = resolvedImage,
                        createdAt = resolvedCreatedAt
                    )
                }
            }
            local.forEach { loc ->
                if (loc.id !in seedIds && cloudMap[loc.id] == null && !deletedIds.contains(loc.id)) {
                    merged[loc.id] = loc
                }
            }
        }
        pending.forEach { (id, pendingPhoto) ->
            if (!deletedIds.contains(id)) {
                merged[id] = pendingPhoto
            }
        }
        merged.values.sortedWith(compareByDescending<CampusPhotoEntity> { it.createdAt }.thenBy { it.title })
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val users: StateFlow<List<LocalUserEntity>> = _session
        .map { it?.isAdmin == true }
        .distinctUntilChanged()
        .flatMapLatest { isAdmin ->
            if (!isAdmin) {
                flowOf(emptyList())
            } else {
                cloudRepository.observeAllUsersForAdmin()
                    .map { list -> list.map { it.toLocalUserEntity() } }
                    .catch { e ->
                        if (e is CancellationException) throw e
                        handleFirestoreError(e, OperationType.LIST, "users")
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminGrantUids: StateFlow<Set<String>> = _session
        .map { it?.isAdmin == true }
        .distinctUntilChanged()
        .flatMapLatest { isAdmin ->
            if (!isAdmin) {
                flowOf(emptySet())
            } else {
                cloudRepository.observeAdminGrantUidsForAdmin()
                    .catch { e ->
                        if (e is CancellationException) throw e
                        handleFirestoreError(e, OperationType.LIST, "admins")
                        emit(emptySet())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val adminInvites: StateFlow<List<CloudAdminInvite>> = _session
        .map { it?.isAdmin == true }
        .distinctUntilChanged()
        .flatMapLatest { isAdmin ->
            if (!isAdmin) {
                flowOf(emptyList())
            } else {
                cloudRepository.observeAdminInvitesForAdmin()
                    .catch { e ->
                        if (e is CancellationException) throw e
                        handleFirestoreError(e, OperationType.LIST, "admin_invites")
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val liveLocation: StateFlow<LiveLocationState> = locationTracker.state

    val bookmarkedIds: StateFlow<Set<String>> = combine(
        repository.observeBookmarks(currentUserEmail.ifBlank { currentUserId }),
        _cloudBookmarks
    ) { local, cloud ->
        cloud ?: local.map { it.facilityId }.toSet()
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val searchHistory: StateFlow<List<String>> = combine(
        repository.observeSearchHistory(currentUserEmail.ifBlank { currentUserId }),
        _cloudSearchHistory
    ) { local, cloud ->
        (cloud.orEmpty() + local.map { it.query })
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(15)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Interactive Campus Map & Route Finder State
    private val _mapMode = MutableStateFlow(MapViewMode.EXPLORE)
    val mapMode: StateFlow<MapViewMode> = _mapMode.asStateFlow()

    private val _selectedMapFacilityId = MutableStateFlow<String?>("fac_engineering")
    val selectedMapFacilityId: StateFlow<String?> = _selectedMapFacilityId.asStateFlow()

    private val _selectedMapEventId = MutableStateFlow<String?>(null)
    val selectedMapEventId: StateFlow<String?> = _selectedMapEventId.asStateFlow()

    private val _selectedMapConstructionId = MutableStateFlow<String?>(null)
    val selectedMapConstructionId: StateFlow<String?> = _selectedMapConstructionId.asStateFlow()

    private val _selectedMapPhotoId = MutableStateFlow<String?>(null)
    val selectedMapPhotoId: StateFlow<String?> = _selectedMapPhotoId.asStateFlow()

    private val _routeOriginId = MutableStateFlow("fac_main_gate")
    val routeOriginId: StateFlow<String> = _routeOriginId.asStateFlow()

    private val _routeDestinationId = MutableStateFlow("fac_library")
    val routeDestinationId: StateFlow<String> = _routeDestinationId.asStateFlow()

    private val _customEventDestination = MutableStateFlow<FacilityEntity?>(null)

    private val _routePreference = MutableStateFlow(RoutePreference.QUICKEST)
    val routePreference: StateFlow<RoutePreference> = _routePreference.asStateFlow()

    private val _computedRoute = MutableStateFlow<ComputedCampusRoute?>(null)
    val computedRoute: StateFlow<ComputedCampusRoute?> = _computedRoute.asStateFlow()

    private val _isNavigatingActiveRoute = MutableStateFlow(false)
    val isNavigatingActiveRoute: StateFlow<Boolean> = _isNavigatingActiveRoute.asStateFlow()

    private val _activeStepIndex = MutableStateFlow(0)
    val activeStepIndex: StateFlow<Int> = _activeStepIndex.asStateFlow()

    // FAQ AI Chat State
    private val _faqMessages = MutableStateFlow(
        listOf(
            FaqChatMessage(
                text = "Welcome to the REVA University FAQ Assistant! Ask me about admissions, schools & departments, Central Library, campus timings, hostels, or student services.",
                isUser = false,
                categoryTag = "Welcome",
                isSamplePlaceholder = true
            )
        )
    )
    val faqMessages: StateFlow<List<FaqChatMessage>> = _faqMessages.asStateFlow()

    private val _isFaqThinking = MutableStateFlow(false)
    val isFaqThinking: StateFlow<Boolean> = _isFaqThinking.asStateFlow()

    private var routeComputeJob: Job? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
            bootstrapCloudUserAndBaseline()
        }
        startCloudSnapshotListeners()
        viewModelScope.launch(Dispatchers.Default) {
            facilities.collect { list ->
                locationTracker.updateFacilitiesReference(list)
                if (_mapMode.value == MapViewMode.ROUTES && _computedRoute.value == null && list.isNotEmpty()) {
                    recomputeRoute()
                }
            }
        }
        viewModelScope.launch(Dispatchers.Default) {
            locationTracker.state.collect { loc ->
                if (loc.isOnCampus && _routeOriginId.value == ORIGIN_LIVE_LOCATION && _mapMode.value == MapViewMode.ROUTES) {
                    recomputeRoute()
                }
            }
        }
    }

    private suspend fun bootstrapCloudUserAndBaseline() {
        val user = firebaseUser ?: return
        val profileResult = cloudRepository.ensureUserProfile(user, _language.value.code)
        profileResult.onSuccess { profile ->
            val resolvedSession = ActiveSession(
                email = profile.email.ifBlank { currentUserEmail },
                fullName = profile.fullName.ifBlank { currentUserDisplayName },
                role = profile.role,
                isGuest = false,
                uid = currentUserId
            )
            _session.value = resolvedSession
            cookieStore.saveSessionCookie(resolvedSession)
            val profileLang = AppLanguage.fromCode(profile.languageCode)
            if (profileLang != _language.value) {
                _language.value = profileLang
                cookieStore.saveLanguage(profileLang)
            }
            if (resolvedSession.isAdmin) {
                cloudRepository.syncBaselineCampusIfEmpty()
            }
            _cloudSyncStatus.value = "Live Google Cloud Sync Active"
        }.onFailure { err ->
            _cloudSyncStatus.value = "Cloud sync warning: ${unwrapFirestoreMessage(err)}"
        }
    }

    private fun startCloudSnapshotListeners() {
        viewModelScope.launch(Dispatchers.Default) {
            val profileFlow = cloudRepository.observeUserProfile(currentUserId)
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.GET, "users/$currentUserId")
                    emit(null)
                }
            val adminGrantFlow = cloudRepository.observeIsAdminGrant(currentUserId)
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.GET, "admins/$currentUserId")
                    emit(false)
                }
            val emailInviteFlow = cloudRepository.observeAdminEmailInvite(currentUserEmail, isEmailVerified)
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.GET, "admin_invites/$currentUserEmail")
                    emit(false)
                }

            combine(profileFlow, adminGrantFlow, emailInviteFlow) { profile, hasAdminGrant, hasEmailInvite ->
                Triple(profile, hasAdminGrant, hasEmailInvite)
            }.collect { (profile, hasAdminGrant, hasEmailInvite) ->
                if (hasEmailInvite && !hasAdminGrant && firebaseUser != null) {
                    cloudRepository.claimEmailAdminInvite(firebaseUser)
                }
                _session.update { current ->
                    val resolvedRole = CloudMappers.resolveSessionRole(
                        profileRole = profile?.role,
                        hasAdminGrant = hasAdminGrant,
                        hasEmailInvite = hasEmailInvite,
                        isBootAdmin = initialIsBootAdmin,
                        fallbackRole = current?.role ?: "STUDENT"
                    )
                    val updated = ActiveSession(
                        email = profile?.email?.ifBlank { current?.email ?: currentUserEmail }
                            ?: current?.email ?: currentUserEmail,
                        fullName = profile?.fullName?.ifBlank { current?.fullName ?: currentUserDisplayName }
                            ?: current?.fullName ?: currentUserDisplayName,
                        role = resolvedRole,
                        isGuest = false,
                        uid = currentUserId
                    )
                    cookieStore.saveSessionCookie(updated)
                    updated
                }
            }
        }

        viewModelScope.launch(Dispatchers.Default) {
            cloudRepository.observeFacilities()
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.LIST, "facilities")
                    _cloudSyncStatus.value = "Cloud sync error: ${unwrapFirestoreMessage(e)}"
                }
                .collect { list ->
                    _cloudFacilities.value = list
                    _cloudSyncStatus.value = "Live Google Cloud Sync Active"
                    withContext(Dispatchers.IO) {
                        list.filter { !it.deleted && it.id.isNotBlank() }
                            .forEach { repository.upsertFacility(it.toRoomEntity()) }
                    }
                }
        }

        viewModelScope.launch(Dispatchers.Default) {
            cloudRepository.observeDepartments()
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.LIST, "departments")
                }
                .collect { list ->
                    _cloudDepartments.value = list
                    withContext(Dispatchers.IO) {
                        list.filter { !it.deleted && it.id.isNotBlank() }
                            .forEach { repository.upsertDepartment(it.toRoomEntity()) }
                    }
                }
        }

        viewModelScope.launch(Dispatchers.Default) {
            cloudRepository.observeFaqs()
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.LIST, "faqs")
                }
                .collect { list ->
                    _cloudFaqs.value = list
                    withContext(Dispatchers.IO) {
                        list.filter { !it.deleted && it.id.isNotBlank() }
                            .forEach { repository.upsertFaq(it.toRoomEntity()) }
                    }
                }
        }

        viewModelScope.launch(Dispatchers.Default) {
            cloudRepository.observeAnnouncements()
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.LIST, "announcements")
                }
                .collect { list ->
                    _cloudAnnouncements.value = list
                    val syncedWithTimestampIds = list
                        .filter { it.deleted || it.updatedAt != null || it.createdAt != null }
                        .map { it.id }
                        .toSet()
                    val deletedCloudIds = list.filter { it.deleted }.map { it.id }.toSet()
                    _pendingAnnouncements.update { pending -> pending - syncedWithTimestampIds }
                    _deletedAnnouncementIds.update { deleted -> deleted - deletedCloudIds }
                    val existingById = announcements.value.associateBy { it.id }
                    withContext(Dispatchers.IO) {
                        list.filter { !it.deleted && it.id.isNotBlank() && !_deletedAnnouncementIds.value.contains(it.id) }
                            .forEach { cloudItem ->
                                val mapped = cloudItem.toRoomEntity()
                                val fallbackCreatedAt = _pendingAnnouncements.value[cloudItem.id]?.createdAt
                                    ?: existingById[cloudItem.id]?.createdAt
                                    ?: 0L
                                val mergedEntity = if (mapped.createdAt == 0L && fallbackCreatedAt > 0L) {
                                    mapped.copy(createdAt = fallbackCreatedAt)
                                } else {
                                    mapped
                                }
                                repository.upsertAnnouncement(mergedEntity)
                            }
                        list.filter { it.deleted && it.id.isNotBlank() }
                            .forEach { repository.deleteAnnouncement(it.id) }
                    }
                }
        }

        viewModelScope.launch(Dispatchers.Default) {
            cloudRepository.observeConstructionZones()
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.LIST, "construction_zones")
                }
                .collect { list ->
                    _cloudConstructionZones.value = list
                    withContext(Dispatchers.IO) {
                        list.filter { !it.deleted && it.id.isNotBlank() }
                            .forEach { repository.upsertConstructionZone(it.toRoomEntity()) }
                    }
                }
        }

        viewModelScope.launch(Dispatchers.Default) {
            cloudRepository.observeCampusPhotos()
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.LIST, "campus_photos")
                }
                .collect { list ->
                    _cloudCampusPhotos.value = list
                    val syncedWithTimestampIds = list
                        .filter { it.deleted || it.updatedAt != null || it.createdAt != null }
                        .map { it.id }
                        .toSet()
                    val deletedCloudIds = list.filter { it.deleted }.map { it.id }.toSet()
                    _pendingCampusPhotos.update { pending -> pending - syncedWithTimestampIds }
                    _deletedCampusPhotoIds.update { deleted -> deleted - deletedCloudIds }
                    val existingById = campusPhotos.value.associateBy { it.id }
                    withContext(Dispatchers.IO) {
                        list.filter { !it.deleted && it.id.isNotBlank() && !_deletedCampusPhotoIds.value.contains(it.id) }
                            .forEach { cloudItem ->
                                val mapped = cloudItem.toRoomEntity()
                                val existing = existingById[cloudItem.id]
                                val fallbackImage = _pendingCampusPhotos.value[cloudItem.id]?.imagePath ?: existing?.imagePath
                                repository.upsertCampusPhoto(
                                    mapped.copy(
                                        imagePath = mapped.imagePath ?: fallbackImage
                                    )
                                )
                            }
                        list.filter { it.deleted && it.id.isNotBlank() }
                            .forEach { repository.deleteCampusPhoto(it.id) }
                    }
                }
        }

        viewModelScope.launch(Dispatchers.Default) {
            cloudRepository.observeMapConfig()
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.LIST, "campus_map_config")
                }
                .collect { cfg ->
                    _cloudMapConfig.value = cfg
                    _hasLoadedMapConfigFromCloud.value = true
                    if (cfg != null) {
                        if (cfg.updatedAt != null || cfg.createdAt != null) {
                            _pendingMapConfig.value = null
                        }
                        withContext(Dispatchers.IO) {
                            repository.upsertMapConfig(cfg.toRoomEntity())
                        }
                    }
                }
        }

        viewModelScope.launch(Dispatchers.Default) {
            cloudRepository.observeBookmarks(currentUserId)
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.LIST, "users/$currentUserId/bookmarks")
                }
                .collect { ids ->
                    _cloudBookmarks.value = ids
                }
        }

        viewModelScope.launch(Dispatchers.Default) {
            cloudRepository.observeSearchHistory(currentUserId)
                .catch { e ->
                    if (e is CancellationException) throw e
                    handleFirestoreError(e, OperationType.LIST, "users/$currentUserId/search_history")
                }
                .collect { queries ->
                    _cloudSearchHistory.value = queries
                }
        }
    }

    fun prepareForSignOut() {
        locationTracker.stopTracking()
        cookieStore.clearSessionCookie()
        _showAdminDashboard.value = false
        _selectedFacilityDetailId.value = null
        _selectedDepartmentDetailId.value = null
        _selectedAnnouncementDetail.value = null
        _isNavigatingActiveRoute.value = false
        _selectedTab.value = MainTab.HOME
    }

    override fun onCleared() {
        locationTracker.stopTracking()
        super.onCleared()
    }

    // --- Live GPS Tracking ---
    fun startLiveLocationTracking(hasPermission: Boolean) {
        locationTracker.startTracking(hasPermission)
        if (hasPermission) {
            showToast("Live campus location tracking enabled")
        } else {
            showToast("Grant location permission to track movement on the college map")
        }
    }

    fun stopLiveLocationTracking() {
        locationTracker.stopTracking()
        if (_routeOriginId.value == ORIGIN_LIVE_LOCATION) {
            _routeOriginId.value = "fac_main_gate"
            recomputeRoute()
        }
    }

    fun useLiveLocationAsRouteOrigin() {
        val loc = liveLocation.value
        if (!loc.isTracking) {
            showToast("Enable live location tracking first")
            return
        }
        if (loc.isOutsideCampus) {
            showToast("You are outside REVA Campus. Open Google Maps to reach campus first.")
            return
        }
        if (loc.blueprintX == null || loc.blueprintY == null) {
            showToast("Waiting for GPS fix on campus...")
            return
        }
        _routeOriginId.value = ORIGIN_LIVE_LOCATION
        _mapMode.value = MapViewMode.ROUTES
        recomputeRoute()
    }

    // --- Toast ---
    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    // --- Navigation Helpers ---
    fun selectTab(tab: MainTab) {
        _selectedFacilityDetailId.value = null
        _selectedDepartmentDetailId.value = null
        _showAdminDashboard.value = false
        _selectedTab.value = tab
    }

    fun openFacilityDetail(facilityId: String) {
        _selectedFacilityDetailId.value = facilityId
    }

    fun closeFacilityDetail() {
        _selectedFacilityDetailId.value = null
    }

    fun openDepartmentDetail(departmentId: String) {
        _selectedDepartmentDetailId.value = departmentId
    }

    fun closeDepartmentDetail() {
        _selectedDepartmentDetailId.value = null
    }

    fun openAnnouncementDetail(announcement: AnnouncementEntity) {
        _selectedAnnouncementDetail.value = announcement
    }

    fun closeAnnouncementDetail() {
        _selectedAnnouncementDetail.value = null
    }

    fun openDiscoverCategory(category: String) {
        _discoverInitialTab.value = 0
        _discoverCategoryFilter.value = category
        _selectedTab.value = MainTab.DISCOVER
    }

    fun openDiscoverTab(tabIndex: Int) {
        _discoverInitialTab.value = tabIndex
        _selectedTab.value = MainTab.DISCOVER
    }

    fun setDiscoverCategoryFilter(category: String) {
        _discoverCategoryFilter.value = category
    }

    fun openDiscoverWithSearch(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        _selectedFacilityDetailId.value = null
        _selectedDepartmentDetailId.value = null
        _showAdminDashboard.value = false
        _discoverInitialTab.value = 0
        _discoverCategoryFilter.value = CampusCategories.ALL
        _pendingDiscoverSearch.value = clean
        _selectedTab.value = MainTab.DISCOVER
    }

    fun consumePendingDiscoverSearch() {
        _pendingDiscoverSearch.value = ""
    }

    fun openFacilityOnMap(facilityId: String) {
        _selectedFacilityDetailId.value = null
        _selectedDepartmentDetailId.value = null
        _selectedAnnouncementDetail.value = null
        _selectedMapEventId.value = null
        _selectedMapConstructionId.value = null
        _selectedMapPhotoId.value = null
        _selectedMapFacilityId.value = facilityId
        _mapMode.value = MapViewMode.EXPLORE
        _isNavigatingActiveRoute.value = false
        _selectedTab.value = MainTab.MAP
    }

    fun openEventOnMap(announcement: AnnouncementEntity) {
        _selectedFacilityDetailId.value = null
        _selectedDepartmentDetailId.value = null
        _selectedAnnouncementDetail.value = null
        _selectedMapFacilityId.value = null
        _selectedMapConstructionId.value = null
        _selectedMapPhotoId.value = null
        _selectedMapEventId.value = announcement.id
        _mapMode.value = MapViewMode.EXPLORE
        _isNavigatingActiveRoute.value = false
        _selectedTab.value = MainTab.MAP
    }

    fun openCampusPhotoOnMap(photo: CampusPhotoEntity) {
        _selectedFacilityDetailId.value = null
        _selectedDepartmentDetailId.value = null
        _selectedAnnouncementDetail.value = null
        _selectedMapFacilityId.value = null
        _selectedMapConstructionId.value = null
        _selectedMapEventId.value = null
        _selectedMapPhotoId.value = photo.id
        _mapMode.value = MapViewMode.EXPLORE
        _isNavigatingActiveRoute.value = false
        _selectedTab.value = MainTab.MAP
    }

    fun routeToFacility(destinationId: String, originId: String = _routeOriginId.value) {
        _selectedFacilityDetailId.value = null
        _selectedDepartmentDetailId.value = null
        _selectedAnnouncementDetail.value = null
        _customEventDestination.value = null
        val resolvedOrigin = if (originId == destinationId) {
            if (destinationId == "fac_main_gate") "fac_library" else "fac_main_gate"
        } else {
            originId
        }
        _routeOriginId.value = resolvedOrigin
        _routeDestinationId.value = destinationId
        _mapMode.value = MapViewMode.ROUTES
        _isNavigatingActiveRoute.value = false
        _selectedTab.value = MainTab.MAP
        recomputeRoute()
    }

    fun routeToEvent(announcement: AnnouncementEntity) {
        _selectedFacilityDetailId.value = null
        _selectedDepartmentDetailId.value = null
        _selectedAnnouncementDetail.value = null
        val linked = facilities.value.firstOrNull { it.id == announcement.facilityId }
        val ex = announcement.mapX ?: linked?.mapX
        val ey = announcement.mapY ?: linked?.mapY

        if (ex != null && ey != null) {
            val eventDest = FacilityEntity(
                id = "event_${announcement.id}",
                name = announcement.title,
                category = CampusCategories.AUDITORIUM,
                building = announcement.locationName,
                locationLabel = "${announcement.dateLabel} • ${announcement.timeLabel}",
                description = announcement.summary,
                operatingHours = announcement.timeLabel,
                amenitiesCsv = announcement.category,
                mapX = ex,
                mapY = ey
            )
            _customEventDestination.value = eventDest
            _routeDestinationId.value = eventDest.id
            val live = liveLocation.value
            if (live.isOnCampus) {
                _routeOriginId.value = ORIGIN_LIVE_LOCATION
            }
            _mapMode.value = MapViewMode.ROUTES
            _isNavigatingActiveRoute.value = false
            _selectedTab.value = MainTab.MAP
            recomputeRoute()
        } else if (linked != null) {
            routeToFacility(linked.id)
        } else {
            showToast("Location pointer not mapped yet for this event.")
        }
    }

    // --- Map & Route Actions ---
    fun setMapMode(mode: MapViewMode) {
        _mapMode.value = mode
        if (mode == MapViewMode.ROUTES) {
            recomputeRoute()
        } else {
            _isNavigatingActiveRoute.value = false
        }
    }

    fun selectMapFacility(facilityId: String?) {
        _selectedMapEventId.value = null
        _selectedMapConstructionId.value = null
        _selectedMapPhotoId.value = null
        _selectedMapFacilityId.value = facilityId
    }

    fun selectMapEvent(eventId: String?) {
        _selectedMapFacilityId.value = null
        _selectedMapConstructionId.value = null
        _selectedMapPhotoId.value = null
        _selectedMapEventId.value = eventId
    }

    fun selectMapConstruction(constructionId: String?) {
        _selectedMapFacilityId.value = null
        _selectedMapEventId.value = null
        _selectedMapPhotoId.value = null
        _selectedMapConstructionId.value = constructionId
    }

    fun selectMapPhoto(photoId: String?) {
        _selectedMapFacilityId.value = null
        _selectedMapEventId.value = null
        _selectedMapConstructionId.value = null
        _selectedMapPhotoId.value = photoId
    }

    fun routeToPhotoPlace(photo: CampusPhotoEntity) {
        val linked = facilities.value.firstOrNull { it.id == photo.facilityId }
        if (linked != null) {
            routeToFacility(linked.id)
        } else {
            openCampusPhotoOnMap(photo)
        }
    }

    fun setRouteOrigin(facilityId: String) {
        _routeOriginId.value = facilityId
        recomputeRoute()
    }

    fun setRouteDestination(facilityId: String) {
        _customEventDestination.value = null
        _routeDestinationId.value = facilityId
        recomputeRoute()
    }

    fun swapRouteEndpoints() {
        val oldOrigin = _routeOriginId.value
        if (oldOrigin == ORIGIN_LIVE_LOCATION) {
            showToast("Live GPS stays as your starting location")
            return
        }
        _customEventDestination.value = null
        _routeOriginId.value = _routeDestinationId.value
        _routeDestinationId.value = oldOrigin
        recomputeRoute()
    }

    fun setRoutePreference(pref: RoutePreference) {
        _routePreference.value = pref
        recomputeRoute()
    }

    private fun computeRouteSnapshot(): ComputedCampusRoute? {
        val list = facilities.value
        if (list.isEmpty()) return null

        val loc = liveLocation.value
        val origin = if (_routeOriginId.value == ORIGIN_LIVE_LOCATION && loc.isOnCampus && loc.blueprintX != null && loc.blueprintY != null) {
            FacilityEntity(
                id = ORIGIN_LIVE_LOCATION,
                name = "My Live Location",
                category = CampusCategories.ADMIN,
                building = "Current GPS Position",
                locationLabel = loc.statusMessage,
                description = "Live tracked campus movement",
                operatingHours = "Live",
                amenitiesCsv = "",
                mapX = loc.blueprintX,
                mapY = loc.blueprintY,
                latitude = loc.latitude,
                longitude = loc.longitude
            )
        } else {
            list.firstOrNull { it.id == _routeOriginId.value } ?: list.first()
        }

        val customEvent = _customEventDestination.value
        val dest = if (customEvent != null && _routeDestinationId.value == customEvent.id) {
            customEvent
        } else {
            list.firstOrNull { it.id == _routeDestinationId.value } ?: list.last()
        }

        return CampusRouteEngine.computeRoute(
            origin = origin,
            destination = dest,
            preference = _routePreference.value,
            activeConstructions = constructionZones.value
        )
    }

    fun recomputeRoute() {
        routeComputeJob?.cancel()
        routeComputeJob = viewModelScope.launch(Dispatchers.Default) {
            val route = computeRouteSnapshot() ?: return@launch
            _computedRoute.value = route
            _activeStepIndex.value = 0
        }
    }

    fun startActiveNavigation() {
        if (_computedRoute.value == null) {
            computeRouteSnapshot()?.let {
                _computedRoute.value = it
                _activeStepIndex.value = 0
            }
        }
        if (_computedRoute.value != null) {
            _activeStepIndex.value = 0
            _isNavigatingActiveRoute.value = true
            showToast("Turn-by-turn campus route started")
        }
    }

    fun stopActiveNavigation() {
        _isNavigatingActiveRoute.value = false
        _activeStepIndex.value = 0
    }

    fun advanceStep(delta: Int) {
        val steps = _computedRoute.value?.steps ?: return
        if (steps.isEmpty()) return
        _activeStepIndex.value = (_activeStepIndex.value + delta).coerceIn(0, steps.lastIndex)
    }

    // --- Bookmarks & Search History (Cloud-Synced Per Signed-In Google User) ---
    fun toggleBookmark(facilityId: String) {
        val isBookmarked = bookmarkedIds.value.contains(facilityId)
        val userKey = currentUserEmail.ifBlank { currentUserId }
        viewModelScope.launch {
            repository.toggleBookmark(facilityId, userKey, isBookmarked)
            cloudRepository.toggleBookmark(facilityId, isBookmarked)
                .onSuccess {
                    showToast(if (isBookmarked) "Removed from bookmarks" else "Saved to bookmarks across devices")
                }
                .onFailure { err ->
                    showToast(unwrapFirestoreMessage(err))
                }
        }
    }

    fun recordSearchQuery(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        if (clean.equals(searchHistory.value.firstOrNull(), ignoreCase = true)) return
        val userKey = currentUserEmail.ifBlank { currentUserId }
        viewModelScope.launch {
            repository.recordSearch(clean, userKey)
            cloudRepository.recordSearch(clean)
        }
    }

    fun clearSearchHistory() {
        val userKey = currentUserEmail.ifBlank { currentUserId }
        viewModelScope.launch {
            repository.clearSearchHistory(userKey)
            cloudRepository.clearSearchHistory()
                .onSuccess { showToast("Search history cleared") }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    // --- Preferences ---
    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        cookieStore.saveLanguage(lang)
        viewModelScope.launch {
            cloudRepository.updateUserLanguage(currentUserId, lang.code)
        }
        showToast("Language switched to ${lang.nativeName}")
    }

    fun setDarkMode(enabled: Boolean) {
        _darkMode.value = enabled
        cookieStore.saveDarkMode(enabled)
    }

    fun updateRouteSettings(transform: (RouteSettings) -> RouteSettings) {
        _routeSettings.update(transform)
        _routePreference.value = _routeSettings.value.defaultPreference
    }

    // --- FAQ AI Assistant ---
    fun sendFaqQuestion(rawQuestion: String) {
        val question = rawQuestion.trim()
        if (question.isEmpty() || _isFaqThinking.value) return

        _faqMessages.update { it + FaqChatMessage(text = question, isUser = true) }
        _isFaqThinking.value = true

        viewModelScope.launch {
            val response = aiFaqRepository.askQuestion(
                question = question,
                language = _language.value,
                knownFaqs = faqs.value
            )
            _faqMessages.update {
                it + FaqChatMessage(
                    text = response.answer,
                    isUser = false,
                    categoryTag = response.matchedCategory,
                    isSamplePlaceholder = response.isSamplePlaceholder
                )
            }
            _isFaqThinking.value = false
        }
    }

    fun clearFaqConversation() {
        _faqMessages.value = listOf(
            FaqChatMessage(
                text = "Conversation cleared. Ask anything about REVA University campus facilities, departments, library, or timings.",
                isUser = false,
                categoryTag = "Assistant",
                isSamplePlaceholder = true
            )
        )
    }

    // --- Role-Protected Admin Dashboard & Real-Time Cloud Sync CRUD ---
    fun openAdminDashboard() {
        openAdminDashboardTab(0)
    }

    fun openAdminDashboardTab(tabIndex: Int) {
        if (_session.value?.isAdmin == true) {
            _adminInitialTab.value = tabIndex
            _showAdminDashboard.value = true
        } else {
            showToast("Admin role required. Ask a campus Admin to promote your Google account.")
        }
    }

    fun closeAdminDashboard() {
        _showAdminDashboard.value = false
    }

    private fun requireAdmin(): Boolean {
        val allowed = _session.value?.isAdmin == true
        if (!allowed) showToast("Unauthorized: Admin privileges required.")
        return allowed
    }

    fun syncBaselineToCloudNow() {
        if (!requireAdmin()) return
        viewModelScope.launch {
            cloudRepository.syncBaselineCampusIfEmpty()
                .onSuccess { count ->
                    showToast(
                        if (count > 0) "Synced $count campus records to Google Cloud"
                        else "All devices already synced with Google Cloud"
                    )
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun saveFacility(facility: FacilityEntity) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            cloudRepository.upsertFacility(facility)
                .onSuccess {
                    repository.upsertFacility(facility)
                    showToast("Synced location to all devices: ${facility.name}")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun updateFacilityNameAndPointer(facility: FacilityEntity, newName: String, newMapX: Float, newMapY: Float) {
        if (!requireAdmin()) return
        val cleanedName = newName.trim().ifEmpty { facility.name }
        val updated = facility.copy(
            name = cleanedName,
            mapX = newMapX.coerceIn(0.04f, 0.94f),
            mapY = newMapY.coerceIn(0.04f, 0.94f)
        )
        viewModelScope.launch {
            cloudRepository.upsertFacility(updated)
                .onSuccess {
                    repository.upsertFacility(updated)
                    showToast("Synced pointer & name to all devices: $cleanedName")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun deleteFacility(id: String) {
        if (!requireAdmin()) return
        val existing = facilities.value.firstOrNull { it.id == id }
        viewModelScope.launch {
            cloudRepository.deleteFacility(id, existing)
                .onSuccess {
                    repository.deleteFacility(id)
                    showToast("Facility deleted across all devices")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun saveDepartment(department: DepartmentEntity) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            cloudRepository.upsertDepartment(department)
                .onSuccess {
                    repository.upsertDepartment(department)
                    showToast("Synced department to all devices: ${department.name}")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun deleteDepartment(id: String) {
        if (!requireAdmin()) return
        val existing = departments.value.firstOrNull { it.id == id }
        viewModelScope.launch {
            cloudRepository.deleteDepartment(id, existing)
                .onSuccess {
                    repository.deleteDepartment(id)
                    showToast("Department deleted across all devices")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun saveFaq(faq: FaqEntity) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            cloudRepository.upsertFaq(faq)
                .onSuccess {
                    repository.upsertFaq(faq)
                    showToast("Synced FAQ to all devices")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun deleteFaq(id: String) {
        if (!requireAdmin()) return
        val existing = faqs.value.firstOrNull { it.id == id }
        viewModelScope.launch {
            cloudRepository.deleteFaq(id, existing)
                .onSuccess {
                    repository.deleteFaq(id)
                    showToast("FAQ deleted across all devices")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun saveAnnouncementWithPoster(announcement: AnnouncementEntity, pickedPosterUri: Uri?) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            val savedPoster = if (pickedPosterUri != null) {
                withContext(Dispatchers.IO) {
                    MediaStorageHelper.saveEventPoster(getApplication(), pickedPosterUri)
                }
            } else {
                announcement.posterPath
            }
            if (pickedPosterUri != null && savedPoster == null) {
                showToast("Could not process selected poster image. Saving notice with venue view.")
            }
            val now = System.currentTimeMillis()
            val finalEntity = announcement.copy(
                posterPath = savedPoster,
                isFeatured = true,
                createdAt = announcement.createdAt.takeIf { it > 0L } ?: now
            )
            _deletedAnnouncementIds.update { it - finalEntity.id }
            _pendingAnnouncements.update { it + (finalEntity.id to finalEntity) }
            withContext(Dispatchers.IO) {
                repository.upsertAnnouncement(finalEntity)
            }
            cloudRepository.upsertAnnouncement(finalEntity, savedPoster)
                .onSuccess {
                    if (_cloudAnnouncements.value?.any { it.id == finalEntity.id } == true) {
                        _pendingAnnouncements.update { it - finalEntity.id }
                    }
                    showToast("Event post published to Home & Event Dashboard: ${finalEntity.title}")
                }
                .onFailure { err ->
                    showToast("Saved on this device; cloud sync warning: ${unwrapFirestoreMessage(err)}")
                }
        }
    }

    fun deleteAnnouncement(id: String) {
        if (!requireAdmin()) return
        val existing = announcements.value.firstOrNull { it.id == id }
        _deletedAnnouncementIds.update { it + id }
        _pendingAnnouncements.update { it - id }
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteAnnouncement(id)
            }
            cloudRepository.deleteAnnouncement(id, existing)
                .onSuccess {
                    if (existing?.posterPath != null) {
                        withContext(Dispatchers.IO) {
                            MediaStorageHelper.deleteFileIfExists(existing.posterPath)
                        }
                    }
                    showToast("Notice deleted across all devices")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun saveConstructionZone(zone: ConstructionZoneEntity) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            cloudRepository.upsertConstructionZone(zone)
                .onSuccess {
                    repository.upsertConstructionZone(zone)
                    recomputeRoute()
                    showToast("Synced construction alert to all devices: ${zone.title}")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun deleteConstructionZone(id: String) {
        if (!requireAdmin()) return
        val existing = constructionZones.value.firstOrNull { it.id == id }
        viewModelScope.launch {
            cloudRepository.deleteConstructionZone(id, existing)
                .onSuccess {
                    repository.deleteConstructionZone(id)
                    recomputeRoute()
                    showToast("Construction zone removed across all devices")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun upgradeCampusMap(pickedMapUri: Uri?, mapTitle: String) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            val current = mapConfig.value
            val updated = if (pickedMapUri != null) {
                val saved = withContext(Dispatchers.IO) {
                    MediaStorageHelper.saveCustomBlueprint(getApplication(), pickedMapUri)
                }
                if (saved != null) {
                    withContext(Dispatchers.IO) {
                        MediaStorageHelper.deleteFileIfExists(current.customBlueprintPath)
                    }
                    current.copy(
                        customBlueprintPath = saved.first,
                        blueprintAspectRatio = saved.second,
                        mapTitle = mapTitle.trim().ifEmpty { current.mapTitle },
                        updatedAt = System.currentTimeMillis()
                    )
                } else {
                    showToast("Failed to load selected blueprint image.")
                    return@launch
                }
            } else {
                current.copy(
                    mapTitle = mapTitle.trim().ifEmpty { current.mapTitle },
                    updatedAt = System.currentTimeMillis()
                )
            }
            _pendingMapConfig.value = updated
            withContext(Dispatchers.IO) {
                repository.upsertMapConfig(updated)
            }
            cloudRepository.upsertMapConfig(updated, updated.customBlueprintPath)
                .onSuccess {
                    if (_cloudMapConfig.value != null) {
                        _pendingMapConfig.value = null
                    }
                    showToast("Upgraded campus map synced across all devices!")
                }
                .onFailure { err ->
                    showToast("Saved map on this device; cloud sync warning: ${unwrapFirestoreMessage(err)}")
                }
        }
    }

    fun resetCampusMapToDefault() {
        if (!requireAdmin()) return
        viewModelScope.launch {
            val current = mapConfig.value
            val defaultConfig = CampusMapConfigEntity()
            _pendingMapConfig.value = defaultConfig
            withContext(Dispatchers.IO) {
                MediaStorageHelper.deleteFileIfExists(current.customBlueprintPath)
                repository.upsertMapConfig(defaultConfig)
            }
            cloudRepository.upsertMapConfig(defaultConfig, null)
                .onSuccess {
                    _pendingMapConfig.value = null
                    showToast("Restored default REVA University Campus Blueprint on all devices")
                }
                .onFailure { err ->
                    showToast("Restored default map locally; cloud sync warning: ${unwrapFirestoreMessage(err)}")
                }
        }
    }

    fun saveCampusPhotoWithImage(photo: CampusPhotoEntity, pickedImageUri: Uri?) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            val savedPath = if (pickedImageUri != null) {
                withContext(Dispatchers.IO) {
                    MediaStorageHelper.saveCampusPhoto(getApplication(), pickedImageUri)
                }
            } else {
                photo.imagePath
            }
            if (pickedImageUri != null && savedPath == null) {
                showToast("Could not read selected image file. Please try another photo.")
                return@launch
            }
            if (savedPath == null && photo.drawableName == null) {
                showToast("Please select a campus photo image.")
                return@launch
            }
            val now = System.currentTimeMillis()
            val finalPhoto = photo.copy(
                imagePath = savedPath,
                createdAt = photo.createdAt.takeIf { it > 0L } ?: now
            )
            _deletedCampusPhotoIds.update { it - finalPhoto.id }
            _pendingCampusPhotos.update { it + (finalPhoto.id to finalPhoto) }
            withContext(Dispatchers.IO) {
                repository.upsertCampusPhoto(finalPhoto)
            }
            cloudRepository.upsertCampusPhoto(finalPhoto, savedPath)
                .onSuccess {
                    if (_cloudCampusPhotos.value?.any { it.id == finalPhoto.id } == true) {
                        _pendingCampusPhotos.update { it - finalPhoto.id }
                    }
                    showToast("Synced campus photo to all devices: ${finalPhoto.title}")
                }
                .onFailure { err ->
                    showToast("Saved photo on this device; cloud sync warning: ${unwrapFirestoreMessage(err)}")
                }
        }
    }

    fun deleteCampusPhoto(id: String) {
        if (!requireAdmin()) return
        val existing = campusPhotos.value.firstOrNull { it.id == id }
        _deletedCampusPhotoIds.update { it + id }
        _pendingCampusPhotos.update { it - id }
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteCampusPhoto(id)
            }
            cloudRepository.deleteCampusPhoto(id, existing)
                .onSuccess {
                    if (existing?.imagePath != null) {
                        withContext(Dispatchers.IO) {
                            MediaStorageHelper.deleteFileIfExists(existing.imagePath)
                        }
                    }
                    showToast("Campus photo deleted across all devices")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun updateUserRole(user: LocalUserEntity, newRole: String) {
        if (!requireAdmin()) return
        val targetUid = user.passwordHash.ifBlank { user.email }
        if (targetUid == currentUserId && newRole != "ADMIN") {
            showToast("Cannot remove Admin role from the active signed-in admin.")
            return
        }
        viewModelScope.launch {
            cloudRepository.updateUserRoleAsAdmin(targetUid, user.email, newRole)
                .onSuccess {
                    showToast("Synced ${user.fullName} role ($newRole) to Google Cloud")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun grantAdminByEmail(email: String) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            cloudRepository.grantAdminByEmailAsAdmin(email)
                .onSuccess { msg -> showToast(msg) }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun revokeAdminInviteByEmail(email: String) {
        if (!requireAdmin()) return
        val normalized = CloudMappers.normalizeEmailKey(email)
        if (normalized.equals(currentUserEmail.trim(), ignoreCase = true) ||
            normalized.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)
        ) {
            showToast("Cannot revoke Admin access from the active primary admin.")
            return
        }
        viewModelScope.launch {
            cloudRepository.revokeAdminInviteByEmailAsAdmin(normalized)
                .onSuccess { showToast("Revoked Admin invite for $normalized") }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }

    fun deleteUserAccount(email: String) {
        if (!requireAdmin()) return
        val target = users.value.firstOrNull { it.email == email }
        val targetUid = target?.passwordHash ?: email
        if (email == currentUserEmail || targetUid == currentUserId) {
            showToast("Cannot delete the currently signed-in admin account.")
            return
        }
        viewModelScope.launch {
            cloudRepository.deleteUserAsAdmin(targetUid)
                .onSuccess {
                    repository.deleteUser(email)
                    showToast("User profile removed from Google Cloud")
                }
                .onFailure { err -> showToast(unwrapFirestoreMessage(err)) }
        }
    }
}
