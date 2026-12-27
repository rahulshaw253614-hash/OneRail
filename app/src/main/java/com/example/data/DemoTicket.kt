package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "demo_tickets")
data class DemoTicket(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val demoRefId: String,
    val fromCode: String,
    val fromNameEn: String,
    val fromNameHi: String,
    val toCode: String,
    val toNameEn: String,
    val toNameHi: String,
    val viaCode: String?,
    val distanceKm: Int,
    val adults: Int,
    val children: Int,
    val travelClassCode: String,
    val journeyTypeCode: String,
    val adultSingleFare: Int,
    val childSingleFare: Int,
    val totalFare: Int,
    val bookedAtMillis: Long,
    val validUntilMillis: Long,
    val qrPayload: String
) {
    val isFirstClass: Boolean get() = travelClassCode == TravelClass.FIRST.code
    val isReturn: Boolean get() = journeyTypeCode == JourneyType.RETURN.code
    val totalPassengers: Int get() = adults + children
    fun fromName(isHindi: Boolean): String = if (isHindi) fromNameHi else fromNameEn
    fun toName(isHindi: Boolean): String = if (isHindi) toNameHi else toNameEn
}
