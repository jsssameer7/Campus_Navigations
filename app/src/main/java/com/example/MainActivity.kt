package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.i18n.AppStringsProvider
import com.example.ui.components.RevaTopBrandBar
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthFlowRoot
import com.example.ui.screens.CampusMapScreen
import com.example.ui.screens.DepartmentDetailScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.FacilityDetailScreen
import com.example.ui.screens.FaqAssistantScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.RevaCampusTheme
import com.example.viewmodel.CampusViewModel
import com.example.viewmodel.MainTab
import com.example.viewmodel.MapViewMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CampusViewModel = viewModel()
            val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()

            RevaCampusTheme(darkTheme = darkMode) {
                RevaCampusAppRoot(viewModel = viewModel)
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
fun RevaCampusAppRoot(viewModel: CampusViewModel) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val authMode by viewModel.authScreenMode.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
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
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()

    val selectedFacilityDetailId by viewModel.selectedFacilityDetailId.collectAsStateWithLifecycle()
    val selectedDepartmentDetailId by viewModel.selectedDepartmentDetailId.collectAsStateWithLifecycle()
    val selectedAnnouncementDetail by viewModel.selectedAnnouncementDetail.collectAsStateWithLifecycle()
    val showAdminDashboard by viewModel.showAdminDashboard.collectAsStateWithLifecycle()
    val adminInitialTab by viewModel.adminInitialTab.collectAsStateWithLifecycle()

    val discoverInitialTab by viewModel.discoverInitialTab.collectAsStateWithLifecycle()
    val discoverCategoryFilter by viewModel.discoverCategoryFilter.collectAsStateWithLifecycle()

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

    val activeSession = session
    if (activeSession == null) {
        Box(modifier = Modifier.fillMaxSize()) {
            AuthFlowRoot(
                mode = authMode,
                strings = strings,
                currentLanguage = language,
                errorMessage = authError,
                onSelectLanguage = viewModel::setLanguage,
                onSwitchMode = viewModel::setAuthScreenMode,
                onContinueGuest = viewModel::continueAsGuest,
                onLogin = viewModel::login,
                onRegister = viewModel::register,
                onResetPassword = viewModel::resetLocalPassword
            )
            SnackbarHost(hostState = snackbarHostState)
        }
        return
    }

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
                            onUseLiveLocationOrigin = viewModel::useLiveLocationAsRouteOrigin
                        )

                        MainTab.DISCOVER -> DiscoverScreen(
                            strings = strings,
                            currentLanguage = language,
                            initialTab = discoverInitialTab,
                            selectedCategory = discoverCategoryFilter,
                            facilities = facilities,
                            departments = departments,
                            announcements = announcements,
                            bookmarkedIds = bookmarkedIds,
                            onSelectCategory = viewModel::setDiscoverCategoryFilter,
                            onSelectLanguage = viewModel::setLanguage,
                            onRecordSearch = viewModel::recordSearchQuery,
                            onOpenFacilityDetail = viewModel::openFacilityDetail,
                            onOpenDepartmentDetail = viewModel::openDepartmentDetail,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onLocateOnMap = viewModel::openFacilityOnMap,
                            onRouteToFacility = { viewModel.routeToFacility(it) },
                            onLocateEventOnMap = viewModel::openEventOnMap,
                            onRouteToEvent = viewModel::routeToEvent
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
                            onSelectLanguage = viewModel::setLanguage,
                            onToggleDarkMode = viewModel::setDarkMode,
                            onUpdateRouteSettings = viewModel::updateRouteSettings,
                            onOpenFacilityDetail = viewModel::openFacilityDetail,
                            onRouteToFacility = { viewModel.routeToFacility(it) },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onClearSearchHistory = viewModel::clearSearchHistory,
                            onOpenAdminDashboard = viewModel::openAdminDashboard,
                            onLogout = viewModel::logout
                        )
                    }
                }
            }
        }
    }
}
