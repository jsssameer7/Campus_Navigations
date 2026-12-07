package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiFaqRepository
import com.example.data.ai.SampleCampusFaqAiRepository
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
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
    val role: String, // GUEST, STUDENT, VISITOR, ADMIN
    val isGuest: Boolean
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
class CampusViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val ORIGIN_LIVE_LOCATION = "__live_location__"
    }

    private val database = CampusDatabase.getInstance(application)
    private val repository = CampusRepository(database.campusDao())
    private val aiFaqRepository: AiFaqRepository = SampleCampusFaqAiRepository()
    private val locationTracker = CampusLocationTracker(application)
    private val cookieStore = SessionCookieStore(application)

    val requiresFirebaseAiNotice: Boolean = aiFaqRepository.requiresFirebaseNotice

    // Auth & Navigation State (Restored immediately from one-time login cookie)
    private val _session = MutableStateFlow(cookieStore.loadSessionCookie())
    val session: StateFlow<ActiveSession?> = _session.asStateFlow()

    private val _authScreenMode = MutableStateFlow(AuthScreenMode.WELCOME)
    val authScreenMode: StateFlow<AuthScreenMode> = _authScreenMode.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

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

    // Room Data Streams
    val facilities: StateFlow<List<FacilityEntity>> = repository.facilities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val departments: StateFlow<List<DepartmentEntity>> = repository.departments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val faqs: StateFlow<List<FaqEntity>> = repository.faqs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = repository.announcements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val constructionZones: StateFlow<List<ConstructionZoneEntity>> = repository.constructionZones
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mapConfig: StateFlow<CampusMapConfigEntity> = repository.mapConfig
        .map { it ?: CampusMapConfigEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CampusMapConfigEntity())

    val campusPhotos: StateFlow<List<CampusPhotoEntity>> = repository.campusPhotos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val users: StateFlow<List<LocalUserEntity>> = repository.users
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val liveLocation: StateFlow<LiveLocationState> = locationTracker.state

    private val currentUserEmailFlow = _session.map { it?.email ?: "guest@local" }

    val bookmarkedIds: StateFlow<Set<String>> = currentUserEmailFlow
        .flatMapLatest { email -> repository.observeBookmarks(email) }
        .map { list -> list.map { it.facilityId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val searchHistory: StateFlow<List<String>> = currentUserEmailFlow
        .flatMapLatest { email -> repository.observeSearchHistory(email) }
        .map { list -> list.map { it.query }.distinct() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val saved = _session.value
            if (saved != null && !saved.isGuest) {
                val dbUser = repository.getUserByEmail(saved.email)
                if (dbUser != null) {
                    val synced = ActiveSession(
                        email = dbUser.email,
                        fullName = dbUser.fullName,
                        role = dbUser.role,
                        isGuest = false
                    )
                    _session.value = synced
                    cookieStore.saveSessionCookie(synced)
                } else {
                    cookieStore.clearSessionCookie()
                    _session.value = null
                }
            }
        }
        viewModelScope.launch {
            facilities.collect { list ->
                locationTracker.updateFacilitiesReference(list)
                if (_mapMode.value == MapViewMode.ROUTES && _computedRoute.value == null && list.isNotEmpty()) {
                    recomputeRoute()
                }
            }
        }
        viewModelScope.launch {
            locationTracker.state.collect { loc ->
                if (loc.isOnCampus && _routeOriginId.value == ORIGIN_LIVE_LOCATION && _mapMode.value == MapViewMode.ROUTES) {
                    recomputeRoute()
                }
            }
        }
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

    // --- Auth Actions ---
    fun setAuthScreenMode(mode: AuthScreenMode) {
        _authError.value = null
        _authScreenMode.value = mode
    }

    fun continueAsGuest() {
        _authError.value = null
        val guestSession = ActiveSession(
            email = "guest@local",
            fullName = "Campus Visitor",
            role = "VISITOR",
            isGuest = true
        )
        cookieStore.saveSessionCookie(guestSession)
        _session.value = guestSession
        showToast("Welcome! Browsing REVA Campus in Guest mode.")
    }

    fun login(email: String, password: String) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            _authError.value = "Please enter a valid email address."
            return
        }
        if (password.length < 6) {
            _authError.value = "Password must be at least 6 characters."
            return
        }

        viewModelScope.launch {
            val user = repository.getUserByEmail(cleanEmail)
            if (user == null || user.passwordHash != CampusSeedData.hashPassword(password)) {
                _authError.value = "Invalid email or password. Try the local demo credentials or register a new account."
            } else {
                _authError.value = null
                val lang = AppLanguage.fromCode(user.languageCode)
                _language.value = lang
                cookieStore.saveLanguage(lang)
                val loggedIn = ActiveSession(
                    email = user.email,
                    fullName = user.fullName,
                    role = user.role,
                    isGuest = false
                )
                cookieStore.saveSessionCookie(loggedIn)
                _session.value = loggedIn
                showToast("Signed in as ${user.fullName}")
            }
        }
    }

    fun register(fullName: String, email: String, password: String, confirmPassword: String, role: String) {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        when {
            cleanName.length < 2 -> {
                _authError.value = "Please enter your full name."
                return
            }
            !cleanEmail.contains("@") || !cleanEmail.contains(".") -> {
                _authError.value = "Please enter a valid email address."
                return
            }
            password.length < 6 -> {
                _authError.value = "Password must be at least 6 characters."
                return
            }
            password != confirmPassword -> {
                _authError.value = "Passwords do not match."
                return
            }
        }

        viewModelScope.launch {
            val existing = repository.getUserByEmail(cleanEmail)
            if (existing != null) {
                _authError.value = "An account with this email already exists on this device."
                return@launch
            }
            val safeRole = if (role == "ADMIN" || role == "VISITOR") role else "STUDENT"
            val newUser = LocalUserEntity(
                email = cleanEmail,
                fullName = cleanName,
                passwordHash = CampusSeedData.hashPassword(password),
                role = safeRole,
                languageCode = _language.value.code
            )
            repository.upsertUser(newUser)
            _authError.value = null
            val registered = ActiveSession(
                email = newUser.email,
                fullName = newUser.fullName,
                role = newUser.role,
                isGuest = false
            )
            cookieStore.saveSessionCookie(registered)
            _session.value = registered
            showToast("Account created for ${newUser.fullName}")
        }
    }

    fun resetLocalPassword(email: String, newPassword: String): String? {
        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@")) return "Enter a valid registered email."
        if (newPassword.length < 6) return "New password must be at least 6 characters."
        viewModelScope.launch {
            val existing = repository.getUserByEmail(cleanEmail)
            if (existing == null) {
                showToast("No local account found for $cleanEmail")
            } else {
                repository.updateUser(existing.copy(passwordHash = CampusSeedData.hashPassword(newPassword)))
                showToast("Local password updated for $cleanEmail")
            }
        }
        return null
    }

    fun logout() {
        locationTracker.stopTracking()
        cookieStore.clearSessionCookie()
        _showAdminDashboard.value = false
        _selectedFacilityDetailId.value = null
        _selectedDepartmentDetailId.value = null
        _selectedAnnouncementDetail.value = null
        _isNavigatingActiveRoute.value = false
        _selectedTab.value = MainTab.HOME
        _authScreenMode.value = AuthScreenMode.WELCOME
        _session.value = null
        showToast("Signed out")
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

    fun recomputeRoute() {
        val list = facilities.value
        if (list.isEmpty()) return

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

        _computedRoute.value = CampusRouteEngine.computeRoute(
            origin = origin,
            destination = dest,
            preference = _routePreference.value,
            activeConstructions = constructionZones.value
        )
        _activeStepIndex.value = 0
    }

    fun startActiveNavigation() {
        if (_computedRoute.value == null) recomputeRoute()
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

    // --- Bookmarks & Search History ---
    fun toggleBookmark(facilityId: String) {
        val email = _session.value?.email ?: "guest@local"
        val isBookmarked = bookmarkedIds.value.contains(facilityId)
        viewModelScope.launch {
            repository.toggleBookmark(facilityId, email, isBookmarked)
            showToast(if (isBookmarked) "Removed from bookmarks" else "Saved to bookmarks")
        }
    }

    fun recordSearchQuery(query: String) {
        val email = _session.value?.email ?: "guest@local"
        viewModelScope.launch {
            repository.recordSearch(query, email)
        }
    }

    fun clearSearchHistory() {
        val email = _session.value?.email ?: "guest@local"
        viewModelScope.launch {
            repository.clearSearchHistory(email)
            showToast("Search history cleared")
        }
    }

    // --- Preferences ---
    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        cookieStore.saveLanguage(lang)
        val current = _session.value
        if (current != null && !current.isGuest) {
            viewModelScope.launch {
                repository.getUserByEmail(current.email)?.let { user ->
                    repository.updateUser(user.copy(languageCode = lang.code))
                }
            }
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

    // --- Role-Protected Admin Dashboard & CRUD ---
    fun openAdminDashboard() {
        openAdminDashboardTab(0)
    }

    fun openAdminDashboardTab(tabIndex: Int) {
        if (_session.value?.isAdmin == true) {
            _adminInitialTab.value = tabIndex
            _showAdminDashboard.value = true
        } else {
            showToast("Admin role required. Sign in with an Admin account to manage campus records.")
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

    fun saveFacility(facility: FacilityEntity) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            repository.upsertFacility(facility)
            showToast("Saved location: ${facility.name}")
        }
    }

    fun updateFacilityNameAndPointer(facility: FacilityEntity, newName: String, newMapX: Float, newMapY: Float) {
        if (!requireAdmin()) return
        val cleanedName = newName.trim().ifEmpty { facility.name }
        viewModelScope.launch {
            repository.upsertFacility(
                facility.copy(
                    name = cleanedName,
                    mapX = newMapX.coerceIn(0.04f, 0.94f),
                    mapY = newMapY.coerceIn(0.04f, 0.94f)
                )
            )
            showToast("Updated pointer & name for $cleanedName")
        }
    }

    fun deleteFacility(id: String) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            repository.deleteFacility(id)
            showToast("Facility deleted")
        }
    }

    fun saveDepartment(department: DepartmentEntity) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            repository.upsertDepartment(department)
            showToast("Saved department: ${department.name}")
        }
    }

    fun deleteDepartment(id: String) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            repository.deleteDepartment(id)
            showToast("Department deleted")
        }
    }

    fun saveFaq(faq: FaqEntity) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            repository.upsertFaq(faq)
            showToast("Saved FAQ entry")
        }
    }

    fun deleteFaq(id: String) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            repository.deleteFaq(id)
            showToast("FAQ deleted")
        }
    }

    fun saveAnnouncementWithPoster(announcement: AnnouncementEntity, pickedPosterUri: Uri?) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            val savedPath = if (pickedPosterUri != null) {
                withContext(Dispatchers.IO) {
                    MediaStorageHelper.saveEventPoster(getApplication(), pickedPosterUri)
                }
            } else {
                announcement.posterPath
            }
            val finalEntity = announcement.copy(posterPath = savedPath)
            repository.upsertAnnouncement(finalEntity)
            showToast("Saved Notice Board event: ${finalEntity.title}")
        }
    }

    fun deleteAnnouncement(id: String) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            val existing = announcements.value.firstOrNull { it.id == id }
            if (existing?.posterPath != null) {
                withContext(Dispatchers.IO) {
                    MediaStorageHelper.deleteFileIfExists(existing.posterPath)
                }
            }
            repository.deleteAnnouncement(id)
            showToast("Notice deleted")
        }
    }

    fun saveConstructionZone(zone: ConstructionZoneEntity) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            repository.upsertConstructionZone(zone)
            recomputeRoute()
            showToast("Saved construction mapping: ${zone.title}")
        }
    }

    fun deleteConstructionZone(id: String) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            repository.deleteConstructionZone(id)
            recomputeRoute()
            showToast("Construction zone removed")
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
            repository.upsertMapConfig(updated)
            showToast("Campus blueprint map upgraded!")
        }
    }

    fun resetCampusMapToDefault() {
        if (!requireAdmin()) return
        viewModelScope.launch {
            val current = mapConfig.value
            withContext(Dispatchers.IO) {
                MediaStorageHelper.deleteFileIfExists(current.customBlueprintPath)
            }
            repository.upsertMapConfig(CampusMapConfigEntity())
            showToast("Restored default REVA University Campus Blueprint")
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
            if (savedPath == null && photo.drawableName == null) {
                showToast("Please select a campus photo image.")
                return@launch
            }
            val finalPhoto = photo.copy(imagePath = savedPath)
            repository.upsertCampusPhoto(finalPhoto)
            showToast("Tagged campus photo: ${finalPhoto.title} -> ${finalPhoto.placeName}")
        }
    }

    fun deleteCampusPhoto(id: String) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            val existing = campusPhotos.value.firstOrNull { it.id == id }
            if (existing?.imagePath != null) {
                withContext(Dispatchers.IO) {
                    MediaStorageHelper.deleteFileIfExists(existing.imagePath)
                }
            }
            repository.deleteCampusPhoto(id)
            showToast("Campus photo deleted")
        }
    }

    fun updateUserRole(user: LocalUserEntity, newRole: String) {
        if (!requireAdmin()) return
        viewModelScope.launch {
            repository.updateUser(user.copy(role = newRole))
            if (_session.value?.email == user.email) {
                _session.update { current ->
                    val updated = current?.copy(role = newRole)
                    if (updated != null) cookieStore.saveSessionCookie(updated)
                    updated
                }
            }
            showToast("Updated ${user.fullName} role to $newRole")
        }
    }

    fun deleteUserAccount(email: String) {
        if (!requireAdmin()) return
        if (email == _session.value?.email) {
            showToast("Cannot delete the currently signed-in admin account.")
            return
        }
        viewModelScope.launch {
            repository.deleteUser(email)
            showToast("User account removed")
        }
    }
}
