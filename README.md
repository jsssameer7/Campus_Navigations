# REVA Campus — Campus Navigation and Discovery System

**Tagline:** Find. Explore. Connect.

An Android Jetpack Compose application for **REVA University** featuring an interactive zoomable campus blueprint map, turn-by-turn walking route planner, searchable facility and department directory, multilingual visitor guide (English, Kannada, Telugu, Hindi), grounded FAQ assistant, local account/guest flows, and a role-protected Admin CRUD dashboard.

## Features
- **Authentication & Guest Access**: Welcome screen, local Student/Visitor registration, Login, Forgot Password (local password reset), and instant Guest visitor access.
  - Local Demo Admin account: `admin@reva.edu.in` / `admin123`
  - Local Demo Student account: `student@reva.edu.in` / `student123`
- **Home Dashboard**: Campus search with live suggestions, interactive blueprint preview card, quick-access categories, recently searched places, popular campus locations, and filterable announcements & events.
- **Interactive Campus Blueprint Map**: Pinch-to-zoom and pan the REVA University Campus Blueprint, tap building pins across all categories, filter pins, view map legend, and launch external Google Maps for the main campus location.
- **Campus Route Finder**: Dijkstra-based campus walkway routing between any two landmarks with Quickest, Shaded Walk, and Accessible/Flat preferences, polyline overlay, distance/time estimates, and turn-by-turn navigation steps.
- **Discover (Facilities, Departments & Visitor Guide)**: Full-text search and category filtering across Library, Laboratories, Classrooms, Cafeteria, Auditorium, Administrative Office, Sports Facilities, Parking, Hostels, and Departments, plus detailed views.
- **Multilingual Support**: Real-time UI and Visitor Guide switching across **English**, **Kannada (ಕನ್ನಡ)**, **Telugu (తెలుగు)**, and **Hindi (हिन्दी)**.
- **University FAQ Assistant**: Grounded Q&A chat backed by the local campus FAQ knowledge base (with an option to upgrade to live Gemini AI via Firebase AI Logic).
- **Profile, Settings & Admin Dashboard**: Bookmarked facilities, search history, dark mode toggle, notification/route preferences, and a role-protected Admin Dashboard with full Create/Read/Update/Delete operations persisted in Room SQLite.

## Project Structure
- `app/src/main/java/com/example/MainActivity.kt` — App shell & adaptive NavigationBar / NavigationRail routing.
- `app/src/main/java/com/example/viewmodel/CampusViewModel.kt` — MVVM state holder & role-protected CRUD logic.
- `app/src/main/java/com/example/data/local/` — Room entities, DAO, database singleton, repository, and sample REVA blueprint seed data.
- `app/src/main/java/com/example/data/routing/CampusRouteEngine.kt` — Campus road graph & Dijkstra pathfinder.
- `app/src/main/java/com/example/data/i18n/AppStrings.kt` — Multilingual strings and visitor guides (EN, KN, TE, HI).
- `app/src/main/java/com/example/data/ai/AiFaqRepository.kt` — Grounded FAQ assistant repository interface & sample implementation.
- `app/src/main/java/com/example/ui/screens/` — Auth, Home, Map, Discover, Details, FAQ Assistant, Profile, and Admin screens.

## Build & Run
1. Open the project in Android Studio (AGP 9 / Kotlin / Jetpack Compose) or run via Gradle:
   ```bash
   gradle :app:assembleDebug
   ```
2. Run unit tests:
   ```bash
   gradle :app:testDebugUnitTest
   ```
3. To connect live Gemini AI answers and cloud sync in the future, enable Firebase in AI Studio to provision Firebase AI Logic and Cloud Firestore.

> **Note on Sample Data:** Campus schedules, contact placeholders, and event listings are labeled as sample data. Always verify official admissions, academic calendars, and university notices directly with REVA University (`reva.edu.in`).
