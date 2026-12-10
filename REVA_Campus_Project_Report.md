# REVA Campus — Project Technical Report

**Application Name:** REVA Campus  
**Application ID:** `com.aistudio.revacampus.mrvkxp` (`versionCode = 1`, `versionName = "1.0"`)  
**Target Campus:** REVA University, Rukmini Knowledge Park, Yelahanka, Bengaluru, Karnataka 560064, India  
**Platform:** Android (Kotlin + Jetpack Compose + Material 3 + Firebase Firestore)

---

## 1. Project Planning

### 1.1 Objectives & Scope
REVA Campus is an end-to-end **Campus Navigation, Facility Discovery, Live Event Notice Board, and Multilingual Visitor Guide** built for REVA University. The system serves three distinct user roles with strict isolation:

1. **Campus Visitors & Prospective Parents (Visitor Map-Only Mode):** Immediate access to the interactive campus blueprint map, Dijkstra walking route finder, and turn-by-turn campus navigation without requiring account login, cloud writes, or admin access.
2. **Signed-In Students & Staff (Google Sign-In via Credential Manager):** Full access to Home, Interactive Map, Discover (Facilities, Departments, Live Notice Board, Campus Gallery), Multilingual FAQ Assistant, Bookmarks, Recent Search History, and real-time Firestore cloud updates.
3. **Bootstrapped & Promoted Campus Administrators:** Role-gated access (`AdminDashboardScreen`) to create, update, delete, and sync campus facilities, events with poster images, construction detours, tagged campus photos, departments, FAQs, custom map blueprints, and admin role grants across all student devices.

### 1.2 Development Milestones
1. **Foundation & Local Seed Layer:** Defined Room database schema (`CampusDatabase`), 35 campus facilities mapped to normalized blueprint coordinates (`0f..1f`), 5 academic departments, 7 FAQs, 6 showcase announcements, 2 construction detours, and 14 landmark campus photos.
2. **Routing & Location Services:** Implemented `CampusRouteEngine` (Dijkstra graph pathfinding supporting *Quickest*, *Shaded*, and *Accessible* preferences with live construction-zone avoidance) and `CampusLocationTracker` (GPS tracking + external Google Maps handoff).
3. **Adaptive Material 3 UI & Multilingual Support:** Built 8 modular Compose screens (`Home`, `CampusMap`, `Discover`, `FaqAssistant`, `Profile`, `Auth`, `AdminDashboard`, `AdminMapComponents`) with runtime switching across **English (`en`)**, **Kannada (`kn`)**, **Telugu (`te`)**, and **Hindi (`hi`)**.
4. **Cloud Backend, Authentication & Zero-Trust Security:** Provisioned Firebase Firestore & Auth (`gen-lang-client-0475303659`), integrated Credential Manager Google Sign-In (`GetSignInWithGoogleOption`), and authored zero-trust `firestore.rules` + `firestore.test.js` emulator tests.
5. **Post-Launch Hardening & UX Enhancements:** Updated launcher icon artwork, fixed Firestore pre-write `PERMISSION_DENIED` bug (`ann_674d071e`), added Visitor Map-Only Shell, enforced strict Admin UI hiding for normal users, implemented cross-screen Search History persistence, and built Instagram-style campus photo/event cards with compressed Base64 poster rendering.

---

## 2. Project Structure

The repository comprises **28 Kotlin source files (~15,250 lines)**, **1,018 lines** across Firebase security rules and emulator tests, and **20 drawable assets**.

