package com.example.data.i18n

enum class AppLanguage(val code: String, val nativeName: String, val shortLabel: String) {
    ENGLISH("en", "English", "EN"),
    KANNADA("kn", "ಕನ್ನಡ", "ಕನ್ನಡ"),
    TELUGU("te", "తెలుగు", "తెలుగు"),
    HINDI("hi", "हिन्दी", "हिन्दी");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

data class VisitorGuideSection(
    val title: String,
    val subtitle: String,
    val bullets: List<String>
)

data class LocalizedStrings(
    val appTitle: String,
    val universityName: String,
    val tagline: String,
    val welcomeTo: String,
    val navHome: String,
    val navMap: String,
    val navDiscover: String,
    val navFaq: String,
    val navProfile: String,
    val searchPlaceholder: String,
    val quickCategories: String,
    val popularLocations: String,
    val recentlySearched: String,
    val announcementsAndEvents: String,
    val exploreCampusMap: String,
    val openInteractiveBlueprint: String,
    val mapModeExplore: String,
    val mapModeRoutes: String,
    val routeFrom: String,
    val routeTo: String,
    val startNavigation: String,
    val endRoute: String,
    val stepByStepDirections: String,
    val facilitiesTab: String,
    val departmentsTab: String,
    val visitorGuideTab: String,
    val faqTitle: String,
    val faqPlaceholder: String,
    val profileMyInfo: String,
    val profileSaved: String,
    val profileSettings: String,
    val languageLabel: String,
    val bookmarkedFacilities: String,
    val searchHistory: String,
    val adminDashboard: String,
    val signIn: String,
    val register: String,
    val continueAsGuest: String,
    val logout: String,
    val navigateHere: String,
    val locateOnMap: String,
    val sampleDataNotice: String,
    val visitorGuideTitle: String,
    val visitorGuideSubtitle: String,
    val visitorSections: List<VisitorGuideSection>
)

object AppStringsProvider {
    fun get(language: AppLanguage): LocalizedStrings = when (language) {
        AppLanguage.ENGLISH -> LocalizedStrings(
            appTitle = "REVA Campus",
            universityName = "REVA University",
            tagline = "Find. Explore. Connect.",
            welcomeTo = "WELCOME TO",
            navHome = "Home",
            navMap = "Map",
            navDiscover = "Discover",
            navFaq = "FAQ AI",
            navProfile = "Profile",
            searchPlaceholder = "Search buildings, labs, library, hostels...",
            quickCategories = "Quick Categories",
            popularLocations = "Popular Campus Locations",
            recentlySearched = "Recently Searched",
            announcementsAndEvents = "Announcements & Events",
            exploreCampusMap = "Interactive Campus Blueprint",
            openInteractiveBlueprint = "Explore buildings, pins & walking routes",
            mapModeExplore = "Explore",
            mapModeRoutes = "Routes",
            routeFrom = "Starting point",
            routeTo = "Destination",
            startNavigation = "Start Route",
            endRoute = "End Route",
            stepByStepDirections = "Turn-by-Turn Directions",
            facilitiesTab = "Facilities",
            departmentsTab = "Departments",
            visitorGuideTab = "Visitor Guide",
            faqTitle = "REVA FAQ Assistant",
            faqPlaceholder = "Ask about admissions, library, timings, hostels...",
            profileMyInfo = "My Info",
            profileSaved = "Saved",
            profileSettings = "Settings",
            languageLabel = "Language / ಭಾಷೆ / భాష / भाषा",
            bookmarkedFacilities = "Bookmarked Locations",
            searchHistory = "Recent Searches",
            adminDashboard = "Admin Dashboard",
            signIn = "Sign In",
            register = "Create Account",
            continueAsGuest = "Continue as Visitor / Guest",
            logout = "Log Out",
            navigateHere = "Route Here",
            locateOnMap = "View on Map",
            sampleDataNotice = "Sample campus schedule & directory data — verify official details with REVA University.",
            visitorGuideTitle = "Multilingual Visitor Guide",
            visitorGuideSubtitle = "Essential REVA University Bengaluru campus guidance for new students, parents, and guests.",
            visitorSections = listOf(
                VisitorGuideSection(
                    title = "Campus Arrival & Main Gate",
                    subtitle = "Rukmini Knowledge Park, Kattigenahalli, Yelahanka, Bengaluru",
                    bullets = listOf(
                        "Enter via the Main Gate on the north-west Main Road; visitor registration desk is immediately inside.",
                        "The Campus Bus Stop sits just east of the Main Gate roundabout for university shuttles and public transit.",
                        "Visitor parking is designated near the Main Gate entrance road and south Academic Block."
                    )
                ),
                VisitorGuideSection(
                    title = "Academic & Innovation Corridor",
                    subtitle = "West Wing & South Knowledge Zone",
                    bullets = listOf(
                        "School of Engineering & Technology, School of Management Studies, and School of Commerce & Economics line the western avenue.",
                        "The Central Library and REVA NEST Business Incubator sit directly south of the Open Amphitheatre.",
                        "Central Green Park and Open Amphitheatre form the heart of campus student life."
                    )
                ),
                VisitorGuideSection(
                    title = "Campus Etiquette & Helpdesk",
                    subtitle = "For verified assistance & emergencies",
                    bullets = listOf(
                        "Carry a valid student ID or visitor pass while moving between academic blocks and hostels.",
                        "Maintain quiet zones inside the Central Library and examination halls.",
                        "For verified official admissions, exam dates, or emergency help, contact the REVA University Administrative Office at the Main Entrance."
                    )
                )
            )
        )

        AppLanguage.KANNADA -> LocalizedStrings(
            appTitle = "ರೇವಾ ಕ್ಯಾಂಪಸ್",
            universityName = "ರೇವಾ ವಿಶ್ವವಿದ್ಯಾಲಯ",
            tagline = "ಹುಡುಕಿ. ಅನ್ವೇಷಿಸಿ. ಸಂಪರ್ಕಿಸಿ.",
            welcomeTo = "ಸ್ವಾಗತ",
            navHome = "ಮುಖಪುಟ",
            navMap = "ನಕ್ಷೆ",
            navDiscover = "ಅನ್ವೇಷಿಸಿ",
            navFaq = "ಪ್ರಶ್ನೋತ್ತರ",
            navProfile = "ಪ್ರೊಫೈಲ್",
            searchPlaceholder = "ಕಟ್ಟಡಗಳು, ಗ್ರಂಥಾಲಯ, ಪ್ರಯೋಗಾಲಯ ಹುಡುಕಿ...",
            quickCategories = "ತ್ವರಿತ ವರ್ಗಗಳು",
            popularLocations = "ಜನಪ್ರಿಯ ಕ್ಯಾಂಪಸ್ ಸ್ಥಳಗಳು",
            recentlySearched = "ಇತ್ತೀಚಿನ ಹುಡುಕಾಟಗಳು",
            announcementsAndEvents = "ಪ್ರಕಟಣೆಗಳು ಮತ್ತು ಕಾರ್ಯಕ್ರಮಗಳು",
            exploreCampusMap = "ಸಂವಾದಾತ್ಮಕ ಕ್ಯಾಂಪಸ್ ನಕ್ಷೆ",
            openInteractiveBlueprint = "ಕಟ್ಟಡಗಳು ಮತ್ತು ನಡಿಗೆ ಮಾರ್ಗಗಳನ್ನು ಅನ್ವೇಷಿಸಿ",
            mapModeExplore = "ನಕ್ಷೆ",
            mapModeRoutes = "ಮಾರ್ಗಗಳು",
            routeFrom = "ಪ್ರಾರಂಭದ ಸ್ಥಳ",
            routeTo = "ಗಮ್ಯಸ್ಥಾನ",
            startNavigation = "ಮಾರ್ಗ ಪ್ರಾರಂಭಿಸಿ",
            endRoute = "ಮಾರ್ಗ ಮುಗಿಸಿ",
            stepByStepDirections = "ಹಂತ-ಹಂತದ ನಿರ್ದೇಶನಗಳು",
            facilitiesTab = "ಸೌಲಭ್ಯಗಳು",
            departmentsTab = "ವಿಭಾಗಗಳು",
            visitorGuideTab = "ಸಂದರ್ಶಕರ ಮಾರ್ಗದರ್ಶಿ",
            faqTitle = "ರೇವಾ ಸಹಾಯಕ",
            faqPlaceholder = "ಪ್ರವೇಶ, ಗ್ರಂಥಾಲಯ, ಸಮಯದ ಬಗ್ಗೆ ಕೇಳಿ...",
            profileMyInfo = "ನನ್ನ ಮಾಹಿತಿ",
            profileSaved = "ಉಳಿಸಿದವು",
            profileSettings = "ಸೆಟ್ಟಿಂಗ್‌ಗಳು",
            languageLabel = "ಭಾಷೆ ಆಯ್ಕೆ",
            bookmarkedFacilities = "ಬುಕ್‌ಮಾರ್ಕ್ ಮಾಡಿದ ಸ್ಥಳಗಳು",
            searchHistory = "ಹುಡುಕಾಟ ಇತಿಹಾಸ",
            adminDashboard = "ನಿರ್ವಾಹಕ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್",
            signIn = "ಲಾಗಿನ್ ಆಗಿ",
            register = "ಖಾತೆ ತೆರೆಯಿರಿ",
            continueAsGuest = "ಅತಿಥಿಯಾಗಿ ಮುಂದುವರಿಯಿರಿ",
            logout = "ಲಾಗ್ ಔಟ್",
            navigateHere = "ಮಾರ್ಗ ತೋರಿಸಿ",
            locateOnMap = "ನಕ್ಷೆಯಲ್ಲಿ ನೋಡಿ",
            sampleDataNotice = "ಮಾದರಿ ಕ್ಯಾಂಪಸ್ ಮಾಹಿತಿ — ಅಧಿಕೃತ ವಿವರಗಳಿಗಾಗಿ ರೇವಾ ವಿಶ್ವವಿದ್ಯಾಲಯವನ್ನು ಸಂಪರ್ಕಿಸಿ.",
            visitorGuideTitle = "ಬಹುಭಾಷಾ ಸಂದರ್ಶಕರ ಮಾರ್ಗದರ್ಶಿ",
            visitorGuideSubtitle = "ಹೊಸ ವಿದ್ಯಾರ್ಥಿಗಳು, ಪೋಷಕರು ಮತ್ತು ಅತಿಥಿಗಳಿಗಾಗಿ ರೇವಾ ವಿಶ್ವವಿದ್ಯಾಲಯದ ಕ್ಯಾಂಪಸ್ ಮಾರ್ಗದರ್ಶಿ.",
            visitorSections = listOf(
                VisitorGuideSection(
                    title = "ಮುಖ್ಯ ದ್ವಾರ ಮತ್ತು ಆಗಮನ",
                    subtitle = "ರುಕ್ಮಿಣಿ ನಾಲೆಡ್ಜ್ ಪಾರ್ಕ್, ಕಟ್ಟಿಗೇನಹಳ್ಳಿ, ಯಲಹಂಕ, ಬೆಂಗಳೂರು",
                    bullets = listOf(
                        "ವಾಯುವ್ಯ ಮುಖ್ಯ ರಸ್ತೆಯಲ್ಲಿರುವ ಮುಖ್ಯ ದ್ವಾರದ ಮೂಲಕ ಪ್ರವೇಶಿಸಿ; ಸಂದರ್ಶಕರ ನೋಂದಣಿ ಕೇಂದ್ರವು ಒಳಗಿದೆ.",
                        "ಕ್ಯಾಂಪಸ್ ಬಸ್ ನಿಲ್ದಾಣವು ಮುಖ್ಯ ದ್ವಾರದ ವೃತ್ತದ ಪೂರ್ವದಲ್ಲಿದೆ.",
                        "ಸಂದರ್ಶಕರ ವಾಹನ ನಿಲುಗಡೆ ಮುಖ್ಯ ದ್ವಾರ ಮತ್ತು ದಕ್ಷಿಣ ಶೈಕ್ಷಣಿಕ ಬ್ಲಾಕ್ ಹತ್ತಿರ ಲಭ್ಯವಿದೆ."
                    )
                ),
                VisitorGuideSection(
                    title = "ಶೈಕ್ಷಣಿಕ ಮತ್ತು ನಾವೀನ್ಯತೆ ವಲಯ",
                    subtitle = "ಪಶ್ಚಿಮ ಮತ್ತು ದಕ್ಷಿಣ ಬ್ಲಾಕ್‌ಗಳು",
                    bullets = listOf(
                        "ಎಂಜಿನಿಯರಿಂಗ್, ಮ್ಯಾನೇಜ್‌ಮೆಂಟ್ ಮತ್ತು ವಾಣಿಜ್ಯ ಶಾಲೆಗಳು ಪಶ್ಚಿಮ ಮುಖ್ಯ ಮಾರ್ಗದಲ್ಲಿದ್ದು ಸುಲಭವಾಗಿ ತಲುಪಬಹುದು.",
                        "ಕೇಂದ್ರೀಯ ಗ್ರಂಥಾಲಯ ಮತ್ತು REVA NEST ಓಪನ್ ಆಂಫಿಥಿಯೇಟರ್‌ನ ದಕ್ಷಿಣದಲ್ಲಿದೆ.",
                        "ಸೆಂಟ್ರಲ್ ಗ್ರೀನ್ ಪಾರ್ಕ್ ಕ್ಯಾಂಪಸ್‌ನ ಹೃದಯ ಭಾಗವಾಗಿದೆ."
                    )
                ),
                VisitorGuideSection(
                    title = "ಸಂದರ್ಶಕರ ನಿಯಮಗಳು ಮತ್ತು ಸಹಾಯವಾಣಿ",
                    subtitle = "ಅಧಿಕೃತ ಮಾಹಿತಿಗಾಗಿ",
                    bullets = listOf(
                        "ಕ್ಯಾಂಪಸ್ ಒಳಗೆ ಗುರುತಿನ ಚೀಟಿ ಅಥವಾ ಸಂದರ್ಶಕರ ಪಾಸ್ ಜೊತೆಯಲ್ಲಿರಲಿ.",
                        "ಗ್ರಂಥಾಲಯ ಮತ್ತು ಪರೀಕ್ಷಾ ಕೊಠಡಿಗಳಲ್ಲಿ ಶಾಂತತೆ ಕಾಪಾಡಿ.",
                        "ಪ್ರವೇಶಾತಿ ಮತ್ತು ಅಧಿಕೃತ ಮಾಹಿತಿಗಾಗಿ ಮುಖ್ಯ ಆಡಳಿತ ಕಚೇರಿಯನ್ನು ಸಂಪರ್ಕಿಸಿ."
                    )
                )
            )
        )

        AppLanguage.TELUGU -> LocalizedStrings(
            appTitle = "రేవా క్యాంపస్",
            universityName = "రేవా విశ్వవిద్యాలయం",
            tagline = "కనుగొనండి. అన్వేషించండి. కనెక్ట్ అవ్వండి.",
            welcomeTo = "స్వాగతం",
            navHome = "హోమ్",
            navMap = "మ్యాప్",
            navDiscover = "అన్వేషణ",
            navFaq = "సహాయం",
            navProfile = "ప్రొఫైల్",
            searchPlaceholder = "భవనాలు, లైబ్రరీ, ల్యాబ్స్ వెతకండి...",
            quickCategories = "త్వరిత విభాగాలు",
            popularLocations = "ప్రముఖ క్యాంపస్ ప్రదేశాలు",
            recentlySearched = "ఇటీవల వెతికినవి",
            announcementsAndEvents = "ప్రకటనలు మరియు కార్యక్రమాలు",
            exploreCampusMap = "ఇంటరాక్టివ్ క్యాంపస్ బ్లూప్రింట్",
            openInteractiveBlueprint = "భవనాలు మరియు నడక మార్గాలను చూడండి",
            mapModeExplore = "మ్యాప్",
            mapModeRoutes = "మార్గాలు",
            routeFrom = "ప్రారంభ స్థానం",
            routeTo = "గమ్యస్థానం",
            startNavigation = "మార్గం ప్రారంభించు",
            endRoute = "మార్గం ముగించు",
            stepByStepDirections = "దశలవారీ సూచనలు",
            facilitiesTab = "సౌకర్యాలు",
            departmentsTab = "విభాగాలు",
            visitorGuideTab = "సందర్శకుల గైడ్",
            faqTitle = "రేవా FAQ సహాయకుడు",
            faqPlaceholder = "అడ్మిషన్లు, లైబ్రరీ, సమయాల గురించి అడగండి...",
            profileMyInfo = "నా వివరాలు",
            profileSaved = "సేవ్ చేసినవి",
            profileSettings = "సెట్టింగ్స్",
            languageLabel = "భాష ఎంపిక",
            bookmarkedFacilities = "బుక్‌మార్క్ చేసిన ప్రదేశాలు",
            searchHistory = "శోధన చరిత్ర",
            adminDashboard = "అడ్మిన్ డ్యాష్‌బోర్డ్",
            signIn = "సైన్ ఇన్",
            register = "ఖాతా సృష్టించు",
            continueAsGuest = "అతిథిగా కొనసాగండి",
            logout = "లాగ్ అవుట్",
            navigateHere = "మార్గం చూపు",
            locateOnMap = "మ్యాప్‌లో చూడు",
            sampleDataNotice = "నమూనా క్యాంపస్ సమాచారం — అధికారిక వివరాల కోసం రేవా విశ్వవిద్యాలయాన్ని సంప్రదించండి.",
            visitorGuideTitle = "బహుభాషా సందర్శకుల గైడ్",
            visitorGuideSubtitle = "కొత్త విద్యార్థులు, తల్లిదండ్రులు మరియు సందర్శకుల కోసం రేవా క్యాంపస్ మార్గదర్శి.",
            visitorSections = listOf(
                VisitorGuideSection(
                    title = "క్యాంపస్ ప్రవేశం & మెయిన్ గేట్",
                    subtitle = "రుక్మిణి నాలెడ్జ్ పార్క్, యలహంక, బెంగళూరు",
                    bullets = listOf(
                        "వాయువ్య మెయిన్ రోడ్‌లోని మెయిన్ గేట్ ద్వారా ప్రవేశించండి; విజిటర్ రిజిస్ట్రేషన్ డెస్క్ లోపల ఉంది.",
                        "క్యాంపస్ బస్ స్టాప్ మెయిన్ గేట్ రౌండ్‌అబౌట్‌కు తూర్పున ఉంది.",
                        "సందర్శకుల పార్కింగ్ మెయిన్ గేట్ వద్ద అందుబాటులో ఉంది."
                    )
                ),
                VisitorGuideSection(
                    title = "విద్యా భవనాలు & లైబ్రరీ",
                    subtitle = "పశ్చిమ మరియు దక్షిణ బ్లాక్‌లు",
                    bullets = listOf(
                        "ఇంజనీరింగ్, మేనేజ్‌మెంట్ మరియు కామర్స్ స్కూల్స్ పశ్చిమ రహదారి వెంబడి ఉన్నాయి.",
                        "సెంట్రల్ లైబ్రరీ మరియు REVA NEST ఓపెన్ ఆంఫీథియేటర్‌కు దక్షిణంగా ఉన్నాయి.",
                        "సెంట్రల్ గ్రీన్ పార్క్ విద్యార్థుల ప్రధాన సమావేశ ప్రదేశం."
                    )
                ),
                VisitorGuideSection(
                    title = "సందర్శకుల నియమాలు & సహాయం",
                    subtitle = "అధికారిక సహాయం కోసం",
                    bullets = listOf(
                        "క్యాంపస్‌లో ఎల్లప్పుడూ గుర్తింపు కార్డు లేదా విజిటర్ పాస్ కలిగి ఉండండి.",
                        "లైబ్రరీ మరియు పరీక్షా హాళ్లలో నిశ్శబ్దం పాటించండి.",
                        "అధికారిక సమాచారం కోసం అడ్మినిస్ట్రేటివ్ ఆఫీసును సంప్రదించండి."
                    )
                )
            )
        )

        AppLanguage.HINDI -> LocalizedStrings(
            appTitle = "रेवा कैंपस",
            universityName = "रेवा विश्वविद्यालय",
            tagline = "खोजें. जानें. जुड़ें.",
            welcomeTo = "स्वागत है",
            navHome = "होम",
            navMap = "नक्शा",
            navDiscover = "खोजें",
            navFaq = "सहायता",
            navProfile = "प्रोफ़ाइल",
            searchPlaceholder = "भवन, पुस्तकालय, प्रयोगशाला खोजें...",
            quickCategories = "त्वरित श्रेणियाँ",
            popularLocations = "लोकप्रिय कैंपस स्थान",
            recentlySearched = "हाल की खोजें",
            announcementsAndEvents = "घोषणाएँ और कार्यक्रम",
            exploreCampusMap = "इंटरैक्टिव कैंपस ब्लूप्रिंट",
            openInteractiveBlueprint = "भवन, पिन और पैदल मार्ग देखें",
            mapModeExplore = "नक्शा",
            mapModeRoutes = "मार्ग",
            routeFrom = "प्रारंभिक स्थान",
            routeTo = "गंतव्य स्थान",
            startNavigation = "मार्ग शुरू करें",
            endRoute = "मार्ग समाप्त करें",
            stepByStepDirections = "चरण-दर-चरण दिशा-निर्देश",
            facilitiesTab = "सुविधाएँ",
            departmentsTab = "विभाग",
            visitorGuideTab = "आगंतुक मार्गदर्शिका",
            faqTitle = "रेवा FAQ सहायक",
            faqPlaceholder = "प्रवेश, पुस्तकालय, समय के बारे में पूछें...",
            profileMyInfo = "मेरी जानकारी",
            profileSaved = "सहेजे गए",
            profileSettings = "सेटिंग्स",
            languageLabel = "भाषा चुनें",
            bookmarkedFacilities = "बुकमार्क किए गए स्थान",
            searchHistory = "खोज इतिहास",
            adminDashboard = "एडमिन डैशबोर्ड",
            signIn = "साइन इन",
            register = "खाता बनाएँ",
            continueAsGuest = "अतिथि के रूप में जारी रखें",
            logout = "लॉग आउट",
            navigateHere = "यहाँ का मार्ग",
            locateOnMap = "नक्शे पर देखें",
            sampleDataNotice = "नमूना कैंपस डेटा — आधिकारिक विवरण के लिए रेवा विश्वविद्यालय से संपर्क करें।",
            visitorGuideTitle = "बहुभाषी आगंतुक मार्गदर्शिका",
            visitorGuideSubtitle = "नए छात्रों, अभिभावकों और आगंतुकों के लिए रेवा विश्वविद्यालय बेंगलुरु कैंपस गाइड।",
            visitorSections = listOf(
                VisitorGuideSection(
                    title = "कैंपस प्रवेश और मुख्य द्वार",
                    subtitle = "रुक्मिणी नॉलेज पार्क, येलहंका, बेंगलुरु",
                    bullets = listOf(
                        "उत्तर-पश्चिम मुख्य सड़क पर स्थित मुख्य द्वार से प्रवेश करें; आगंतुक पंजीकरण डेस्क प्रवेश द्वार पर है।",
                        "कैंपस बस स्टॉप मुख्य द्वार के गोलचक्कर के ठीक पूर्व में स्थित है।",
                        "आगंतुक पार्किंग मुख्य द्वार के पास उपलब्ध है।"
                    )
                ),
                VisitorGuideSection(
                    title = "शैक्षणिक भवन और पुस्तकालय",
                    subtitle = "पश्चिमी और दक्षिणी खंड",
                    bullets = listOf(
                        "इंजीनियरिंग, मैनेजमेंट और कॉमर्स स्कूल पश्चिमी मुख्य मार्ग पर स्थित हैं।",
                        "सेंट्रल लाइब्रेरी और REVA NEST ओपन एम्फीथिएटर के दक्षिण में हैं।",
                        "सेंट्रल ग्रीन पार्क कैंपस के केंद्र में स्थित है।"
                    )
                ),
                VisitorGuideSection(
                    title = "कैंपस नियम और हेल्पडेस्क",
                    subtitle = "आधिकारिक सहायता के लिए",
                    bullets = listOf(
                        "कैंपस के भीतर हमेशा छात्र आईडी या आगंतुक पास साथ रखें।",
                        "पुस्तकालय और परीक्षा कक्षों में शांति बनाए रखें।",
                        "प्रवेश, परीक्षा या आधिकारिक जानकारी के लिए प्रशासनिक कार्यालय से संपर्क करें।"
                    )
                )
            )
        )
    }
}
