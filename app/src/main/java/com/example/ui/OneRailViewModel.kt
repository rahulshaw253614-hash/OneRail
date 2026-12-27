package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.DemoTicket
import com.example.data.FareBreakdown
import com.example.data.FareCalculator
import com.example.data.JourneyType
import com.example.data.LanguagePreferences
import com.example.data.OneRailDatabase
import com.example.data.PopularRoute
import com.example.data.SealdahStations
import com.example.data.Station
import com.example.data.TicketRepository
import com.example.data.TravelClass
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class HistoryFilter {
    ALL, SINGLE, RETURN, FIRST_CLASS
}

data class BookingUiState(
    val fromStation: Station = SealdahStations.defaultFrom,
    val toStation: Station = SealdahStations.defaultTo,
    val adults: Int = 1,
    val children: Int = 0,
    val travelClass: TravelClass = TravelClass.SECOND,
    val journeyType: JourneyType = JourneyType.SINGLE,
    val historyFilter: HistoryFilter = HistoryFilter.ALL,
    val showSplash: Boolean = true
) {
    val fareBreakdown: FareBreakdown
        get() = FareCalculator.calculate(
            from = fromStation,
            to = toStation,
            adults = adults,
            children = children,
            travelClass = travelClass,
            journeyType = journeyType
        )

    val canBook: Boolean
        get() = fromStation.code != toStation.code && (adults + children) > 0
}

class OneRailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TicketRepository(OneRailDatabase.getInstance(application).demoTicketDao())
    private val languagePrefs = LanguagePreferences(application)

    private val _bookingState = MutableStateFlow(BookingUiState())
    val bookingState: StateFlow<BookingUiState> = _bookingState.asStateFlow()

    val language: StateFlow<AppLanguage> = languagePrefs.languageFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppLanguage.ENGLISH
    )

    val allTickets: StateFlow<List<DemoTicket>> = repository.allTickets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun observeTicket(id: Long): Flow<DemoTicket?> = repository.observeTicket(id)

    fun dismissSplash() {
        _bookingState.update { it.copy(showSplash = false) }
    }

    fun setFromStation(station: Station) {
        _bookingState.update { state ->
            if (station.code == state.toStation.code) {
                state.copy(fromStation = station, toStation = state.fromStation)
            } else {
                state.copy(fromStation = station)
            }
        }
    }

    fun setToStation(station: Station) {
        _bookingState.update { state ->
            if (station.code == state.fromStation.code) {
                state.copy(toStation = station, fromStation = state.toStation)
            } else {
                state.copy(toStation = station)
            }
        }
    }

    fun swapStations() {
        _bookingState.update { it.copy(fromStation = it.toStation, toStation = it.fromStation) }
    }

    fun applyPopularRoute(route: PopularRoute) {
        _bookingState.update {
            it.copy(
                fromStation = SealdahStations.findByCode(route.fromCode),
                toStation = SealdahStations.findByCode(route.toCode)
            )
        }
    }

    fun incrementAdults() {
        _bookingState.update { it.copy(adults = (it.adults + 1).coerceAtMost(6)) }
    }

    fun decrementAdults() {
        _bookingState.update { it.copy(adults = (it.adults - 1).coerceAtLeast(1)) }
    }

    fun incrementChildren() {
        _bookingState.update { it.copy(children = (it.children + 1).coerceAtMost(4)) }
    }

    fun decrementChildren() {
        _bookingState.update { it.copy(children = (it.children - 1).coerceAtLeast(0)) }
    }

    fun setTravelClass(travelClass: TravelClass) {
        _bookingState.update { it.copy(travelClass = travelClass) }
    }

    fun setJourneyType(journeyType: JourneyType) {
        _bookingState.update { it.copy(journeyType = journeyType) }
    }

    fun setHistoryFilter(filter: HistoryFilter) {
        _bookingState.update { it.copy(historyFilter = filter) }
    }

    fun toggleLanguage() {
        val next = if (language.value == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
        viewModelScope.launch { languagePrefs.setLanguage(next) }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { languagePrefs.setLanguage(lang) }
    }

    fun bookDemoTicket(onBooked: (Long) -> Unit) {
        val state = _bookingState.value
        if (!state.canBook) return
        val fare = state.fareBreakdown
        val now = System.currentTimeMillis()
        val windowMs = if (state.journeyType == JourneyType.RETURN) 24L * 3600_000L else 3L * 3600_000L
        val suffix = Random.nextInt(100000, 999999)
        val demoRef = "DM-${state.fromStation.code}-$suffix"
        val qrPayload = buildString {
            append("ONERAIL-DEMO|")
            append(demoRef)
            append("|")
            append(state.fromStation.code)
            append(">")
            append(state.toStation.code)
            append("|A")
            append(state.adults)
            append("C")
            append(state.children)
            append("|")
            append(state.travelClass.code)
            append("|")
            append(state.journeyType.code)
            append("|INR")
            append(fare.totalFare)
            append("|NOT-VALID")
        }
        val ticket = DemoTicket(
            demoRefId = demoRef,
            fromCode = state.fromStation.code,
            fromNameEn = state.fromStation.nameEn,
            fromNameHi = state.fromStation.nameHi,
            toCode = state.toStation.code,
            toNameEn = state.toStation.nameEn,
            toNameHi = state.toStation.nameHi,
            viaCode = fare.viaCode,
            distanceKm = fare.distanceKm,
            adults = state.adults,
            children = state.children,
            travelClassCode = state.travelClass.code,
            journeyTypeCode = state.journeyType.code,
            adultSingleFare = fare.adultSingleFare,
            childSingleFare = fare.childSingleFare,
            totalFare = fare.totalFare,
            bookedAtMillis = now,
            validUntilMillis = now + windowMs,
            qrPayload = qrPayload
        )
        viewModelScope.launch {
            val id = repository.bookDemoTicket(ticket)
            onBooked(id)
        }
    }

    fun deleteTicket(id: Long) {
        viewModelScope.launch { repository.deleteTicket(id) }
    }

    fun clearAllTickets() {
        viewModelScope.launch { repository.clearAll() }
    }
}