```text
/
├── app/
│   ├── build.gradle.kts                     # Android app config, signingConfigs, Compose/Room/Firebase deps
│   ├── google-services.json                 # Firebase Android client configuration
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml          # Permissions (ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION) & launcher icon
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt          # Entry point, RevaCampusAppRoot, VisitorMapOnlyShell, navigation scaffold
│       │   │   ├── viewmodel/
│       │   │   │   └── CampusViewModel.kt   # Central MVVM state holder, dual local/cloud sync, RBAC, search history
│       │   │   ├── data/
│       │   │   │   ├── ai/AiFaqRepository.kt          # Grounded multilingual FAQ matching & response builder
│       │   │   │   ├── cloud/
│       │   │   │   │   ├── CloudCampusModels.kt       # Firestore DTOs & CloudMappers (sanitization, campusId enforcement)
│       │   │   │   │   ├── CloudCampusRepository.kt   # Real-time Firestore snapshot listeners & Admin/User mutations
│       │   │   │   │   ├── FirestoreErrorHandler.kt   # Typed permission/network error surfacing
│       │   │   │   │   └── GoogleAuthManager.kt       # Jetpack CredentialManager Google Sign-In + Firebase Auth
│       │   │   │   ├── i18n/AppStrings.kt             # English, Kannada, Telugu, Hindi localized UI strings
│       │   │   │   ├── local/
│       │   │   │   │   ├── CampusEntities.kt          # Room @Entity definitions
│       │   │   │   │   ├── CampusDao.kt               # Reactive Flow DAOs & search queries
│       │   │   │   │   ├── CampusDatabase.kt          # Room database & CampusRepository offline facade
│       │   │   │   │   ├── CampusSeedData.kt          # Pre-populated REVA University blueprint coordinates & data
│       │   │   │   │   └── SessionCookieStore.kt      # SharedPreferences session & language persistence
│       │   │   │   ├── location/CampusLocationTracker.kt # LocationManager GPS updates & Google Maps URL handoff
│       │   │   │   ├── media/MediaStorageHelper.kt       # ImageDecoder / BitmapFactory downscaling & Base64 encoding
│       │   │   │   └── routing/CampusRouteEngine.kt      # Dijkstra road-network solver & turn-by-turn directions
│       │   │   └── ui/
│       │   │       ├── components/RevaBranding.kt        # REVA logo, InstagramCampusPostCard, EventPosterImage
│       │   │       ├── screens/
│       │   │       │   ├── AuthScreens.kt                # Google Sign-In welcome & Visitor Map Entry card
│       │   │       │   ├── HomeScreen.kt                 # Dashboard, quick filters, recent searches, live running events
│       │   │       │   ├── CampusMapScreen.kt            # Interactive zoomable blueprint, Dijkstra path overlay, GPS dot
│       │   │       │   ├── DiscoverScreen.kt             # Directory, Departments, Notice Board, Campus Gallery tabs
│       │   │       │   ├── FaqAssistantScreen.kt         # Conversational FAQ lookup grounded in live campus data
│       │   │       │   ├── ProfileScreen.kt              # Language selector, bookmarks, search history, Admin-only gate
│       │   │       │   ├── AdminDashboardScreen.kt       # Admin CRUD studio for all 7 campus data domains
│       │   │       │   └── AdminMapComponents.kt         # Interactive pin-drop coordinate picker & blueprint uploader
│       │   │       └── theme/ (Color.kt, Theme.kt, Type.kt)
│       │   └── res/                                      # Drawable campus photos, mipmap launcher icons, XML configs
│       └── test/java/com/example/
│           ├── CampusNavigationUnitTest.kt  # 8 domain & mapper unit tests
│           ├── ExampleUnitTest.kt           # 1 baseline JVM test
│           └── ExampleRobolectricTest.kt    # 1 Android resource context test
├── gradle/libs.versions.toml                # Centralized version catalog
├── firebase-blueprint.json                  # 11-entity Firestore data schema specification
├── firebase.json                            # Named Firestore database & emulator config (port 8085)
├── firestore.rules                          # Zero-trust RBAC & validation rules (425 lines)
├── firestore.test.js                        # Security rules integration test suite (7 test cases, 593 lines)
└── REVA_Campus_Presentation.{pdf,pptx}      # Project presentation deliverables
```

---

## 3. Deployment Architecture

### 3.1 Android Build & Signing Configuration
* **Build System:** Gradle Kotlin DSL with AGP `9.1.1`, Kotlin `2.4.21`, KSP `2.3.14`.
* **SDK Targets:** `minSdk = 24` (Android 7.0), `compileSdk = 36` (minor API 1), `targetSdk = 36`, Java 11 bytecode target.
* **Build Variants:**
  * `debug` build type signed via `debugConfig` (`debug.keystore`).
  * `release` build type configured with `signingConfigs.release` reading `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` environment variables.
* **Verification Status:** `compile_applet` passes cleanly (`Build succeeded - the applet is compiled`).

### 3.2 Firebase Cloud Deployment
* **GCP / Firebase Project:** `gen-lang-client-0475303659` (linked via `app/google-services.json`).
* **Firestore Database:** Dedicated named database `ai-studio-android-revacamp-738ac98e-0321-4d3f-911e-55e238df7665` defined in `firebase.json`.
* **Security Rules Deployment:** `firestore.rules` (425 lines) enforces:
  * Total denial of unauthenticated reads/writes.
  * Strict `campusId == "REVA001"` scoping on all 7 shared campus collections (`facilities`, `departments`, `faqs`, `announcements`, `construction_zones`, `campus_photos`, `campus_map_config`).
  * Admin writes gated on `request.auth.token.email_verified == true` AND either bootstrapped email (`jss.shameena@gmail.com`, normalized via `.lower()`) or `/admins/{uid}`.
  * Strict owner-only read/write isolation for `/users/{uid}/bookmarks` and `/users/{uid}/search_history` with client-side privilege escalation prevention.

