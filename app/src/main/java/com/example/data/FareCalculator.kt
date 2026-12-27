package com.example.data

import kotlin.math.abs
import kotlin.math.ceil

enum class TravelClass(
    val code: String,
    val labelEn: String,
    val labelHi: String,
    val shortEn: String,
    val shortHi: String
) {
    SECOND("II", "Second Class", "द्वितीय श्रेणी", "2nd (II)", "द्वितीय"),
    FIRST("FC", "First Class", "प्रथम श्रेणी", "1st (FC)", "प्रथम")
}

enum class JourneyType(
    val code: String,
    val labelEn: String,
    val labelHi: String,
    val multiplier: Int
) {
    SINGLE("S", "Single", "एकल यात्रा", 1),
    RETURN("R", "Return", "वापसी यात्रा", 2)
}

data class RouteInfo(
    val distanceKm: Int,
    val viaCode: String?,
    val viaNameEn: String,
    val viaNameHi: String
)

data class FareBreakdown(
    val distanceKm: Int,
    val viaCode: String?,
    val viaNameEn: String,
    val viaNameHi: String,
    val adultSingleFare: Int,
    val childSingleFare: Int,
    val adults: Int,
    val children: Int,
    val travelClass: TravelClass,
    val journeyType: JourneyType,
    val singleSubtotal: Int,
    val totalFare: Int
) {
    val totalPassengers: Int get() = adults + children
}

object FareCalculator {

    private const val DDJ_KM = 7
    private const val BLN_KM = 6
    private const val SPR_KM = 17

    fun computeRoute(from: Station, to: Station): RouteInfo {
        if (from.code == to.code) {
            return RouteInfo(0, null, "Direct", "सीधा")
        }
        // Direct hub connection
        if (from.code == "SDAH" || to.code == "SDAH") {
            return RouteInfo(abs(from.kmFromSealdah - to.kmFromSealdah), null, "Direct", "सीधा")
        }
        // Same branch
        if (from.branch == to.branch) {
            return RouteInfo(abs(from.kmFromSealdah - to.kmFromSealdah), null, "Direct", "सीधा")
        }
        val branches = setOf(from.branch, to.branch)
        // North trunk (BNXR, DDJ) to Main or Bangaon or Circular
        if ("north_trunk" in branches && ("main" in branches || "bangaon" in branches || "circular" in branches)) {
            return RouteInfo(abs(from.kmFromSealdah - to.kmFromSealdah), null, "Direct", "सीधा")
        }
        // Main <-> Bangaon transfer via Dum Dum Jn
        if (branches == setOf("main", "bangaon")) {
            val d = (from.kmFromSealdah - DDJ_KM) + (to.kmFromSealdah - DDJ_KM)
            return RouteInfo(d.coerceAtLeast(1), "DDJ", "Via Dum Dum Jn", "दम दम जंक्शन होकर")
        }
        // Circular <-> Main or Bangaon via Dum Dum Jn
        if ("circular" in branches && ("main" in branches || "bangaon" in branches)) {
            val other = if (from.branch == "circular") to else from
            val circ = if (from.branch == "circular") from else to
            val d = abs(other.kmFromSealdah - DDJ_KM) + abs(circ.kmFromSealdah - DDJ_KM)
            return RouteInfo(d.coerceAtLeast(1), "DDJ", "Via Dum Dum Jn", "दम दम जंक्शन होकर")
        }
        // South trunk (PQS, BLN) to South branches
        if ("south_trunk" in branches && branches.all { it.startsWith("south") }) {
            return RouteInfo(abs(from.kmFromSealdah - to.kmFromSealdah), null, "Direct", "सीधा")
        }
        // South east to DH / Canning / LKP
        if ("south_east" in branches && branches.any { it in setOf("south_dh", "south_canning", "south_lkp") }) {
            return RouteInfo(abs(from.kmFromSealdah - to.kmFromSealdah), null, "Direct", "सीधा")
        }
        // South Canning <-> DH/LKP via Sonarpur Jn
        if ("south_canning" in branches && branches.any { it in setOf("south_dh", "south_lkp") }) {
            val d = abs(from.kmFromSealdah - SPR_KM) + abs(to.kmFromSealdah - SPR_KM)
            return RouteInfo(d.coerceAtLeast(1), "SPR", "Via Sonarpur Jn", "सोनारपुर जंक्शन होकर")
        }
        // South Budge Budge <-> other South via Ballygunge Jn
        if ("south_bb" in branches && branches.all { it.startsWith("south") }) {
            val d = abs(from.kmFromSealdah - BLN_KM) + abs(to.kmFromSealdah - BLN_KM)
            return RouteInfo(d.coerceAtLeast(1), "BLN", "Via Ballygunge Jn", "बालीगंज जंक्शन होकर")
        }
        // South DH <-> LKP via Baruipur Jn (25 km)
        if (branches == setOf("south_dh", "south_lkp")) {
            val d = abs(from.kmFromSealdah - 25) + abs(to.kmFromSealdah - 25)
            return RouteInfo(d.coerceAtLeast(1), "BRP", "Via Baruipur Jn", "बारुईपुर जंक्शन होकर")
        }
        // Cross-section via Sealdah Hub
        val total = from.kmFromSealdah + to.kmFromSealdah
        return RouteInfo(total.coerceAtLeast(1), "SDAH", "Via Sealdah", "सियालदह होकर")
    }

    /**
     * Indicative Indian Railways Suburban EMU distance-slab fare (in INR).
     * Strictly for demo calculation inside OneRail prototype.
     */
    fun baseAdultSingleFare(distanceKm: Int, travelClass: TravelClass): Int {
        if (distanceKm <= 0) return 0
        return when (travelClass) {
            TravelClass.SECOND -> when {
                distanceKm <= 20 -> 5
                distanceKm <= 45 -> 10
                distanceKm <= 70 -> 15
                distanceKm <= 100 -> 20
                distanceKm <= 150 -> 25
                else -> 30
            }
            TravelClass.FIRST -> when {
                distanceKm <= 10 -> 50
                distanceKm <= 25 -> 70
                distanceKm <= 45 -> 95
                distanceKm <= 65 -> 125
                distanceKm <= 85 -> 150
                distanceKm <= 115 -> 180
                else -> 215
            }
        }
    }

    fun childSingleFare(adultFare: Int): Int {
        if (adultFare <= 0) return 0
        // Half fare rounded up to nearest Rs. 5 (minimum Rs. 5 for 2nd class demo slab)
        return (ceil((adultFare / 2.0) / 5.0).toInt() * 5).coerceAtLeast(5)
    }

    fun calculate(
        from: Station,
        to: Station,
        adults: Int,
        children: Int,
        travelClass: TravelClass,
        journeyType: JourneyType
    ): FareBreakdown {
        val route = computeRoute(from, to)
        val adultFare = baseAdultSingleFare(route.distanceKm, travelClass)
        val childFare = if (children > 0) childSingleFare(adultFare) else 0
        val singleSubtotal = (adults * adultFare) + (children * childFare)
        val total = singleSubtotal * journeyType.multiplier
        return FareBreakdown(
            distanceKm = route.distanceKm,
            viaCode = route.viaCode,
            viaNameEn = route.viaNameEn,
            viaNameHi = route.viaNameHi,
            adultSingleFare = adultFare,
            childSingleFare = childFare,
            adults = adults,
            children = children,
            travelClass = travelClass,
            journeyType = journeyType,
            singleSubtotal = singleSubtotal,
            totalFare = total
        )
    }
}
