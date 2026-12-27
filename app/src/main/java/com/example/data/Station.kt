package com.example.data

enum class RailCorridor(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val hubCode: String
) {
    HUB("hub", "Central Hub", "प्रमुख जंक्शन", "SDAH"),
    MAIN("main", "Main Line", "मेन लाइन", "SDAH"),
    BANGAON("bangaon", "Bangaon Line", "बनगाँव लाइन", "DDJ"),
    SOUTH("south", "South Section", "साउथ सेक्शन", "SDAH"),
    CIRCULAR("circular", "Circular Rail", "सर्कुलर रेल", "DDJ")
}

data class Station(
    val code: String,
    val nameEn: String,
    val nameHi: String,
    val corridor: RailCorridor,
    val kmFromSealdah: Int,
    val branch: String = corridor.id,
    val isMajor: Boolean = false
) {
    fun displayName(isHindi: Boolean): String = if (isHindi) nameHi else nameEn
}

data class PopularRoute(
    val fromCode: String,
    val toCode: String,
    val tagEn: String,
    val tagHi: String
)

object SealdahStations {

    val all: List<Station> = listOf(
        // Central Hub
        Station("SDAH", "Sealdah", "सियालदह", RailCorridor.HUB, 0, branch = "hub", isMajor = true),

        // Main Line (Sealdah North - Ranaghat / Krishnanagar / Shantipur)
        Station("BNXR", "Bidhannagar Road", "विधाननगर रोड", RailCorridor.MAIN, 4, branch = "north_trunk", isMajor = true),
        Station("DDJ", "Dum Dum Jn", "दम दम जंक्शन", RailCorridor.MAIN, 7, branch = "north_trunk", isMajor = true),
        Station("BLH", "Belgharia", "बेलघरिया", RailCorridor.MAIN, 11, branch = "main"),
        Station("AGP", "Agarpara", "अग्रपाड़ा", RailCorridor.MAIN, 14, branch = "main"),
        Station("SEP", "Sodepur", "सोदपुर", RailCorridor.MAIN, 16, branch = "main", isMajor = true),
        Station("KDH", "Khardaha", "खड़दह", RailCorridor.MAIN, 19, branch = "main"),
        Station("TGH", "Titagarh", "टीटागढ़", RailCorridor.MAIN, 21, branch = "main"),
        Station("BP", "Barrackpore", "बैरकपुर", RailCorridor.MAIN, 23, branch = "main", isMajor = true),
        Station("PTF", "Palta", "पलता", RailCorridor.MAIN, 25, branch = "main"),
        Station("IP", "Ichhapur", "इच्छापुर", RailCorridor.MAIN, 28, branch = "main"),
        Station("SNR", "Shyamnagar", "श्यामनगर", RailCorridor.MAIN, 31, branch = "main"),
        Station("KNR", "Kankinara", "कांकीनाड़ा", RailCorridor.MAIN, 35, branch = "main"),
        Station("NH", "Naihati Jn", "नैहाटी जंक्शन", RailCorridor.MAIN, 38, branch = "main", isMajor = true),
        Station("KPA", "Kanchrapara", "कांचरापाड़ा", RailCorridor.MAIN, 45, branch = "main"),
        Station("KYI", "Kalyani", "कल्याणी", RailCorridor.MAIN, 48, branch = "main", isMajor = true),
        Station("CDH", "Chakdaha", "चाकदाहा", RailCorridor.MAIN, 62, branch = "main"),
        Station("RHA", "Ranaghat Jn", "राणाघाट जंक्शन", RailCorridor.MAIN, 74, branch = "main", isMajor = true),
        Station("STB", "Shantipur", "शांतिपुर", RailCorridor.MAIN, 92, branch = "main"),
        Station("KNJ", "Krishnanagar City", "कृष्णनगर सिटी", RailCorridor.MAIN, 100, branch = "main", isMajor = true),

        // Bangaon / Barasat Line (branches at Dum Dum Jn)
        Station("DDC", "Dum Dum Cantt", "दम दम कैंट", RailCorridor.BANGAON, 11, branch = "bangaon"),
        Station("BBT", "Birati", "बिराती", RailCorridor.BANGAON, 13, branch = "bangaon"),
        Station("MMG", "Madhyamgram", "मध्यमग्राम", RailCorridor.BANGAON, 19, branch = "bangaon", isMajor = true),
        Station("BT", "Barasat Jn", "बारासात जंक्शन", RailCorridor.BANGAON, 23, branch = "bangaon", isMajor = true),
        Station("DTK", "Duttapukur", "दत्तपुकुर", RailCorridor.BANGAON, 32, branch = "bangaon"),
        Station("HB", "Habra", "हाबड़ा", RailCorridor.BANGAON, 45, branch = "bangaon", isMajor = true),
        Station("GBG", "Gobardanga", "गोबरडांगा", RailCorridor.BANGAON, 58, branch = "bangaon"),
        Station("BNJ", "Bangaon Jn", "बनगाँव जंक्शन", RailCorridor.BANGAON, 78, branch = "bangaon", isMajor = true),

        // South Section (Canning / Diamond Harbour / Lakshmikantapur / Budge Budge)
        Station("PQS", "Park Circus", "पार्क सर्कस", RailCorridor.SOUTH, 3, branch = "south_trunk"),
        Station("BLN", "Ballygunge Jn", "बालीगंज जंक्शन", RailCorridor.SOUTH, 6, branch = "south_trunk", isMajor = true),
        Station("DHK", "Dhakuria", "ढाकुरिया", RailCorridor.SOUTH, 8, branch = "south_east"),
        Station("JDP", "Jadavpur", "जादवपुर", RailCorridor.SOUTH, 10, branch = "south_east", isMajor = true),
        Station("BGJT", "Baghajatin", "बाघाजतिन", RailCorridor.SOUTH, 11, branch = "south_east"),
        Station("GIA", "Garia", "गरिया", RailCorridor.SOUTH, 13, branch = "south_east", isMajor = true),
        Station("NRPR", "Narendrapur", "नरेंद्रपुर", RailCorridor.SOUTH, 16, branch = "south_east"),
        Station("SPR", "Sonarpur Jn", "सोनारपुर जंक्शन", RailCorridor.SOUTH, 17, branch = "south_east", isMajor = true),
        Station("BRP", "Baruipur Jn", "बारुईपुर जंक्शन", RailCorridor.SOUTH, 25, branch = "south_dh", isMajor = true),
        Station("CG", "Canning", "कैनिंग", RailCorridor.SOUTH, 46, branch = "south_canning", isMajor = true),
        Station("DH", "Diamond Harbour", "डायमंड हार्बर", RailCorridor.SOUTH, 60, branch = "south_dh", isMajor = true),
        Station("LKPR", "Lakshmikantapur", "लक्ष्मीकांतपुर", RailCorridor.SOUTH, 62, branch = "south_lkp"),
        Station("MJT", "Majerhat", "माझेरहाट", RailCorridor.SOUTH, 12, branch = "south_bb"),
        Station("BGB", "Budge Budge", "बजबज", RailCorridor.SOUTH, 25, branch = "south_bb"),

        // Circular Rail Link
        Station("PTKR", "Patipukur", "पातीपुकुर", RailCorridor.CIRCULAR, 6, branch = "circular"),
        Station("KOAA", "Kolkata Chitpur", "कोलकाता चितपुर", RailCorridor.CIRCULAR, 8, branch = "circular", isMajor = true),
        Station("BBR", "Bagbazar", "बागबाजार", RailCorridor.CIRCULAR, 9, branch = "circular"),
        Station("PPGT", "Prinsep Ghat", "प्रिंसेप घाट", RailCorridor.CIRCULAR, 13, branch = "circular")
    )

    private val byCode: Map<String, Station> = all.associateBy { it.code }

    fun findByCode(code: String): Station = byCode[code] ?: all.first()

    val popularRoutes: List<PopularRoute> = listOf(
        PopularRoute("SDAH", "BP", "Main Line", "मेन लाइन"),
        PopularRoute("SDAH", "BT", "Bangaon", "बनगाँव"),
        PopularRoute("SDAH", "SPR", "South", "साउथ"),
        PopularRoute("SDAH", "NH", "Express Local", "तेज़ लोकल"),
        PopularRoute("DDJ", "BNJ", "Bangaon", "बनगाँव"),
        PopularRoute("BLN", "JDP", "Short Hop", "नज़दीकी")
    )

    val defaultFrom: Station get() = findByCode("SDAH")
    val defaultTo: Station get() = findByCode("BP")
}
