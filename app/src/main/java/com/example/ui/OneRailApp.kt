package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.stringsFor
import com.example.ui.components.OneRailTopBar
import com.example.ui.screens.BookTicketScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StationPickerSheet
import com.example.ui.screens.StationsScreen
import com.example.ui.screens.TicketDetailScreen
import com.example.ui.theme.OneRailTheme

private object OneRailRoutes {
    const val BOOK = "book"
    const val STATIONS = "stations"
    const val HISTORY = "history"
    const val TICKET_DETAIL = "ticket/{ticketId}"
    fun ticket(id: Long) = "ticket/$id"
}

private enum class PickerTarget { FROM, TO }

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun OneRailApp(
    viewModel: OneRailViewModel = viewModel()
) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val bookingState by viewModel.bookingState.collectAsStateWithLifecycle()
    val allTickets by viewModel.allTickets.collectAsStateWithLifecycle()
    val strings = remember(language) { stringsFor(language) }

    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: OneRailRoutes.BOOK
    val isDetailRoute = currentRoute.startsWith("ticket/")

    var activePicker by remember { mutableStateOf<PickerTarget?>(null) }

    val tabs = listOf(
        NavTabItem(
            route = OneRailRoutes.BOOK,
            label = strings.navBook,
            selectedIcon = Icons.Rounded.ConfirmationNumber,
            unselectedIcon = Icons.Outlined.ConfirmationNumber,
            testTag = "nav_book_tab"
        ),
        NavTabItem(
            route = OneRailRoutes.STATIONS,
            label = strings.navStations,
            selectedIcon = Icons.Rounded.Train,
            unselectedIcon = Icons.Outlined.Train,
            testTag = "nav_stations_tab"
        ),
        NavTabItem(
            route = OneRailRoutes.HISTORY,
            label = strings.navHistory,
            selectedIcon = Icons.Rounded.History,
            unselectedIcon = Icons.Outlined.History,
            testTag = "nav_history_tab"
        )
    )

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(OneRailRoutes.BOOK) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    OneRailTheme(isHindi = strings.isHindi) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp

            Scaffold(
                topBar = {
                    if (!isDetailRoute) {
                        OneRailTopBar(
                            strings = strings,
                            currentLanguage = language,
                            onLanguageClick = { viewModel.toggleLanguage() }
                        )
                    }
                },
                bottomBar = {
                    if (!isDetailRoute && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (!isDetailRoute && useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        NavHost(
                            navController = navController,
                            startDestination = OneRailRoutes.BOOK
                        ) {
                            composable(OneRailRoutes.BOOK) {
                                BookTicketScreen(
                                    state = bookingState,
                                    strings = strings,
                                    latestTicket = allTickets.firstOrNull(),
                                    onPickFrom = { activePicker = PickerTarget.FROM },
                                    onPickTo = { activePicker = PickerTarget.TO },
                                    onSwapStations = viewModel::swapStations,
                                    onSelectPopularRoute = viewModel::applyPopularRoute,
                                    onJourneyTypeChange = viewModel::setJourneyType,
                                    onTravelClassChange = viewModel::setTravelClass,
                                    onIncrementAdults = viewModel::incrementAdults,
                                    onDecrementAdults = viewModel::decrementAdults,
                                    onIncrementChildren = viewModel::incrementChildren,
                                    onDecrementChildren = viewModel::decrementChildren,
                                    onBookDemoTicket = {
                                        viewModel.bookDemoTicket { newId ->
                                            navController.navigate(OneRailRoutes.ticket(newId))
                                        }
                                    },
                                    onOpenTicket = { id ->
                                        navController.navigate(OneRailRoutes.ticket(id))
                                    }
                                )
                            }

                            composable(OneRailRoutes.STATIONS) {
                                StationsScreen(
                                    strings = strings,
                                    currentFromCode = bookingState.fromStation.code,
                                    currentToCode = bookingState.toStation.code,
                                    onSetFrom = { station ->
                                        viewModel.setFromStation(station)
                                        navigateTopTab(OneRailRoutes.BOOK)
                                    },
                                    onSetTo = { station ->
                                        viewModel.setToStation(station)
                                        navigateTopTab(OneRailRoutes.BOOK)
                                    }
                                )
                            }

                            composable(OneRailRoutes.HISTORY) {
                                HistoryScreen(
                                    tickets = allTickets,
                                    activeFilter = bookingState.historyFilter,
                                    strings = strings,
                                    onFilterChange = viewModel::setHistoryFilter,
                                    onOpenTicket = { id ->
                                        navController.navigate(OneRailRoutes.ticket(id))
                                    },
                                    onDeleteTicket = viewModel::deleteTicket,
                                    onClearAll = viewModel::clearAllTickets,
                                    onGoToBook = { navigateTopTab(OneRailRoutes.BOOK) }
                                )
                            }

                            composable(
                                route = OneRailRoutes.TICKET_DETAIL,
                                arguments = listOf(navArgument("ticketId") { type = NavType.LongType })
                            ) { entry ->
                                val ticketId = entry.arguments?.getLong("ticketId") ?: -1L
                                val ticketFlow = remember(ticketId) { viewModel.observeTicket(ticketId) }
                                val ticket by ticketFlow.collectAsStateWithLifecycle(
                                    initialValue = allTickets.firstOrNull { it.id == ticketId }
                                )
                                TicketDetailScreen(
                                    ticket = ticket,
                                    strings = strings,
                                    onBack = { navController.popBackStack() },
                                    onDelete = { id ->
                                        viewModel.deleteTicket(id)
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Station Picker Modal Bottom Sheet
            activePicker?.let { target ->
                val title = if (target == PickerTarget.FROM) strings.selectStationTitleFrom else strings.selectStationTitleTo
                val selectedCode = if (target == PickerTarget.FROM) bookingState.fromStation.code else bookingState.toStation.code
                StationPickerSheet(
                    title = title,
                    selectedCode = selectedCode,
                    strings = strings,
                    onStationSelected = { station ->
                        if (target == PickerTarget.FROM) viewModel.setFromStation(station)
                        else viewModel.setToStation(station)
                    },
                    onDismiss = { activePicker = null }
                )
            }

            // OneRail Splash Screen Overlay
            AnimatedVisibility(
                visible = bookingState.showSplash,
                exit = fadeOut(animationSpec = tween(durationMillis = 320))
            ) {
                SplashScreen(
                    strings = strings,
                    onFinished = { viewModel.dismissSplash() }
                )
            }
        }
    }
}