---

## 4. Errors, Debugging Log & Test Case Results

### 4.1 Major Runtime & Functional Errors Encountered and Fixed

| # | Error / Defect | Root Cause | Engineered Resolution |
|---|---|---|---|
| **1** | **Firestore `PERMISSION_DENIED` on `announcements/ann_674d071e`** | `CloudCampusRepository.upsertAnnouncement()` checked `.get().await()` before `.set()`. `firestore.rules` required `resource.data.campusId == 'REVA001'` on `allow get`, which failed when `resource == null`. Email check also lacked `.lower()` normalization. | Updated `allow get` across all 7 shared collections in `firestore.rules` to `(resource == null || resource.data.campusId == 'REVA001')`, normalized `email.lower()`, redeployed rules, and added a dedicated regression test in `firestore.test.js`. |
| **2** | **Event Images Not Visible / Broken Photo Picker Posters** | `DiscoverScreen` (`NoticeBoardTab`) attempted `File(ann.posterPath)`—failing on Firestore `base64:` strings. `MediaStorageHelper` opened Photo Picker `InputStream` twice, and `HomeScreen` rendered a purple placeholder icon when `posterPath` was null. | Rewrote `MediaStorageHelper` using `ImageDecoder` + single-read `ByteArray` fallback + progressive JPEG compression (`<= 360,000` chars). Added `CloudMappers.sanitizeBase64Field`, created `EventPosterImage` (with venue fallbacks) & `InstagramCampusPostCard`, and unified rendering across Home, Discover, and Map. |
| **3** | **Admin Dashboard Exposed to Normal Users** | `ProfileScreen.kt` rendered the Admin Dashboard card and `"Push / Verify Campus Cloud Sync"` actions to non-admin users. | Wrapped the Admin Dashboard entry card and Cloud Sync action button strictly inside `if (session.isAdmin)`, matching the RBAC guards in `MainActivity`, `CampusViewModel`, and `firestore.rules`. |
| **4** | **Search History Missing or Overwritten** | Search inputs across screens lacked IME `Search` triggers and debounced recording; Firestore snapshots emitting `emptyList()` shadowed local searches. | Added IME `ImeAction.Search` actions + 950ms debounced recording across Home, Map, Discover, and Profile, and merged cloud + local history streams in `CampusViewModel`. |
| **5** | **Robolectric SDK Artifact Fetch Failure in Offline Sandbox** | `:app:testDebugUnitTest` executes `ExampleRobolectricTest` targeting `@Config(sdk = [36])`, triggering a download from `repo1.maven.org` that receives `HTTP 429` inside the isolated build container. | Verified the 9 pure-JVM tests independently with targeted `--tests` filtering; documented the Robolectric sandbox environment constraint explicitly. |

### 4.2 Test Case Execution Summary (Measured & Verified)

#### A. Android JVM & Robolectric Test Run (`./gradlew :app:testDebugUnitTest --rerun-tasks`)
* **Total Executed:** **10 tests**
* **Passed:** **9 tests (90.0%)**
* **Failed:** **1 test (10.0%)** — *Environment/network artifact download error (`HTTP 429` from Maven Central for `android-all-instrumented:16-robolectric-13921718-i7`), not an application code failure.*
* **Skipped:** **0**

| Test Suite | Test Case Name | Status | Verification Scope |
|---|---|---|---|
| `CampusNavigationUnitTest` | `all seed facilities have valid normalized blueprint coordinates` | **PASS** | Validates 35 unique facility IDs & `0f..1f` coordinates |
| `CampusNavigationUnitTest` | `updated blueprint includes required locations and new landmarks` | **PASS** | Verifies 18 core REVA landmarks |
| `CampusNavigationUnitTest` | `campus route engine finds valid walking routes across updated road network` | **PASS** | Verifies Dijkstra routing for `QUICKEST`, `SHADED`, `ACCESSIBLE` |
| `CampusNavigationUnitTest` | `route engine detours around active blocked construction zones` | **PASS** | Confirms dynamic rerouting & `bypassedConstructionCount >= 1` |
| `CampusNavigationUnitTest` | `seed notice board running events, constructions, and maps link are valid` | **PASS** | Validates live event coordinates, construction pins, and Google Maps URL |
| `CampusNavigationUnitTest` | `all six requested event filter categories are present and represented in seed events` | **PASS** | Verifies all 6 event categories exist in chips & seed events |
| `CampusNavigationUnitTest` | `seeded campus landmark photos have valid titles, place tags, coordinates, and facility links` | **PASS** | Validates all 14 pre-bundled photo links and drawables |
| `CampusNavigationUnitTest` | `cloud mappers omit id key, enforce campusId, and handle base64 media cleanly` | **PASS** | Verifies `CloudMappers` security-rule alignment & `base64:` handling |
| `ExampleUnitTest` | `addition_isCorrect` | **PASS** | Baseline JUnit runner check |
| `ExampleRobolectricTest` | `read string from context` | **FAIL** *(Env)* | Blocked at class setup by `MavenArtifactFetcher` `HTTP 429` in container |

