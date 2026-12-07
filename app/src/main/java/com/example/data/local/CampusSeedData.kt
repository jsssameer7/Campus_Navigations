package com.example.data.local

import java.security.MessageDigest

object CampusCategories {
    const val ALL = "All"
    const val LIBRARY = "Library"
    const val LABORATORIES = "Laboratories"
    const val CLASSROOMS = "Classrooms"
    const val CAFETERIA = "Cafeteria"
    const val AUDITORIUM = "Auditorium"
    const val ADMIN = "Administrative Office"
    const val SPORTS = "Sports Facilities"
    const val PARKING = "Parking"
    const val HOSTELS = "Hostels"
    const val DEPARTMENTS = "Departments"
    const val MEDICAL = "Medical"
    const val SHOPPING = "Shopping"
    const val GARDEN = "Garden"

    val quickFilterOrder = listOf(
        LIBRARY,
        DEPARTMENTS,
        LABORATORIES,
        CLASSROOMS,
        CAFETERIA,
        MEDICAL,
        SHOPPING,
        GARDEN,
        AUDITORIUM,
        ADMIN,
        SPORTS,
        HOSTELS,
        PARKING
    )
}

object CampusEventCategories {
    const val ALL = "All"
    const val RUNNING_NOW = "Running Now"
    const val SPORTS_EVENT = "Sports Event"
    const val HACKATHONS = "Hackathons"
    const val CULTURE_PROGRAMS = "Culture Programs"
    const val COLLEGE_EVENTS = "College Events"
    const val CAMPUS_EVENTS = "Campus Events"
    const val BRAND_EVENTS = "Brand Events"

    val adminEventCategories = listOf(
        SPORTS_EVENT,
        HACKATHONS,
        CULTURE_PROGRAMS,
        COLLEGE_EVENTS,
        CAMPUS_EVENTS,
        BRAND_EVENTS
    )

    val filterChips = listOf(
        ALL,
        RUNNING_NOW,
        SPORTS_EVENT,
        HACKATHONS,
        CULTURE_PROGRAMS,
        COLLEGE_EVENTS,
        CAMPUS_EVENTS,
        BRAND_EVENTS
    )
}

object CampusSeedData {

    const val CAMPUS_NAME = "REVA University"
    const val CAMPUS_ADDRESS = "Rukmini Knowledge Park, Yelahanka, Bengaluru, Karnataka 560064, India"

