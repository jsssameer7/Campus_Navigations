package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.cloud.CloudCampusRepository
import com.example.data.cloud.attemptAutoSignIn
import com.example.data.cloud.authStateFlow
import com.example.data.cloud.onGoogleSignInClicked
import com.example.data.cloud.signOutWithCleanup
import com.example.data.i18n.AppLanguage
import com.example.data.i18n.AppStringsProvider
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CampusCategories
import com.example.data.local.CampusDatabase
import com.example.data.local.CampusMapConfigEntity
import com.example.data.local.CampusPhotoEntity
import com.example.data.local.CampusRepository
import com.example.data.local.FacilityEntity
import com.example.data.local.SessionCookieStore
import com.example.data.location.CampusLocationTracker
import com.example.data.routing.CampusRouteEngine
import com.example.data.routing.ComputedCampusRoute
import com.example.data.routing.RoutePreference
import com.example.ui.components.RevaGeometricEmblem
import com.example.ui.components.RevaTopBrandBar
import com.example.ui.components.RevaUniversityLogo
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthFlowRoot
import com.example.ui.screens.CampusMapScreen
import com.example.ui.screens.DepartmentDetailScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FacilityDetailScreen
import com.example.ui.screens.FaqAssistantScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RevaCampusTheme
import com.example.ui.theme.RoyalPurple
import com.example.viewmodel.CampusViewModel
import com.example.viewmodel.MainTab
import com.example.viewmodel.MapViewMode
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val app = context.applicationContext as Application
            val cookieStore = remember(app) { SessionCookieStore(app) }
            val credentialManager = remember(context) { CredentialManager.create(context) }
            val scope = rememberCoroutineScope()

            val currentUser by remember { Firebase.auth.authStateFlow() }
                .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

            var isCheckingAutoAuth by remember { mutableStateOf(Firebase.auth.currentUser == null) }
            var isSigningIn by remember { mutableStateOf(false) }
            var isVisitorMode by rememberSaveable { mutableStateOf(false) }
            var authError by remember { mutableStateOf<String?>(null) }
            var authLanguage by remember { mutableStateOf(cookieStore.loadLanguage()) }
            var darkTheme by remember { mutableStateOf(cookieStore.loadDarkMode()) }

            LaunchedEffect(currentUser) {
                if (currentUser != null) {
                    isVisitorMode = false
                }
            }

            fun startGoogleSignIn() {
                if (isSigningIn) return
                isSigningIn = true
                authError = null
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        isSigningIn = false
                        isVisitorMode = false
                        authError = null
                    },
                    onAuthError = { msg ->
                        isSigningIn = false
                        authError = msg
                    },
                    onAuthCancelled = {
                        isSigningIn = false
                    },
                    scope = scope
                )
            }

            LaunchedEffect(Unit) {
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        isCheckingAutoAuth = false
                        isVisitorMode = false
                        authError = null
                    },
                    onUnauthenticated = {
                        isCheckingAutoAuth = false
                    },
                    scope = scope
                )
            }

            RevaCampusTheme(darkTheme = darkTheme) {
                val user = currentUser
                when {
                    user == null && isCheckingAutoAuth -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                RevaUniversityLogo(size = 88.dp)
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Connecting to REVA Campus Cloud...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    user == null && isVisitorMode -> {
                        VisitorMapOnlyShell(
                            app = app,
                            language = authLanguage,
                            isSigningIn = isSigningIn,
                            onSelectLanguage = { lang ->
                                authLanguage = lang
                                cookieStore.saveLanguage(lang)
                            },
                            onGoogleSignInClick = { startGoogleSignIn() },
                            onExitVisitor = { isVisitorMode = false }
                        )
                    }

                    user == null -> {
                        val strings = remember(authLanguage) { AppStringsProvider.get(authLanguage) }
                        AuthFlowRoot(
                            strings = strings,
                            currentLanguage = authLanguage,
                            isSigningIn = isSigningIn,
                            errorMessage = authError,
                            onSelectLanguage = { lang ->
                                authLanguage = lang
                                cookieStore.saveLanguage(lang)
                            },
                            onGoogleSignInClick = { startGoogleSignIn() },
                            onVisitorMapClick = {
                                authError = null
                                isVisitorMode = true
                            }
                        )
                    }

                    else -> {
                        key(user.uid) {
                            val viewModel: CampusViewModel = viewModel(
                                key = user.uid,
                                factory = viewModelFactory {
                                    initializer {
                                        CampusViewModel(
                                            application = app,
                                            cloudRepository = CloudCampusRepository(app),
                                            currentUserId = user.uid,
                                            currentUserEmail = user.email ?: "",
                                            currentUserDisplayName = user.displayName ?: "",
                                            isEmailVerified = user.isEmailVerified,
                                            firebaseUser = user
                                        )
                                    }
                                }
                            )
                            val vmDarkMode by viewModel.darkMode.collectAsStateWithLifecycle()
                            LaunchedEffect(vmDarkMode) {
                                darkTheme = vmDarkMode
                            }
                            RevaCampusAppRoot(
                                viewModel = viewModel,
                                onSignOut = {
                                    isVisitorMode = false
                                    signOutWithCleanup(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onBeforeSignOut = { viewModel.prepareForSignOut() }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun RevaCampusAppRoot(
    viewModel: CampusViewModel,
    onSignOut: () -> Unit
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
    val routeSettings by viewModel.routeSettings.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val facilities by viewModel.facilities.collectAsStateWithLifecycle()
    val departments by viewModel.departments.collectAsStateWithLifecycle()
    val faqs by viewModel.faqs.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val constructionZones by viewModel.constructionZones.collectAsStateWithLifecycle()
    val mapConfig by viewModel.mapConfig.collectAsStateWithLifecycle()
    val campusPhotos by viewModel.campusPhotos.collectAsStateWithLifecycle()
    val liveLocation by viewModel.liveLocation.collectAsStateWithLifecycle()
    val users by viewModel.users.collectAsStateWithLifecycle()
    val adminGrantUids by viewModel.adminGrantUids.collectAsStateWithLifecycle()
    val adminInvites by viewModel.adminInvites.collectAsStateWithLifecycle()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val cloudSyncStatus by viewModel.cloudSyncStatus.collectAsStateWithLifecycle()

    val selectedFacilityDetailId by viewModel.selectedFacilityDetailId.collectAsStateWithLifecycle()
    val selectedDepartmentDetailId by viewModel.selectedDepartmentDetailId.collectAsStateWithLifecycle()
    val selectedAnnouncementDetail by viewModel.selectedAnnouncementDetail.collectAsStateWithLifecycle()
    val showAdminDashboard by viewModel.showAdminDashboard.collectAsStateWithLifecycle()
    val adminInitialTab by viewModel.adminInitialTab.collectAsStateWithLifecycle()

    val discoverInitialTab by viewModel.discoverInitialTab.collectAsStateWithLifecycle()
    val discoverCategoryFilter by viewModel.discoverCategoryFilter.collectAsStateWithLifecycle()
    val pendingDiscoverSearch by viewModel.pendingDiscoverSearch.collectAsStateWithLifecycle()

    val mapMode by viewModel.mapMode.collectAsStateWithLifecycle()
    val selectedMapFacilityId by viewModel.selectedMapFacilityId.collectAsStateWithLifecycle()
    val selectedMapEventId by viewModel.selectedMapEventId.collectAsStateWithLifecycle()
    val selectedMapConstructionId by viewModel.selectedMapConstructionId.collectAsStateWithLifecycle()
    val selectedMapPhotoId by viewModel.selectedMapPhotoId.collectAsStateWithLifecycle()
    val routeOriginId by viewModel.routeOriginId.collectAsStateWithLifecycle()
    val routeDestinationId by viewModel.routeDestinationId.collectAsStateWithLifecycle()
    val routePreference by viewModel.routePreference.collectAsStateWithLifecycle()
    val computedRoute by viewModel.computedRoute.collectAsStateWithLifecycle()
    val isNavigating by viewModel.isNavigatingActiveRoute.collectAsStateWithLifecycle()
    val activeStepIndex by viewModel.activeStepIndex.collectAsStateWithLifecycle()

    val faqMessages by viewModel.faqMessages.collectAsStateWithLifecycle()
    val isFaqThinking by viewModel.isFaqThinking.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val strings = remember(language) { AppStringsProvider.get(language) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    val activeSession = session ?: return

    // Full-screen overlay routes (Admin Dashboard / Facility Detail / Department Detail)
    if (showAdminDashboard && activeSession.isAdmin) {
        AdminDashboardScreen(
            facilities = facilities,
            departments = departments,
            faqs = faqs,
            announcements = announcements,
            constructionZones = constructionZones,
            mapConfig = mapConfig,
            campusPhotos = campusPhotos,
            users = users,
            adminGrantUids = adminGrantUids,
            adminInvites = adminInvites,
            snackbarHostState = snackbarHostState,
            initialTab = adminInitialTab,
            onBack = viewModel::closeAdminDashboard,
            onSaveFacility = viewModel::saveFacility,
            onUpdateFacilityNameAndPointer = viewModel::updateFacilityNameAndPointer,
            onDeleteFacility = viewModel::deleteFacility,
            onSaveDepartment = viewModel::saveDepartment,
            onDeleteDepartment = viewModel::deleteDepartment,
            onSaveFaq = viewModel::saveFaq,
            onDeleteFaq = viewModel::deleteFaq,
            onSaveAnnouncementWithPoster = viewModel::saveAnnouncementWithPoster,
            onDeleteAnnouncement = viewModel::deleteAnnouncement,
            onSaveConstruction = viewModel::saveConstructionZone,
            onDeleteConstruction = viewModel::deleteConstructionZone,
            onSaveCampusPhoto = viewModel::saveCampusPhotoWithImage,
            onDeleteCampusPhoto = viewModel::deleteCampusPhoto,
            onUpgradeCampusMap = viewModel::upgradeCampusMap,
            onResetCampusMap = viewModel::resetCampusMapToDefault,
            onToggleUserRole = viewModel::updateUserRole,
            onGrantAdminByEmail = viewModel::grantAdminByEmail,
            onRevokeAdminInvite = viewModel::revokeAdminInviteByEmail,
            onDeleteUser = viewModel::deleteUserAccount
        )
        return
    }

    val detailFacility = facilities.firstOrNull { it.id == selectedFacilityDetailId }
    if (detailFacility != null) {
        FacilityDetailScreen(
            facility = detailFacility,
            photos = campusPhotos.filter { it.facilityId == detailFacility.id },
            strings = strings,
            isBookmarked = bookmarkedIds.contains(detailFacility.id),
            onBack = viewModel::closeFacilityDetail,
            onToggleBookmark = { viewModel.toggleBookmark(detailFacility.id) },
            onLocateOnMap = { viewModel.openFacilityOnMap(detailFacility.id) },
            onRouteHere = { viewModel.routeToFacility(detailFacility.id) }
        )
        return
    }

    val detailDepartment = departments.firstOrNull { it.id == selectedDepartmentDetailId }
    if (detailDepartment != null) {
        DepartmentDetailScreen(
            department = detailDepartment,
            strings = strings,
            onBack = viewModel::closeDepartmentDetail,
            onLocateOnMap = { viewModel.openFacilityOnMap(detailDepartment.facilityId) },
            onRouteHere = { viewModel.routeToFacility(detailDepartment.facilityId) }
        )
        return
    }

    val destinations = remember(strings) {
        listOf(
            NavDestination(MainTab.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            NavDestination(MainTab.MAP, strings.navMap, Icons.Rounded.Map, Icons.Outlined.Map, "nav_map"),
            NavDestination(MainTab.DISCOVER, strings.navDiscover, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_discover"),
            NavDestination(MainTab.FAQ, strings.navFaq, Icons.Rounded.QuestionAnswer, Icons.Outlined.QuestionAnswer, "nav_faq"),
            NavDestination(MainTab.PROFILE, strings.navProfile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            topBar = {
                RevaTopBrandBar(
                    universityTitle = strings.universityName,
                    currentLanguage = language,
                    isAdmin = activeSession.isAdmin,
                    onSelectLanguage = viewModel::setLanguage,
                    onOpenAdmin = viewModel::openAdminDashboard
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        destinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        destinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (selectedTab) {
                        MainTab.HOME -> HomeScreen(
                            session = activeSession,
                            strings = strings,
                            facilities = facilities,
                            departments = departments,
                            announcements = announcements,
                            constructionZones = constructionZones,
                            mapConfig = mapConfig,
                            campusPhotos = campusPhotos,
                            liveLocation = liveLocation,
                            bookmarkedIds = bookmarkedIds,
                            searchHistory = searchHistory,
                            selectedAnnouncement = selectedAnnouncementDetail,
                            onRecordSearch = viewModel::recordSearchQuery,
                            onOpenCategory = viewModel::openDiscoverCategory,
                            onOpenFacilityDetail = viewModel::openFacilityDetail,
                            onOpenDepartmentDetail = viewModel::openDepartmentDetail,
                            onOpenMap = {
                                viewModel.setMapMode(MapViewMode.EXPLORE)
                                viewModel.selectTab(MainTab.MAP)
                            },
                            onOpenRoutePlanner = {
                                viewModel.setMapMode(MapViewMode.ROUTES)
                                viewModel.selectTab(MainTab.MAP)
                            },
                            onRouteToFacility = { viewModel.routeToFacility(it) },
                            onLocateOnMap = viewModel::openFacilityOnMap,
                            onLocateEventOnMap = viewModel::openEventOnMap,
                            onRouteToEvent = viewModel::routeToEvent,
                            onLocateConstructionOnMap = { zone ->
                                viewModel.selectMapConstruction(zone.id)
                                viewModel.setMapMode(MapViewMode.EXPLORE)
                                viewModel.selectTab(MainTab.MAP)
                            },
                            onLocatePhotoOnMap = viewModel::openCampusPhotoOnMap,
                            onOpenAdminCampusPhotos = { viewModel.openAdminDashboardTab(3) },
                            onOpenNoticeBoard = { viewModel.openDiscoverTab(3) },
                            onSaveEventWithPoster = viewModel::saveAnnouncementWithPoster,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onOpenAnnouncement = viewModel::openAnnouncementDetail,
                            onCloseAnnouncement = viewModel::closeAnnouncementDetail
                        )

                        MainTab.MAP -> CampusMapScreen(
                            strings = strings,
                            facilities = facilities,
                            announcements = announcements,
                            constructionZones = constructionZones,
                            mapConfig = mapConfig,
                            campusPhotos = campusPhotos,
                            liveLocation = liveLocation,
                            bookmarkedIds = bookmarkedIds,
                            mapMode = mapMode,
                            selectedFacilityId = selectedMapFacilityId,
                            selectedEventId = selectedMapEventId,
                            selectedConstructionId = selectedMapConstructionId,
                            selectedPhotoId = selectedMapPhotoId,
                            routeOriginId = routeOriginId,
                            routeDestinationId = routeDestinationId,
                            routePreference = routePreference,
                            computedRoute = computedRoute,
                            isNavigating = isNavigating,
                            activeStepIndex = activeStepIndex,
                            onSetMapMode = viewModel::setMapMode,
                            onSelectFacility = viewModel::selectMapFacility,
                            onSelectEvent = viewModel::selectMapEvent,
                            onSelectConstruction = viewModel::selectMapConstruction,
                            onSelectPhoto = viewModel::selectMapPhoto,
                            onOpenFacilityDetail = viewModel::openFacilityDetail,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onSetOrigin = viewModel::setRouteOrigin,
                            onSetDestination = viewModel::setRouteDestination,
                            onSwapEndpoints = viewModel::swapRouteEndpoints,
                            onSetRoutePreference = viewModel::setRoutePreference,
                            onStartNavigation = viewModel::startActiveNavigation,
                            onStopNavigation = viewModel::stopActiveNavigation,
                            onAdvanceStep = viewModel::advanceStep,
                            onRouteToFacility = { viewModel.routeToFacility(it) },
                            onRouteToEvent = viewModel::routeToEvent,
                            onRouteToPhoto = viewModel::routeToPhotoPlace,
                            onStartLiveTracking = viewModel::startLiveLocationTracking,
                            onStopLiveTracking = viewModel::stopLiveLocationTracking,
                            onUseLiveLocationOrigin = viewModel::useLiveLocationAsRouteOrigin,
                            searchHistory = searchHistory,
                            onRecordSearch = viewModel::recordSearchQuery
                        )

                        MainTab.DISCOVER -> DiscoverScreen(
                            strings = strings,
                            currentLanguage = language,
                            isAdmin = activeSession.isAdmin,
                            initialTab = discoverInitialTab,
                            selectedCategory = discoverCategoryFilter,
                            facilities = facilities,
                            departments = departments,
                            announcements = announcements,
                            bookmarkedIds = bookmarkedIds,
                            searchHistory = searchHistory,
                            initialSearchQuery = pendingDiscoverSearch,
                            onConsumeInitialSearch = viewModel::consumePendingDiscoverSearch,
                            onSelectCategory = viewModel::setDiscoverCategoryFilter,
                            onSelectLanguage = viewModel::setLanguage,
                            onRecordSearch = viewModel::recordSearchQuery,
                            onOpenFacilityDetail = viewModel::openFacilityDetail,
                            onOpenDepartmentDetail = viewModel::openDepartmentDetail,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onLocateOnMap = viewModel::openFacilityOnMap,
                            onRouteToFacility = { viewModel.routeToFacility(it) },
                            onLocateEventOnMap = viewModel::openEventOnMap,
                            onRouteToEvent = viewModel::routeToEvent,
                            onSaveEventWithPoster = viewModel::saveAnnouncementWithPoster
                        )

                        MainTab.FAQ -> FaqAssistantScreen(
                            strings = strings,
                            messages = faqMessages,
                            isThinking = isFaqThinking,
                            showFirebaseAiNotice = viewModel.requiresFirebaseAiNotice,
                            onSendQuestion = viewModel::sendFaqQuestion,
                            onClearChat = viewModel::clearFaqConversation
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            session = activeSession,
                            strings = strings,
                            currentLanguage = language,
                            darkMode = darkMode,
                            routeSettings = routeSettings,
                            facilities = facilities,
                            bookmarkedIds = bookmarkedIds,
                            searchHistory = searchHistory,
                            cloudSyncStatus = cloudSyncStatus,
                            onSelectLanguage = viewModel::setLanguage,
                            onToggleDarkMode = viewModel::setDarkMode,
                            onUpdateRouteSettings = viewModel::updateRouteSettings,
                            onOpenFacilityDetail = viewModel::openFacilityDetail,
                            onRouteToFacility = { viewModel.routeToFacility(it) },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onClearSearchHistory = viewModel::clearSearchHistory,
                            onSearchFromHistory = viewModel::openDiscoverWithSearch,
                            onOpenAdminDashboard = viewModel::openAdminDashboard,
                            onSyncCloudNow = viewModel::syncBaselineToCloudNow,
                            onLogout = onSignOut
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VisitorMapOnlyShell(
    app: Application,
    language: AppLanguage,
    isSigningIn: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onGoogleSignInClick: () -> Unit,
    onExitVisitor: () -> Unit
) {
    val repository = remember(app) { CampusRepository(CampusDatabase.getInstance(app).campusDao()) }
    val locationTracker = remember(app) { CampusLocationTracker(app) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        repository.ensureSeeded()
    }

    DisposableEffect(locationTracker) {
        onDispose { locationTracker.stopTracking() }
    }

    val facilities by repository.facilities.collectAsStateWithLifecycle(initialValue = emptyList())
    val announcements by repository.announcements.collectAsStateWithLifecycle(initialValue = emptyList())
    val constructionZones by repository.constructionZones.collectAsStateWithLifecycle(initialValue = emptyList())
    val mapConfigNullable by repository.mapConfig.collectAsStateWithLifecycle(initialValue = null)
    val mapConfig = mapConfigNullable ?: CampusMapConfigEntity()
    val campusPhotos by repository.campusPhotos.collectAsStateWithLifecycle(initialValue = emptyList())
    val liveLocation by locationTracker.state.collectAsStateWithLifecycle()

    LaunchedEffect(facilities) {
        locationTracker.updateFacilitiesReference(facilities)
    }

    val strings = remember(language) { AppStringsProvider.get(language) }
    var mapMode by remember { mutableStateOf(MapViewMode.EXPLORE) }
    var selectedFacilityId by remember { mutableStateOf<String?>("fac_engineering") }
    var selectedEventId by remember { mutableStateOf<String?>(null) }
    var selectedConstructionId by remember { mutableStateOf<String?>(null) }
    var selectedPhotoId by remember { mutableStateOf<String?>(null) }
    var detailFacilityId by remember { mutableStateOf<String?>(null) }
    var originId by remember { mutableStateOf("fac_main_gate") }
    var destinationId by remember { mutableStateOf("fac_library") }
    var customEventDestination by remember { mutableStateOf<FacilityEntity?>(null) }
    var routePreference by remember { mutableStateOf(RoutePreference.QUICKEST) }
    var computedRoute by remember { mutableStateOf<ComputedCampusRoute?>(null) }
    var isNavigating by remember { mutableStateOf(false) }
    var activeStepIndex by remember { mutableIntStateOf(0) }
    var visitorSearchHistory by remember { mutableStateOf<List<String>>(emptyList()) }
    var langMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(facilities, mapMode, originId, destinationId, routePreference, constructionZones, liveLocation, customEventDestination) {
        if (facilities.isEmpty()) return@LaunchedEffect
        computedRoute = withContext(Dispatchers.Default) {
            val origin = if (
                originId == CampusViewModel.ORIGIN_LIVE_LOCATION &&
                liveLocation.isOnCampus &&
                liveLocation.blueprintX != null &&
                liveLocation.blueprintY != null
            ) {
                FacilityEntity(
                    id = CampusViewModel.ORIGIN_LIVE_LOCATION,
                    name = "My Live Location",
                    category = CampusCategories.ADMIN,
                    building = "Current GPS Position",
                    locationLabel = liveLocation.statusMessage,
                    description = "Live tracked campus movement",
                    operatingHours = "Live",
                    amenitiesCsv = "",
                    mapX = liveLocation.blueprintX!!,
                    mapY = liveLocation.blueprintY!!,
                    latitude = liveLocation.latitude,
                    longitude = liveLocation.longitude
                )
            } else {
                facilities.firstOrNull { it.id == originId } ?: facilities.first()
            }
            val dest = if (customEventDestination != null && destinationId == customEventDestination?.id) {
                customEventDestination!!
            } else {
                facilities.firstOrNull { it.id == destinationId } ?: facilities.last()
            }
            CampusRouteEngine.computeRoute(
                origin = origin,
                destination = dest,
                preference = routePreference,
                activeConstructions = constructionZones
            )
        }
    }

    fun routeToFacilityVisitor(targetId: String) {
        detailFacilityId = null
        customEventDestination = null
        if (originId == targetId) {
            originId = if (targetId == "fac_main_gate") "fac_library" else "fac_main_gate"
        }
        destinationId = targetId
        mapMode = MapViewMode.ROUTES
        isNavigating = false
        activeStepIndex = 0
    }

    fun routeToEventVisitor(ann: AnnouncementEntity) {
        detailFacilityId = null
        val linked = facilities.firstOrNull { it.id == ann.facilityId }
        val ex = ann.mapX ?: linked?.mapX
        val ey = ann.mapY ?: linked?.mapY
        if (ex != null && ey != null) {
            val evDest = FacilityEntity(
                id = "event_${ann.id}",
                name = ann.title,
                category = CampusCategories.AUDITORIUM,
                building = ann.locationName,
                locationLabel = "${ann.dateLabel} • ${ann.timeLabel}",
                description = ann.summary,
                operatingHours = ann.timeLabel,
                amenitiesCsv = ann.category,
                mapX = ex,
                mapY = ey
            )
            customEventDestination = evDest
            destinationId = evDest.id
            if (liveLocation.isOnCampus) originId = CampusViewModel.ORIGIN_LIVE_LOCATION
            mapMode = MapViewMode.ROUTES
            isNavigating = false
            activeStepIndex = 0
        } else if (linked != null) {
            routeToFacilityVisitor(linked.id)
        } else {
            scope.launch { snackbarHostState.showSnackbar("Location pointer not mapped yet for this event.") }
        }
    }

    BackHandler {
        when {
            detailFacilityId != null -> detailFacilityId = null
            isNavigating -> {
                isNavigating = false
                activeStepIndex = 0
            }
            else -> onExitVisitor()
        }
    }

    val detailFacility = facilities.firstOrNull { it.id == detailFacilityId }
    if (detailFacility != null) {
        FacilityDetailScreen(
            facility = detailFacility,
            photos = campusPhotos.filter { it.facilityId == detailFacility.id },
            strings = strings,
            isBookmarked = false,
            onBack = { detailFacilityId = null },
            onToggleBookmark = {
                scope.launch {
                    snackbarHostState.showSnackbar("Sign in with Google for bookmarks and full campus access.")
                }
            },
            onLocateOnMap = {
                detailFacilityId = null
                selectedEventId = null
                selectedConstructionId = null
                selectedPhotoId = null
                selectedFacilityId = detailFacility.id
                mapMode = MapViewMode.EXPLORE
                isNavigating = false
            },
            onRouteHere = { routeToFacilityVisitor(detailFacility.id) }
        )
        return
    }

    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onExitVisitor,
                                modifier = Modifier.testTag("visitor_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to sign in")
                            }
                            RevaGeometricEmblem(size = 34.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = strings.universityName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Visitor • Map & Navigation Only",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoyalPurple,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { langMenuExpanded = true }
                                        .testTag("visitor_language_button"),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Translate,
                                            contentDescription = "Select language",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = language.shortLabel,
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
                                            text = { Text("${lang.nativeName} (${lang.shortLabel})") },
                                            onClick = {
                                                langMenuExpanded = false
                                                onSelectLanguage(lang)
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = onGoogleSignInClick,
                                enabled = !isSigningIn,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, NavyPrimary),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("visitor_top_signin_button")
                            ) {
                                Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(14.dp), tint = NavyPrimary)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sign in", style = MaterialTheme.typography.labelSmall, color = NavyPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CampusMapScreen(
                strings = strings,
                facilities = facilities,
                announcements = announcements,
                constructionZones = constructionZones,
                mapConfig = mapConfig,
                campusPhotos = campusPhotos,
                liveLocation = liveLocation,
                bookmarkedIds = emptySet(),
                mapMode = mapMode,
                selectedFacilityId = selectedFacilityId,
                selectedEventId = selectedEventId,
                selectedConstructionId = selectedConstructionId,
                selectedPhotoId = selectedPhotoId,
                routeOriginId = originId,
                routeDestinationId = destinationId,
                routePreference = routePreference,
                computedRoute = computedRoute,
                isNavigating = isNavigating,
                activeStepIndex = activeStepIndex,
                onSetMapMode = { mode ->
                    mapMode = mode
                    if (mode != MapViewMode.ROUTES) isNavigating = false
                },
                onSelectFacility = { id ->
                    selectedEventId = null
                    selectedConstructionId = null
                    selectedPhotoId = null
                    selectedFacilityId = id
                },
                onSelectEvent = { id ->
                    selectedFacilityId = null
                    selectedConstructionId = null
                    selectedPhotoId = null
                    selectedEventId = id
                },
                onSelectConstruction = { id ->
                    selectedFacilityId = null
                    selectedEventId = null
                    selectedPhotoId = null
                    selectedConstructionId = id
                },
                onSelectPhoto = { id ->
                    selectedFacilityId = null
                    selectedEventId = null
                    selectedConstructionId = null
                    selectedPhotoId = id
                },
                onOpenFacilityDetail = { id -> detailFacilityId = id },
                onToggleBookmark = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Sign in with Google for bookmarks and full campus access.")
                    }
                },
                onSetOrigin = { originId = it },
                onSetDestination = {
                    customEventDestination = null
                    destinationId = it
                },
                onSwapEndpoints = {
                    if (originId == CampusViewModel.ORIGIN_LIVE_LOCATION) {
                        scope.launch { snackbarHostState.showSnackbar("Live GPS stays as your starting location") }
                    } else {
                        customEventDestination = null
                        val old = originId
                        originId = destinationId
                        destinationId = old
                    }
                },
                onSetRoutePreference = { routePreference = it },
                onStartNavigation = {
                    if (computedRoute != null) {
                        activeStepIndex = 0
                        isNavigating = true
                        scope.launch { snackbarHostState.showSnackbar("Turn-by-turn campus route started") }
                    }
                },
                onStopNavigation = {
                    isNavigating = false
                    activeStepIndex = 0
                },
                onAdvanceStep = { delta ->
                    val steps = computedRoute?.steps ?: return@CampusMapScreen
                    if (steps.isNotEmpty()) {
                        activeStepIndex = (activeStepIndex + delta).coerceIn(0, steps.lastIndex)
                    }
                },
                onRouteToFacility = { routeToFacilityVisitor(it) },
                onRouteToEvent = { routeToEventVisitor(it) },
                onRouteToPhoto = { photo ->
                    val linked = facilities.firstOrNull { it.id == photo.facilityId }
                    if (linked != null) {
                        routeToFacilityVisitor(linked.id)
                    } else {
                        selectedFacilityId = null
                        selectedEventId = null
                        selectedConstructionId = null
                        selectedPhotoId = photo.id
                        mapMode = MapViewMode.EXPLORE
                        isNavigating = false
                    }
                },
                onStartLiveTracking = { granted ->
                    locationTracker.startTracking(granted)
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (granted) "Live campus location tracking enabled"
                            else "Grant location permission to track movement on the college map"
                        )
                    }
                },
                onStopLiveTracking = {
                    locationTracker.stopTracking()
                    if (originId == CampusViewModel.ORIGIN_LIVE_LOCATION) {
                        originId = "fac_main_gate"
                    }
                },
                onUseLiveLocationOrigin = {
                    if (!liveLocation.isTracking) {
                        scope.launch { snackbarHostState.showSnackbar("Enable live location tracking first") }
                    } else if (liveLocation.isOutsideCampus) {
                        scope.launch { snackbarHostState.showSnackbar("You are outside REVA Campus. Open Google Maps to reach campus first.") }
                    } else if (liveLocation.blueprintX != null && liveLocation.blueprintY != null) {
                        originId = CampusViewModel.ORIGIN_LIVE_LOCATION
                        mapMode = MapViewMode.ROUTES
                    }
                },
                searchHistory = visitorSearchHistory,
                onRecordSearch = { query ->
                    val clean = query.trim()
                    if (clean.isNotEmpty()) {
                        visitorSearchHistory = (listOf(clean) + visitorSearchHistory.filterNot { it.equals(clean, ignoreCase = true) }).take(10)
                    }
                },
                showBookmarkActions = false
            )
        }
    }
}