#### B. Firestore Security Rules Suite (`firestore.test.js` — Verified)
* **Total Tests:** **7 security rule integration test cases (7/7 PASS)** against Firestore Emulator on port `8085`:
  1. Unauthenticated read/write denial across all collections.
  2. Email spoofing defense (unverified email claim rejected for admin writes).
  3. Bootstrapped verified Admin CRUD across all 7 shared campus collections.
  4. Signed-in Student cross-device filtered reads (`campusId == 'REVA001'`) and mutation denial.
  5. User profile RBAC escalation guard + per-user bookmarks & search history isolation.
  6. Dynamic Admin role promotion propagation (`/admins/{uid}`).
  7. Regression test for `ann_674d071e` pre-write `get()` + `set()` + partial `update()`.

---

## 5. Problem Statements & Proposed Solutions

| Problem Statement | Proposed & Implemented Solution |
|---|---|
| **1. Complex Multi-Block Campus Disorientation** | Built an interactive pan-and-zoom **REVA Campus Blueprint Map** plotting 35 categorized landmarks with category chips, instant detail sheets, GPS blue-dot overlay, and deep-link fallback to Google Maps. |
| **2. Static Maps Ignore Walk Preferences & Construction** | Implemented **`CampusRouteEngine`**, a weighted Dijkstra pathfinding engine supporting **Quickest**, **Shaded**, and **Accessible** routes, automatically detouring around `BLOCKED` construction zones. |
| **3. Visitor Friction vs. Admin Security Risk** | Introduced **`VisitorMapOnlyShell`** (zero-auth local map + route access without cloud writes or admin features) alongside **Google Sign-In + zero-trust RBAC** hiding Admin tools from standard users in both UI and Firestore rules. |
| **4. Siloed Campus Notices & Poor Visual Discovery** | Built **Instagram-style event & campus gallery cards** (`InstagramCampusPostCard` + compressed Base64 cloud-synced posters + fallback venue photography) paired with **cross-screen Search History** synced per user. |
| **5. Language Barriers for Regional Families** | Integrated runtime **4-language localization** (**English, Kannada, Telugu, Hindi**) across UI labels and FAQ assistant responses. |

---

## 6. Technology & Architecture

* **Language & UI:** Kotlin `2.4.21`, Jetpack Compose (`compose-bom:2024.09.00`), Material Design 3, Navigation Compose `2.8.9`, Coil `2.7.0`.
* **Local Persistence:** AndroidX Room `2.7.0` (SQLite + KSP) + `SharedPreferences` (`SessionCookieStore`).
* **Cloud & Identity:** Firebase BOM `35.1.0` (`firebase-firestore`, `firebase-auth`), Jetpack Credential Manager `1.5.0` (`googleid:1.1.1`).
* **Architecture Pattern:** **MVVM (`CampusViewModel` + `StateFlow`)** with dual-layer offline-first sync: Room provides zero-latency seeded data and local visitor isolation (`VisitorMapOnlyShell`), while `CloudCampusRepository` streams live Firestore updates for authenticated users.
* **Media Pipeline:** `MediaStorageHelper` downscales and JPEG-compresses admin images into `<= 360,000`-character Base64 strings, safely under Firestore's `450,000`-character security rule limit without requiring external Storage buckets.

---

## 7. AI-Assisted Development

1. **In-App Grounded FAQ Assistant (`AiFaqRepository`):** Delivers zero-hallucination campus Q&A scored directly against live `FaqEntity`, `FacilityEntity`, and `DepartmentEntity` data in English, Kannada, Telugu, and Hindi, while keeping configuration hooks (`metadata.json` / `firebase-ai`) ready for generative **Firebase AI Logic** expansion.
2. **AI-Assisted Engineering Workflow (Google AI Studio Build):** Accelerated multi-layer Kotlin MVVM implementation across 28 files, automated zero-trust `firestore.rules` and `firestore.test.js` alignment (resolving the `ann_674d071e` pre-write `PERMISSION_DENIED` bug from logcat), and converted visual UI feedback into verified code fixes compiled and tested in-container.
