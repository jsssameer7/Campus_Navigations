package com.example

import com.example.data.local.CampusSeedData
import com.example.data.local.ConstructionZoneEntity
import com.example.data.location.CampusLocationTracker
import com.example.data.routing.CampusRouteEngine
import com.example.data.routing.RoutePreference
import com.example.data.routing.TurnDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusNavigationUnitTest {

    @Test
    fun `all seed facilities have valid normalized blueprint coordinates`() {
        assertTrue(CampusSeedData.facilities.isNotEmpty())
        val ids = CampusSeedData.facilities.map { it.id }
        assertEquals(ids.size, ids.toSet().size)

        CampusSeedData.facilities.forEach { facility ->
            assertTrue("${facility.name} mapX out of bounds", facility.mapX in 0f..1f)
            assertTrue("${facility.name} mapY out of bounds", facility.mapY in 0f..1f)
        }
    }

    @Test
    fun `updated blueprint includes required locations and new landmarks`() {
        val names = CampusSeedData.facilities.map { it.name }.toSet()
        val expectedNames = listOf(
            "Administration Block",
            "Swami Vivekananda Block",
            "Health Centre",
            "Brand Store",
            "Boys News Centre",
            "Administration Garden",
            "Sir CV Raman Block",
            "Central Library",
            "Science Block",
            "Sir M Visvesvaraya Block",
            "REVA Playground",
            "Food Court",
            "Karnataka Bank ATM (REVA Campus)",
            "REVA Academy for Corporate Excellence",
            "REVA Tanaga",
            "Reva Volleyball Court",
            "Reva Basketball Court",
            "Stanza Living Zagreb House"
        )
        expectedNames.forEach { expected ->
            assertTrue("Missing expected campus landmark: $expected", names.contains(expected))
        }
    }

    @Test
    fun `campus route engine finds valid walking routes across updated road network`() {
        val byId = CampusSeedData.facilities.associateBy { it.id }
        val mainGate = byId.getValue("fac_main_gate")
        val library = byId.getValue("fac_library")
        val basketball = byId.getValue("fac_basketball_court")
        val zagreb = byId.getValue("fac_stanza_zagreb")

        val gateToLib = CampusRouteEngine.computeRoute(mainGate, library, RoutePreference.QUICKEST)
        assertTrue(gateToLib.totalDistanceMeters > 0)
        assertTrue(gateToLib.pathPoints.size >= 4)
        assertEquals(TurnDirection.START, gateToLib.steps.first().direction)
        assertEquals(TurnDirection.ARRIVE, gateToLib.steps.last().direction)

        val libToCourts = CampusRouteEngine.computeRoute(library, basketball, RoutePreference.SHADED)
        assertTrue(libToCourts.totalDistanceMeters > 0)
        assertTrue(libToCourts.steps.size >= 3)

        val gateToZagreb = CampusRouteEngine.computeRoute(mainGate, zagreb, RoutePreference.ACCESSIBLE)
        assertTrue(gateToZagreb.totalDistanceMeters > gateToLib.totalDistanceMeters)
        assertTrue(gateToZagreb.estimatedMinutes >= 1)
    }

    @Test
    fun `route engine detours around active blocked construction zones`() {
        val byId = CampusSeedData.facilities.associateBy { it.id }
        val mainGate = byId.getValue("fac_main_gate")
        val library = byId.getValue("fac_library")

        val blockedZone = ConstructionZoneEntity(
            id = "con_test_block",
            title = "West Academic Walkway Closure",
            description = "Blocked test segment",
            severity = "BLOCKED",
            mapX = 0.262f,
            mapY = 0.275f,
            isActive = true
        )

        val normalRoute = CampusRouteEngine.computeRoute(mainGate, library, RoutePreference.QUICKEST)
        val detouredRoute = CampusRouteEngine.computeRoute(
            origin = mainGate,
            destination = library,
            preference = RoutePreference.QUICKEST,
            activeConstructions = listOf(blockedZone)
        )

        assertEquals(0, normalRoute.bypassedConstructionCount)
        assertTrue(detouredRoute.bypassedConstructionCount >= 1)
        assertTrue(detouredRoute.totalDistanceMeters >= normalRoute.totalDistanceMeters)
    }

    @Test
    fun `seed notice board running events, constructions, and maps link are valid`() {
        val runningEvents = CampusSeedData.announcements.filter { it.isRunningNow }
        assertTrue(runningEvents.isNotEmpty())
        runningEvents.forEach { ev ->
            assertTrue("Event mapX missing", (ev.mapX ?: -1f) in 0f..1f)
            assertTrue("Event mapY missing", (ev.mapY ?: -1f) in 0f..1f)
        }

        assertTrue(CampusSeedData.constructionZones.isNotEmpty())
        CampusSeedData.constructionZones.forEach { zone ->
            assertTrue(zone.mapX in 0f..1f)
            assertTrue(zone.mapY in 0f..1f)
        }

        assertEquals("https://maps.app.goo.gl/BM7oom7fgDbh1Bkc9", CampusLocationTracker.REVA_GOOGLE_MAPS_URL)
    }

    @Test
    fun `all six requested event filter categories are present and represented in seed events`() {
        val requiredCategories = listOf(
            "Sports Event",
            "Hackathons",
            "Culture Programs",
            "College Events",
            "Campus Events",
            "Brand Events"
        )
        val filterChips = com.example.data.local.CampusEventCategories.filterChips
        val seedCategories = CampusSeedData.announcements.map { it.category }.toSet()

        requiredCategories.forEach { cat ->
            assertTrue("Missing event filter chip: $cat", filterChips.contains(cat))
            assertTrue("Missing seeded showcase event for category: $cat", seedCategories.contains(cat))
        }
    }

    @Test
    fun `seeded campus landmark photos have valid titles, place tags, coordinates, and facility links`() {
        val photos = CampusSeedData.campusPhotos
        assertEquals(14, photos.size)
        val facilityIds = CampusSeedData.facilities.map { it.id }.toSet()
        val photoIds = photos.map { it.id }.toSet()
        assertEquals(photos.size, photoIds.size)

        photos.forEach { photo ->
            assertTrue("Blank title for ${photo.id}", photo.title.isNotBlank())
            assertTrue("Blank placeName for ${photo.id}", photo.placeName.isNotBlank())
            assertTrue("Missing facility ${photo.facilityId} for ${photo.id}", facilityIds.contains(photo.facilityId))
            assertTrue("${photo.id} mapX out of bounds", photo.mapX in 0f..1f)
            assertTrue("${photo.id} mapY out of bounds", photo.mapY in 0f..1f)
            assertTrue("Missing drawableName for ${photo.id}", !photo.drawableName.isNullOrBlank())
        }
    }

    @Test
    fun `cloud mappers omit id key, enforce campusId, and handle base64 media cleanly`() {
        val facility = CampusSeedData.facilities.first()
        val createMap = com.example.data.cloud.CloudMappers.facilityWriteMap(
            facility = facility,
            updatedBy = "admin_uid_1",
            isCreate = true
        )
        assertTrue(!createMap.containsKey("id"))
        assertEquals(com.example.data.cloud.REVA_CAMPUS_ID, createMap["campusId"])
        assertTrue(createMap.containsKey("createdAt"))
        assertTrue(createMap.containsKey("updatedAt"))

        val updateMap = com.example.data.cloud.CloudMappers.facilityWriteMap(
            facility = facility,
            updatedBy = "admin_uid_1",
            isCreate = false
        )
        assertTrue(!updateMap.containsKey("campusId"))
        assertTrue(!updateMap.containsKey("createdAt"))

        val announcement = CampusSeedData.announcements.first()
        val annWithBase64 = com.example.data.cloud.CloudMappers.announcementWriteMap(
            announcement = announcement,
            posterBase64 = "${com.example.data.cloud.DATA_BASE64_PREFIX}AAAA",
            updatedBy = "admin_uid_1",
            isCreate = true
        )
        assertEquals("AAAA", annWithBase64["posterBase64"])

        val cloudAnn = com.example.data.cloud.CloudAnnouncement(
            id = "ann_cloud_1",
            title = "Cloud Synced Event",
            posterBase64 = "BBBB",
            runningNow = true
        )
        val roomAnn = cloudAnn.toRoomEntity()
        assertEquals("${com.example.data.cloud.DATA_BASE64_PREFIX}BBBB", roomAnn.posterPath)
        assertTrue(roomAnn.isRunningNow)

        assertEquals(
            "doc_with_spaces",
            com.example.data.cloud.CloudMappers.sanitizeId("doc with spaces")
        )
    }

    @Test
    fun `newly posted UUID events sort above baseline seed announcements regardless of running status`() {
        val now = 1_765_000_000_000L
        val uuidEvent = com.example.data.cloud.CloudAnnouncement(
            id = "ann_01a2b3c4",
            title = "Tech Expo 2026",
            category = "Campus Events",
            runningNow = false,
            featured = true,
            createdAt = com.google.firebase.Timestamp(java.util.Date(now))
        ).toRoomEntity()

        assertEquals(now, uuidEvent.createdAt)

        val combined = CampusSeedData.announcements + uuidEvent
        val sorted = combined.sortedWith(
            compareByDescending<com.example.data.local.AnnouncementEntity> { it.createdAt }
                .thenByDescending { it.isRunningNow }
                .thenByDescending { it.isFeatured }
                .thenByDescending { it.id }
        )

        assertEquals("ann_01a2b3c4", sorted.first().id)
    }

    @Test
    fun `uploaded base64 media maps cleanly across events, campus photos, and blueprint config`() {
        val photo = com.example.data.cloud.CloudCampusPhoto(
            id = "photo_new_1",
            title = "New Science Wing",
            placeName = "Science Block",
            facilityId = "fac_science_block",
            imageBase64 = "QUJDRA=="
        ).toRoomEntity()
        assertEquals("${com.example.data.cloud.DATA_BASE64_PREFIX}QUJDRA==", photo.imagePath)
        assertTrue(com.example.data.media.MediaStorageHelper.hasCustomImage(photo.imagePath))

        val mapCfg = com.example.data.cloud.CloudCampusMapConfig(
            id = "default",
            customBlueprintBase64 = "WVlZWQ==",
            blueprintAspectRatio = 1.25,
            mapTitle = "Upgraded Map"
        ).toRoomEntity()
        assertEquals("${com.example.data.cloud.DATA_BASE64_PREFIX}WVlZWQ==", mapCfg.customBlueprintPath)
        assertTrue(com.example.data.media.MediaStorageHelper.hasCustomImage(mapCfg.customBlueprintPath))

        assertTrue(!com.example.data.media.MediaStorageHelper.hasCustomImage(null))
        assertTrue(!com.example.data.media.MediaStorageHelper.hasCustomImage("   "))
        assertTrue(com.example.data.media.MediaStorageHelper.hasCustomImage("content://media/picker/0/123"))
    }

    @Test
    fun `admin role resolution prevents student profile snapshot from overwriting active admin grants`() {
        val mappers = com.example.data.cloud.CloudMappers
        assertEquals("ZMdrPLgokoWk9wKwkKWffd6BizP2", mappers.sanitizeId("ZMdrPLgokoWk9wKwkKWffd6BizP2"))
        assertEquals("basavarajbgowda0@gmail.com", mappers.normalizeEmailKey("  BasavarajBGowda0@GMAIL.COM "))
        assertTrue(mappers.isValidEmailKey("basavarajbgowda0@gmail.com"))
        assertTrue(!mappers.isValidEmailKey("invalid-email"))

        // Even if users/{uid}.role emits stale "STUDENT", an active admins/{uid} grant keeps role ADMIN
        assertEquals(
            "ADMIN",
            mappers.resolveSessionRole(
                profileRole = "STUDENT",
                hasAdminGrant = true,
                hasEmailInvite = false,
                isBootAdmin = false
            )
        )

        // Email pre-approval grants ADMIN immediately even before users/{uid} updates
        assertEquals(
            "ADMIN",
            mappers.resolveSessionRole(
                profileRole = "STUDENT",
                hasAdminGrant = false,
                hasEmailInvite = true,
                isBootAdmin = false
            )
        )

        // Without admins/{uid} or admin_invites/{email} or boot admin, stale profile "ADMIN" is downgraded to STUDENT
        assertEquals(
            "STUDENT",
            mappers.resolveSessionRole(
                profileRole = "ADMIN",
                hasAdminGrant = false,
                hasEmailInvite = false,
                isBootAdmin = false
            )
        )
    }
}