    fun hashPassword(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    val defaultUsers = listOf(
        LocalUserEntity(
            email = "admin@reva.edu.in",
            fullName = "Campus Admin (Demo)",
            passwordHash = hashPassword("admin123"),
            role = "ADMIN",
            languageCode = "en"
        ),
        LocalUserEntity(
            email = "student@reva.edu.in",
            fullName = "Aarav Sharma (Sample Student)",
            passwordHash = hashPassword("student123"),
            role = "STUDENT",
            languageCode = "en"
        )
    )

    // Coordinates mapped to updated REVA_University_Campus_Blueprint (1199x1312, normalized 0f..1f) + provided GPS lat/lng
    val facilities = listOf(
        FacilityEntity(
            id = "fac_admin_office",
            name = "Administration Block",
            category = CampusCategories.ADMIN,
            building = "Administration Block (LOC001)",
            locationLabel = "North Entrance Plaza • $CAMPUS_ADDRESS",
            description = "Central university Administration Block housing admissions counseling, registrar services, fee desk, ID card issuance, and official university verification.",
            operatingHours = "Sample: Mon–Fri 9:00 AM – 5:00 PM, Sat 9:00 AM – 1:00 PM",
            amenitiesCsv = "Admissions Helpdesk|Registrar Office|Waiting Lounge|Document Counter",
            mapX = 0.185f,
            mapY = 0.148f,
            latitude = 13.114092,
            longitude = 77.634993,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_vivekananda_block",
            name = "Swami Vivekananda Block",
            category = CampusCategories.DEPARTMENTS,
            building = "Swami Vivekananda Block (LOC007)",
            locationLabel = "West Academic Corridor • Mid-South Wing",
            description = "Major academic building hosting lecture halls, faculty chambers, seminar rooms, and undergraduate/postgraduate classrooms.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 5:30 PM",
            amenitiesCsv = "Smart Classrooms|Seminar Halls|Faculty Cabins|Wi-Fi Enabled|Elevators",
            mapX = 0.175f,
            mapY = 0.556f,
            latitude = 13.114836,
            longitude = 77.634780,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_health_centre",
            name = "Health Centre",
            category = CampusCategories.MEDICAL,
            building = "Campus Medical & Wellness Centre (LOC002)",
            locationLabel = "Central Campus Courtyard Pavilion",
            description = "On-campus Health Centre providing first aid, medical consultation, student wellness support, and emergency care coordination.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 6:00 PM (Emergency First Aid)",
            amenitiesCsv = "First Aid|Medical Consultation|Observation Beds|Pharmacy Desk",
            mapX = 0.362f,
            mapY = 0.520f,
            latitude = 13.115515,
            longitude = 77.635643,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_brand_store",
            name = "Brand Store",
            category = CampusCategories.SHOPPING,
            building = "REVA Campus Store & Stationery (LOC003)",
            locationLabel = "North Promenade near Parking & Bus Stop",
            description = "Official university Brand Store offering REVA merchandise, apparel, textbooks, stationery, and student essentials.",
            operatingHours = "Sample: Mon–Sat 9:00 AM – 5:30 PM",
            amenitiesCsv = "University Merchandise|Books & Stationery|Digital Payments",
            mapX = 0.408f,
            mapY = 0.125f,
            latitude = 13.115808,
            longitude = 77.635829,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_boys_news_centre",
            name = "Boys News Centre",
            category = CampusCategories.HOSTELS,
            building = "Boys Hostel Utility & News Centre (LOC004)",
            locationLabel = "Central-East Hostel Residential Zone",
            description = "Residential student utility hub near the boys hostels providing newspapers, periodicals, quick snacks, and daily essentials.",
            operatingHours = "Sample: 7:00 AM – 9:00 PM",
            amenitiesCsv = "Hostel Utility Counter|Newspapers & Print|Daily Essentials",
            mapX = 0.625f,
            mapY = 0.516f,
            latitude = 13.114929,
            longitude = 77.636279,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_admin_garden",
            name = "Administration Garden",
            category = CampusCategories.GARDEN,
            building = "North Landscaped Garden (LOC005)",
            locationLabel = "North-Central Avenue above Central Green Park",
            description = "Serene landscaped campus garden offering shaded walkways, seating, and visitor waiting greenery.",
            operatingHours = "Sample: 6:00 AM – 8:30 PM",
            amenitiesCsv = "Landscaped Lawns|Shaded Seating|Pedestrian Walkways",
            mapX = 0.355f,
            mapY = 0.228f,
            latitude = 13.114369,
            longitude = 77.634468,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_cv_raman_block",
            name = "Sir CV Raman Block",
            category = CampusCategories.DEPARTMENTS,
            building = "Sir CV Raman Academic Block (LOC006)",
            locationLabel = "West Academic Corridor",
            description = "Dedicated academic block named after Nobel laureate Sir C.V. Raman housing engineering & science classrooms, laboratories, and department offices.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 5:30 PM",
            amenitiesCsv = "Lecture Classrooms|Department Labs|Faculty Offices|Wi-Fi",
            mapX = 0.175f,
            mapY = 0.368f,
            latitude = null,
            longitude = null,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_science_block",
            name = "Science Block",
            category = CampusCategories.DEPARTMENTS,
            building = "School of Applied Sciences (LOC009)",
            locationLabel = "West Avenue, South Academic Wing",
            description = "Academic building housing Physics, Chemistry, Biotechnology, Mathematics, and Life Sciences laboratories and lecture rooms.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 5:30 PM",
            amenitiesCsv = "Science Laboratories|Research Rooms|Smart Classrooms|Safety Gear",
            mapX = 0.175f,
            mapY = 0.608f,
            latitude = null,
            longitude = null,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_visvesvaraya_block",
            name = "Sir M Visvesvaraya Block",
            category = CampusCategories.DEPARTMENTS,
            building = "REVA University Visvesvaraya Block (LOC010)",
            locationLabel = "West Academic Boulevard",
            description = "Major engineering and technology block honoring Bharat Ratna Sir M. Visvesvaraya, equipped with lecture theatres, labs, and seminar spaces.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 5:30 PM",
            amenitiesCsv = "Lecture Theatres|Engineering Labs|Seminar Rooms|Accessible Ramps",
            mapX = 0.175f,
            mapY = 0.432f,
            latitude = null,
            longitude = null,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_main_gate",
            name = "Main Gate & Visitor Entrance",
            category = CampusCategories.ADMIN,
            building = "North-West Campus Entrance",
            locationLabel = "Belahalli Main Road, North-West Gate",
            description = "Primary gated entry to REVA University Bengaluru campus with security checkpost, visitor pass desk, and direct access to the northern avenue.",
            operatingHours = "24 Hours (Visitor Desk: Sample 8:00 AM – 6:00 PM)",
            amenitiesCsv = "Security Checkpost|Visitor Pass Desk|Campus Directory Signboard|Wheelchair Access",
            mapX = 0.082f,
            mapY = 0.125f,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_karnataka_atm",
            name = "Karnataka Bank ATM (REVA Campus)",
            category = CampusCategories.ADMIN,
            building = "Campus Banking & ATM Kiosk",
            locationLabel = "North Entrance Plaza, East of Main Gate",
            description = "24-hour banking and ATM kiosk near the Main Gate plaza serving students, staff, and campus visitors.",
            operatingHours = "24 Hours (ATM Access)",
            amenitiesCsv = "24/7 Cash Withdrawal|UPI & Card Services|Visitor Accessible",
            mapX = 0.185f,
            mapY = 0.098f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_bus_stop",
            name = "REVA Campus Bus Stop",
            category = CampusCategories.PARKING,
            building = "North Transit Bay",
            locationLabel = "North Avenue, North of Roundabout",
            description = "Designated university shuttle and commuter bus pick-up and drop-off zone located along the northern campus perimeter.",
            operatingHours = "Sample: 7:00 AM – 8:30 PM (Academic Days)",
            amenitiesCsv = "Shaded Waiting Shelter|Shuttle Boarding Bays|Accessible Ramp",
            mapX = 0.468f,
            mapY = 0.076f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_engineering",
            name = "School of Engineering & Technology",
            category = CampusCategories.DEPARTMENTS,
            building = "Engineering Block (West Wing)",
            locationLabel = "Belahalli Main Road Corridor, North Block",
            description = "Flagship academic block housing Computer Science, Electronics, Mechanical, Civil, and interdisciplinary engineering classrooms and seminar halls.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 5:30 PM",
            amenitiesCsv = "Smart Classrooms|Computing Labs|Faculty Cabins|Wi-Fi Enabled|Elevators",
            mapX = 0.175f,
            mapY = 0.245f,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_labs",
            name = "Innovation & Research Laboratories",
            category = CampusCategories.LABORATORIES,
            building = "Engineering Atrium & Labs Wing",
            locationLabel = "West Avenue, Engineering Corridor",
            description = "Dedicated hands-on engineering, AI & robotics, IoT, electronics, and prototyping laboratories supporting undergraduate and postgraduate projects.",
            operatingHours = "Sample: Mon–Sat 9:00 AM – 5:00 PM",
            amenitiesCsv = "AI & Computing Workstations|Robotics Workbench|IoT Kits|Safety Stations",
            mapX = 0.175f,
            mapY = 0.305f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_reva_library_west",
            name = "REVA Library (West Academic Wing)",
            category = CampusCategories.LIBRARY,
            building = "Academic Reference Library",
            locationLabel = "West Academic Corridor, South of Visvesvaraya Block",
            description = "Dedicated academic reference library wing serving the engineering and management corridor with study desks and course textbooks.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 7:00 PM",
            amenitiesCsv = "Reference Textbooks|Quiet Study Desks|Wi-Fi|Academic Journals",
            mapX = 0.175f,
            mapY = 0.498f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_corporate_academy",
            name = "REVA Academy for Corporate Excellence",
            category = CampusCategories.DEPARTMENTS,
            building = "RACE Executive Education Wing",
            locationLabel = "West Avenue, South-West Corner",
            description = "Specialized executive education and industry-integrated postgraduate center hosting corporate leadership workshops and analytics cohorts.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 6:00 PM",
            amenitiesCsv = "Executive Classrooms|Boardroom Lounge|Industry Collaboration Zone|Wi-Fi",
            mapX = 0.175f,
            mapY = 0.658f,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_reva_tanaga",
            name = "REVA Tanaga",
            category = CampusCategories.CLASSROOMS,
            building = "South-West Academic Complex",
            locationLabel = "South-West Campus near Landscaped Garden",
            description = "Modern multi-disciplinary academic complex featuring studio classrooms, seminar suites, and landscaped north courtyard.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 5:30 PM",
            amenitiesCsv = "Studio Classrooms|Landscaped Courtyard|Accessible Ramps|Wi-Fi",
            mapX = 0.200f,
            mapY = 0.842f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_management",
            name = "School of Management Studies",
            category = CampusCategories.DEPARTMENTS,
            building = "Management Complex (South-Central North Wing)",
            locationLabel = "South-Central Boulevard, East of Library",
            description = "Home to MBA, BBA, and executive leadership programs featuring case-study lecture theatres, discussion pods, and placement rooms.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 5:30 PM",
            amenitiesCsv = "Case-Study Lecture Halls|Placement Lounge|Conference Rooms|Wi-Fi",
            mapX = 0.535f,
            mapY = 0.748f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_commerce",
            name = "School of Commerce & Economics",
            category = CampusCategories.DEPARTMENTS,
            building = "Commerce Complex (South-Central South Wing)",
            locationLabel = "South-Central Boulevard, East of REVA NEST",
            description = "Academic building dedicated to Commerce, Accounting, Finance, and Economics studies with modern classrooms and analytics labs.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 5:00 PM",
            amenitiesCsv = "Lecture Classrooms|Finance Lab|Student Common Area|Water Coolers",
            mapX = 0.535f,
            mapY = 0.818f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_central_park",
            name = "Central Green Park",
            category = CampusCategories.GARDEN,
            building = "Central Campus Lawn",
            locationLabel = "Heart of Campus, East of Engineering Block",
            description = "Lush landscaped green lawn and shaded walking plaza connecting the academic blocks, hostels, and student gathering areas.",
            operatingHours = "Sample: 6:00 AM – 8:30 PM",
            amenitiesCsv = "Shaded Walkways|Outdoor Seating|Landscaped Gardens|Wi-Fi Zone",
            mapX = 0.355f,
            mapY = 0.340f,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_amphitheatre",
            name = "Open Amphitheatre",
            category = CampusCategories.AUDITORIUM,
            building = "Central Cultural Plaza",
            locationLabel = "South Edge of Central Courtyard",
            description = "Tiered open-air performance amphitheatre used for cultural festivals, orientation welcomes, music evenings, and student club showcases.",
            operatingHours = "Open for Scheduled Events & Daytime Access",
            amenitiesCsv = "Tiered Stone Seating|Stage Acoustic Backdrop|Evening Lighting",
            mapX = 0.362f,
            mapY = 0.600f,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_cafeteria",
            name = "Food Court",
            category = CampusCategories.CAFETERIA,
            building = "Central Food Court & Cafeteria (LOC012)",
            locationLabel = "Between Open Amphitheatre & Library Road",
            description = "Multi-cuisine student Food Court and coffee kiosks offering South Indian, North Indian, snacks, and beverages (sample listing).",
            operatingHours = "Sample: 7:30 AM – 8:00 PM",
            amenitiesCsv = "Indoor & Outdoor Seating|Multi-Cuisine Counters|Coffee Kiosk|Digital Payments",
            mapX = 0.362f,
            mapY = 0.665f,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_library",
            name = "Central Library",
            category = CampusCategories.LIBRARY,
            building = "Knowledge Resource Centre (LOC008)",
            locationLabel = "South-Central Boulevard, North of REVA NEST",
            description = "Multi-level university Central Library offering print collections, digital e-journals, quiet reading halls, group study rooms, and research terminals.",
            operatingHours = "Sample: Mon–Sat 8:00 AM – 8:00 PM (Verify exam extensions)",
            amenitiesCsv = "Silent Reading Zones|Digital Repository PCs|Group Discussion Rooms|Book Issue Desk|AC",
            mapX = 0.368f,
            mapY = 0.752f,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_reva_nest",
            name = "REVA NEST – Business Incubator",
            category = CampusCategories.LABORATORIES,
            building = "Innovation & Startup Centre",
            locationLabel = "Directly South of Central Library",
            description = "Technology business incubator nurturing student startups, entrepreneurship mentorship, co-working desks, and prototype demo sessions.",
            operatingHours = "Sample: Mon–Sat 9:00 AM – 6:00 PM",
            amenitiesCsv = "Co-Working Pods|Startup Pitch Room|Mentorship Desk|High-Speed Fiber",
            mapX = 0.378f,
            mapY = 0.842f,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_additional_academic",
            name = "Academic Block (Additional)",
            category = CampusCategories.CLASSROOMS,
            building = "South-West Garden Annex",
            locationLabel = "North of REVA Tanaga along South Boulevard",
            description = "Additional multi-disciplinary classroom and tutorial pavilion hosting foundation courses, examination halls, and visiting lectures.",
            operatingHours = "Sample: Mon–Sat 8:30 AM – 5:30 PM",
            amenitiesCsv = "Smart Lecture Rooms|Examination Halls|Restrooms|Accessible Ramps",
            mapX = 0.175f,
            mapY = 0.748f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_parking",
            name = "Main Gate & Visitor Parking",
            category = CampusCategories.PARKING,
            building = "North Campus Parking Plaza (Manashvi Das)",
            locationLabel = "East of Main Gate along North Avenue",
            description = "Organized two-wheeler and four-wheeler parking area for campus visitors, faculty, and registered student vehicles.",
            operatingHours = "Sample: 6:30 AM – 9:00 PM",
            amenitiesCsv = "Visitor 4-Wheeler Slots|2-Wheeler Zone|Security Patrol|EV Charging (Sample)",
            mapX = 0.338f,
            mapY = 0.125f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_sports_ground",
            name = "Sports Ground (Cricket / Football)",
            category = CampusCategories.SPORTS,
            building = "North-East Stadium Oval",
            locationLabel = "North-East Quadrant",
            description = "Expansive full-size outdoor oval stadium for inter-university cricket, football, athletics track practice, and morning fitness.",
            operatingHours = "Sample: 6:00 AM – 7:00 PM",
            amenitiesCsv = "Cricket Pitch|Football Turf|Athletics Track|Spectator Perimeter",
            mapX = 0.610f,
            mapY = 0.248f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_volleyball_court",
            name = "Reva Volleyball Court",
            category = CampusCategories.SPORTS,
            building = "East Sports Courts Zone (North)",
            locationLabel = "Far East Perimeter, East of Cricket Ground",
            description = "Dedicated twin outdoor volleyball courts for inter-departmental tournaments and evening varsity practice.",
            operatingHours = "Sample: 6:00 AM – 7:30 PM",
            amenitiesCsv = "Twin Volleyball Courts|Perimeter Netting|Floodlights",
            mapX = 0.828f,
            mapY = 0.205f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_basketball_court",
            name = "Reva Basketball Court",
            category = CampusCategories.SPORTS,
            building = "East Sports Courts Zone (Middle)",
            locationLabel = "Far East Perimeter, South of Volleyball Court",
            description = "Full-size regulation outdoor basketball court with spectator seating and evening lighting.",
            operatingHours = "Sample: 6:00 AM – 8:00 PM",
            amenitiesCsv = "Regulation Court|Glass Backboards|Floodlights|Spectator Benches",
            mapX = 0.848f,
            mapY = 0.292f,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_playground",
            name = "REVA Playground",
            category = CampusCategories.SPORTS,
            building = "East Recreation Ground (LOC011)",
            locationLabel = "Far East Sports Zone, South of Basketball Court",
            description = "Multi-sport outdoor play ground and futsal/training turf supporting recreational student athletics and practice.",
            operatingHours = "Sample: 6:00 AM – 7:30 PM",
            amenitiesCsv = "Multi-Sport Turf|Goal Posts|Floodlights|Drinking Water",
            mapX = 0.848f,
            mapY = 0.368f,
            isPopular = true
        ),
        FacilityEntity(
            id = "fac_boys_hostel_1",
            name = "Boys Hostel 1",
            category = CampusCategories.HOSTELS,
            building = "Residential Block B1",
            locationLabel = "Central-East Residential Zone (North)",
            description = "On-campus men's residential hall with mess dining access, 24/7 security, Wi-Fi, and study lounges.",
            operatingHours = "24 Hours (Resident Access Only)",
            amenitiesCsv = "24/7 Security|Wi-Fi|Dining Mess|Laundry Service|Study Lounge",
            mapX = 0.550f,
            mapY = 0.476f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_boys_hostel_2",
            name = "Boys Hostel 2",
            category = CampusCategories.HOSTELS,
            building = "Residential Block B2",
            locationLabel = "Central-East Residential Zone (Middle)",
            description = "On-campus men's residential hall located directly between Boys Hostel 1 and Girls Hostel with landscaped courtyards.",
            operatingHours = "24 Hours (Resident Access Only)",
            amenitiesCsv = "24/7 Security|Courtyard Seating|Wi-Fi|Indoor Recreation",
            mapX = 0.550f,
            mapY = 0.558f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_girls_hostel",
            name = "Girls Hostel",
            category = CampusCategories.HOSTELS,
            building = "Residential Block G1",
            locationLabel = "Central-East Residential Zone (South)",
            description = "Dedicated on-campus women's residence with biometric access, warden office, dining facility, and proximity to the Central Library.",
            operatingHours = "24 Hours (Resident Access Only)",
            amenitiesCsv = "Biometric Entry|Warden Desk|Wi-Fi|Dining Hall|Common Study Room",
            mapX = 0.550f,
            mapY = 0.648f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_faculty_quarters",
            name = "Faculty Quarters",
            category = CampusCategories.HOSTELS,
            building = "East Residential Enclave",
            locationLabel = "East Campus Perimeter",
            description = "Residential enclave for REVA University faculty and staff families along the serene eastern green corridor.",
            operatingHours = "Private Residential Zone",
            amenitiesCsv = "Family Residences|Green Walkways|Dedicated Parking",
            mapX = 0.735f,
            mapY = 0.578f,
            isPopular = false
        ),
        FacilityEntity(
            id = "fac_stanza_zagreb",
            name = "Stanza Living Zagreb House",
            category = CampusCategories.HOSTELS,
            building = "South-East Student Residence",
            locationLabel = "South-East Campus Green Belt",
            description = "Modern student residence hall in the south-east green enclave featuring furnished rooms, dining lounge, and landscaped garden access.",
            operatingHours = "24 Hours (Resident Access Only)",
            amenitiesCsv = "Furnished Rooms|24/7 Security|Dining Lounge|High-Speed Wi-Fi",
            mapX = 0.672f,
            mapY = 0.825f,
            isPopular = false
        )
    )

    val departments = listOf(
        DepartmentEntity(
            id = "dept_cse",
            name = "School of Computer Science & Engineering",
            schoolBlock = "School of Engineering & Technology",
            description = "Focuses on software systems, artificial intelligence, cloud computing, cybersecurity, and data science with modern laboratory infrastructure (sample overview).",
            coursesCsv = "B.Tech in Computer Science & Engineering|B.Tech in AI & Data Science|M.Tech in Computer Science|Ph.D. Research Program",
            facultyCsv = "Program Coordinator (Contact Dept Office)|AI & Systems Lab Lead (Sample)|Student Mentor Desk (Sample)",
            buildingLocation = "Engineering Block, Levels 1–3, West Avenue",
            contactInfo = "Verify official email & phone via reva.edu.in or Main Admin Office",
            facilityId = "fac_engineering"
        ),
        DepartmentEntity(
            id = "dept_ece_mech",
            name = "School of Electronics, Electrical & Mechanical Engg.",
            schoolBlock = "School of Engineering & Technology",
            description = "Interdisciplinary engineering programs emphasizing embedded systems, VLSI, robotics, automation, and sustainable mechanical design (sample overview).",
            coursesCsv = "B.Tech in Electronics & Communication|B.Tech in Mechanical Engineering|B.Tech in Robotics & Mechatronics|B.Tech in Civil Engineering",
            facultyCsv = "Head of Engineering Labs (Sample)|Embedded Systems Advisor (Sample)|Academic Counselor (Sample)",
            buildingLocation = "Engineering Block & Innovation Labs Wing, West Avenue",
            contactInfo = "Verify official contact via reva.edu.in or Engineering Block Reception",
            facilityId = "fac_labs"
        ),
        DepartmentEntity(
            id = "dept_mgmt",
            name = "School of Management Studies",
            schoolBlock = "Management Block",
            description = "Prepares future business leaders across Finance, Marketing, Human Resources, Operations, and Business Analytics through industry case studies (sample overview).",
            coursesCsv = "BBA (Honors)|BBA in Business Analytics|MBA (Dual Specialization)|Executive Management Programs",
            facultyCsv = "MBA Program Desk (Sample)|Corporate Relations Coordinator (Sample)|Student Placement Advisor (Sample)",
            buildingLocation = "Management Block, Central West Avenue",
            contactInfo = "Verify official contact via reva.edu.in or Management Block Helpdesk",
            facilityId = "fac_management"
        ),
        DepartmentEntity(
            id = "dept_commerce",
            name = "School of Commerce & Economics",
            schoolBlock = "Commerce Block",
            description = "Offers rigorous programs in accounting, corporate finance, taxation, global trade, and quantitative economics (sample overview).",
            coursesCsv = "B.Com (Honors)|B.Com in Accounting & Finance|M.Com|B.A. / M.A. Economics (Sample)",
            facultyCsv = "Commerce Faculty Office (Sample)|Economics Seminar Coordinator (Sample)",
            buildingLocation = "Commerce Block, South-West Avenue",
            contactInfo = "Verify official contact via reva.edu.in or Commerce Block Desk",
            facilityId = "fac_commerce"
        ),
        DepartmentEntity(
            id = "dept_nest",
            name = "REVA NEST – Innovation & Entrepreneurship",
            schoolBlock = "REVA NEST Centre",
            description = "University startup incubator supporting student founders with prototyping grants, IP guidance, mentor hours, and pitch days (sample overview).",
            coursesCsv = "Startup Incubation Cohort|Design Thinking & Venture Workshop|IP & Patent Filing Clinic",
            facultyCsv = "Incubation Manager Desk (Sample)|Entrepreneurship Mentor Panel (Sample)",
            buildingLocation = "REVA NEST Building, directly south of Central Library",
            contactInfo = "Visit REVA NEST Reception or check reva.edu.in for verified details",
            facilityId = "fac_reva_nest"
        )
    )

    val faqs = listOf(
        FaqEntity(
            id = "faq_admissions",
            category = "Admissions",
            question = "How do I inquire about admissions at REVA University?",
            answer = "Prospective students and parents can visit the Administrative & Admissions Office near the Main Gate (North Entrance Plaza) for campus tours and counseling. For official eligibility criteria, entrance exams, and fee schedules, please verify directly on the official REVA University website (reva.edu.in) or with the Admissions Office.",
            keywords = "admission apply entrance eligibility fee counseling join"
        ),
        FaqEntity(
            id = "faq_library",
            category = "Library",
            question = "Where is the Central Library and what facilities are available?",
            answer = "The Central Library is located along the South-Central Boulevard, just south of the Open Amphitheatre and directly north of REVA NEST. Sample facilities include print collections, quiet reading rooms, digital e-journal terminals, and group study zones. Check the Library noticeboard for verified semester and exam hours.",
            keywords = "library books reading study timings open close borrow"
        ),
        FaqEntity(
            id = "faq_timings",
            category = "Campus Timings",
            question = "What are typical campus and office timings?",
            answer = "As sample reference hours, academic blocks generally operate Monday through Saturday between 8:30 AM and 5:30 PM, and administrative offices typically run 9:00 AM to 5:00 PM on weekdays. Exact schedules vary by school and academic calendar—please confirm with your respective department office.",
            keywords = "timing hours open close schedule saturday sunday office"
        ),
        FaqEntity(
            id = "faq_departments",
            category = "Departments",
            question = "Where are the Engineering, Management, and Commerce schools located?",
            answer = "School of Engineering & Technology, Sir M Visvesvaraya Block, and REVA Academy for Corporate Excellence line the Belahalli Main Road western academic corridor, with REVA Tanaga in the south-west and Management & Commerce wings east of the Central Library. Use the Map tab to compute walking routes between them.",
            keywords = "department engineering management commerce school block building where"
        ),
        FaqEntity(
            id = "faq_exams",
            category = "Examinations",
            question = "Where can I find examination halls and exam schedules?",
            answer = "Examinations are typically conducted across the Engineering, Management, Commerce, and Additional Academic Blocks. Official hall seating charts, admit card guidelines, and exam timetables are issued exclusively by the Controller of Examinations—please check the official university student portal or department noticeboard.",
            keywords = "exam examination hall ticket timetable result controller grades"
        ),
        FaqEntity(
            id = "faq_hostels",
            category = "Facilities",
            question = "Where are the campus hostels and sports facilities?",
            answer = "Boys Hostel 1, Boys Hostel 2, and Girls Hostel sit in the central-east residential zone between the Open Amphitheatre and Faculty Quarters, with Stanza Living Zagreb House in the south-east green enclave. The Sports Ground (Cricket/Football) is in the north-east alongside Reva Volleyball Court, Reva Basketball Court, and REVA Playground on the eastern sports perimeter.",
            keywords = "hostel boys girls accommodation room sports cricket football basketball volleyball gym"
        ),
        FaqEntity(
            id = "faq_student_services",
            category = "Student Services",
            question = "How do visitors and students get help, shuttle buses, or Wi-Fi access?",
            answer = "Visitors register at the Main Gate security desk. The Campus Bus Stop sits east of the Main Gate roundabout. For student ID cards, official Wi-Fi credentials, or grievance redressal, please contact the Administrative Office or your School's Student Services coordinator.",
            keywords = "bus shuttle transport wifi id card helpdesk visitor parking cafeteria food"
        )
    )

    val announcements = listOf(
        AnnouncementEntity(
            id = "ann_orientation",
            title = "New Student Campus Orientation Tour (Sample)",
            category = CampusEventCategories.CAMPUS_EVENTS,
            summary = "Guided walking tour covering Engineering Block, Central Library, and REVA NEST.",
            details = "Welcome to REVA University! Join student ambassadors at the Open Amphitheatre for an interactive walking tour across the western academic corridor, Central Library, and REVA NEST Business Incubator. Note: This is a sample campus event entry—verify official dates on the university noticeboard.",
            dateLabel = "Today • Live",
            timeLabel = "10:00 AM – 12:00 PM",
            locationName = "Open Amphitheatre",
            facilityId = "fac_amphitheatre",
            isFeatured = true,
            mapX = 0.362f,
            mapY = 0.600f,
            isRunningNow = true
        ),
        AnnouncementEntity(
            id = "ann_nest_pitch",
            title = "REVA NEST 24-Hr AI & Startup Hackathon (Sample)",
            category = CampusEventCategories.HACKATHONS,
            summary = "Student teams build rapid prototypes and pitch tech solutions to mentors at REVA NEST.",
            details = "Discover student-led innovation at REVA NEST Business Incubator just south of the Central Library. Open to all schools for demo exploration and mentoring. Sample event listing.",
            dateLabel = "Today • Live",
            timeLabel = "2:00 PM – 5:00 PM",
            locationName = "REVA NEST – Business Incubator",
            facilityId = "fac_reva_nest",
            isFeatured = true,
            mapX = 0.378f,
            mapY = 0.842f,
            isRunningNow = true
        ),
        AnnouncementEntity(
            id = "ann_culture_fest",
            title = "REVA Kala Utsav Cultural Evening (Sample)",
            category = CampusEventCategories.CULTURE_PROGRAMS,
            summary = "Classical dance, acoustic music bands, and student theatre showcase under the stars.",
            details = "Evening cultural celebration hosted by student arts and music clubs at the Open Amphitheatre. Sample program entry.",
            dateLabel = "Friday",
            timeLabel = "5:30 PM – 8:30 PM",
            locationName = "Open Amphitheatre",
            facilityId = "fac_amphitheatre",
            isFeatured = true,
            mapX = 0.362f,
            mapY = 0.600f,
            isRunningNow = false
        ),
        AnnouncementEntity(
            id = "ann_brand_expo",
            title = "REVA Brand Store & Merch Pop-Up Showcase (Sample)",
            category = CampusEventCategories.BRAND_EVENTS,
            summary = "Official university apparel launch, alumni merchandise booth, and campus photo wall.",
            details = "Visit the REVA Brand Store & Innovation Plaza near North Entrance Avenue for official university merchandise showcases and campus partner booths.",
            dateLabel = "This Week",
            timeLabel = "10:30 AM – 4:30 PM",
            locationName = "Brand Store",
            facilityId = "fac_brand_store",
            isFeatured = false,
            mapX = 0.258f,
            mapY = 0.145f,
            isRunningNow = false
        ),
        AnnouncementEntity(
            id = "ann_library_workshop",
            title = "Annual Research & E-Journal Colloquium (Sample)",
            category = CampusEventCategories.COLLEGE_EVENTS,
            summary = "Learn how to search academic databases, citation tools, and thesis archives.",
            details = "Hosted at the Central Library Knowledge Resource Centre. Recommended for first-year undergraduates and postgraduate researchers. Check the library desk for official registration.",
            dateLabel = "This Week",
            timeLabel = "11:30 AM – 1:00 PM",
            locationName = "Central Library",
            facilityId = "fac_library",
            isFeatured = false,
            mapX = 0.368f,
            mapY = 0.752f,
            isRunningNow = false
        ),
        AnnouncementEntity(
            id = "ann_sports_meet",
            title = "Inter-School Football & Athletics Trials (Sample)",
            category = CampusEventCategories.SPORTS_EVENT,
            summary = "Open student fitness and squad selection trials at the North-East Oval.",
            details = "Report in athletic attire at the Sports Ground (Cricket / Football) pavilion. Bring your valid REVA student ID. Sample announcement.",
            dateLabel = "Weekend",
            timeLabel = "7:00 AM – 9:30 AM",
            locationName = "Sports Ground (Cricket / Football)",
            facilityId = "fac_sports_ground",
            isFeatured = true,
            mapX = 0.610f,
            mapY = 0.248f,
            isRunningNow = false
        )
    )

    val constructionZones = listOf(
        ConstructionZoneEntity(
            id = "con_north_utility",
            title = "West Academic Walkway Resurfacing (Sample)",
            description = "Paving and shaded canopy installation along the west academic pedestrian lane. Use Central Green Park trail as an alternate walkway.",
            severity = "CAUTION",
            mapX = 0.262f,
            mapY = 0.340f,
            expectedEndDate = "Sample: Ongoing Maintenance",
            isActive = true
        ),
        ConstructionZoneEntity(
            id = "con_south_courtyard",
            title = "South Courtyard Drainage & Ramp Upgrade (Sample)",
            description = "Temporary pedestrian detour near South Knowledge Boulevard east of REVA NEST while accessible ramps are upgraded.",
            severity = "DETOUR",
            mapX = 0.450f,
            mapY = 0.785f,
            expectedEndDate = "Sample: This Month",
            isActive = true
        )
    )

    val campusPhotos = listOf(
        CampusPhotoEntity(
            id = "photo_main_gate",
            title = "REVA Main Gate Entrance Dome",
            caption = "Illuminated spherical glass entrance dome along Belahalli Main Road at the North-West campus entry.",
            facilityId = "fac_main_gate",
            placeName = "Main Gate & Visitor Entrance",
            mapX = 0.082f,
            mapY = 0.125f,
            drawableName = "campus_photo_main_gate",
            createdAt = 1400L
        ),
        CampusPhotoEntity(
            id = "photo_admin_block",
            title = "Administrative Block & Garden",
            caption = "Front facade of the Administration Block overlooking manicured lawns and Admission & Registrar counters.",
            facilityId = "fac_admin_office",
            placeName = "Administration Block (LOC001)",
            mapX = 0.185f,
            mapY = 0.148f,
            drawableName = "campus_photo_admin_block",
            createdAt = 1300L
        ),
        CampusPhotoEntity(
            id = "photo_aerial_sunset",
            title = "REVA University Sunset Aerial View",
            caption = "Golden-hour aerial perspective overlooking the main academic corridor and lush green Yelahanka campus.",
            facilityId = "fac_engineering",
            placeName = "School of Engineering & Technology",
            mapX = 0.175f,
            mapY = 0.245f,
            drawableName = "campus_photo_aerial_sunset",
            createdAt = 1200L
        ),
        CampusPhotoEntity(
            id = "photo_eng_atrium",
            title = "Engineering Block Grand Atrium",
            caption = "Iconic multi-level skylit staircase atrium inside the Engineering & Innovation complex.",
            facilityId = "fac_labs",
            placeName = "Innovation & Research Laboratories",
            mapX = 0.175f,
            mapY = 0.305f,
            drawableName = "campus_photo_eng_atrium",
            createdAt = 1100L
        ),
        CampusPhotoEntity(
            id = "photo_cv_raman",
            title = "Sir C. V. Raman Block",
            caption = "Aerial courtyard view of Sir C. V. Raman Block housing engineering & science classrooms and labs.",
            facilityId = "fac_cv_raman_block",
            placeName = "Sir CV Raman Block (LOC006)",
            mapX = 0.175f,
            mapY = 0.368f,
            drawableName = "campus_photo_cv_raman",
            createdAt = 1000L
        ),
        CampusPhotoEntity(
            id = "photo_visvesvaraya",
            title = "Sir M. Visvesvaraya Block",
            caption = "Front colonnade facade of Sir M. Visvesvaraya Block along the western academic corridor.",
            facilityId = "fac_visvesvaraya_block",
            placeName = "Sir M Visvesvaraya Block (LOC010)",
            mapX = 0.175f,
            mapY = 0.432f,
            drawableName = "campus_photo_visvesvaraya",
            createdAt = 900L
        ),
        CampusPhotoEntity(
            id = "photo_vivekananda_day",
            title = "Swami Vivekananda Block — Courtyard",
            caption = "Daytime quadrangle perspective of Swami Vivekananda Block and landscaped student walkway.",
            facilityId = "fac_vivekananda_block",
            placeName = "Swami Vivekananda Block (LOC007)",
            mapX = 0.195f,
            mapY = 0.562f,
            drawableName = "campus_photo_vivekananda_day",
            createdAt = 800L
        ),
        CampusPhotoEntity(
            id = "photo_vivekananda_sunset",
            title = "Swami Vivekananda Block — Sunset",
            caption = "Evening view of the Swami Vivekananda Block entrance dome beside the central lawn.",
            facilityId = "fac_vivekananda_block",
            placeName = "Swami Vivekananda Block (LOC007)",
            mapX = 0.175f,
            mapY = 0.556f,
            drawableName = "campus_photo_vivekananda_sunset",
            createdAt = 700L
        ),
        CampusPhotoEntity(
            id = "photo_science_block",
            title = "Science Block",
            caption = "School of Applied Sciences porch and classrooms housing Physics, Chemistry, and Life Sciences.",
            facilityId = "fac_science_block",
            placeName = "Science Block (LOC009)",
            mapX = 0.175f,
            mapY = 0.608f,
            drawableName = "campus_photo_science_block",
            createdAt = 600L
        ),
        CampusPhotoEntity(
            id = "photo_central_library",
            title = "Central Library Dome",
            caption = "Knowledge Resource Centre and domed reading hall along South-Central Boulevard.",
            facilityId = "fac_library",
            placeName = "Central Library (LOC008)",
            mapX = 0.368f,
            mapY = 0.752f,
            drawableName = "campus_photo_central_library",
            createdAt = 500L
        ),
        CampusPhotoEntity(
            id = "photo_saugandhika",
            title = "REVA Saugandhika Open Amphitheatre",
            caption = "Tiered stone open-air amphitheatre for university cultural festivals, orientations, and showcases.",
            facilityId = "fac_amphitheatre",
            placeName = "Open Amphitheatre",
            mapX = 0.362f,
            mapY = 0.600f,
            drawableName = "campus_photo_saugandhika",
            createdAt = 400L
        ),
        CampusPhotoEntity(
            id = "photo_courtyard_panorama",
            title = "Central Lawn & Academic Panorama",
            caption = "Lush Central Green Park uniting Saugandhika Plaza with the western academic wings.",
            facilityId = "fac_central_park",
            placeName = "Central Green Park",
            mapX = 0.355f,
            mapY = 0.340f,
            drawableName = "campus_photo_courtyard_panorama",
            createdAt = 300L
        ),
        CampusPhotoEntity(
            id = "photo_campus_aerial",
            title = "REVA Campus & Sports Oval Aerial",
            caption = "Full campus aerial showing the Main Gate dome, Engineering wing, and North-East Sports Oval.",
            facilityId = "fac_sports_ground",
            placeName = "Sports Ground (Cricket / Football)",
            mapX = 0.610f,
            mapY = 0.248f,
            drawableName = "campus_photo_campus_aerial",
            createdAt = 200L
        ),
        CampusPhotoEntity(
            id = "photo_business_school",
            title = "REVA Business School",
            caption = "Management Studies building entrance hosting MBA, BBA, and executive seminar suites.",
            facilityId = "fac_management",
            placeName = "School of Management Studies",
            mapX = 0.535f,
            mapY = 0.748f,
            drawableName = "campus_photo_business_school",
            createdAt = 100L
        )
    )
}
