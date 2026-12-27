package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppStrings
import com.example.data.DemoTicket
import com.example.data.FareBreakdown
import com.example.data.JourneyType
import com.example.data.PopularRoute
import com.example.data.SealdahStations
import com.example.data.Station
import com.example.data.TravelClass
import com.example.ui.BookingUiState
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.OneRailLogoBadge
import com.example.ui.components.corridorColor
import com.example.ui.components.formatShortDate
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.RailCobalt
import com.example.ui.theme.RailDeepNavy

@Composable
fun BookTicketScreen(
    state: BookingUiState,
    strings: AppStrings,
    latestTicket: DemoTicket?,
    onPickFrom: () -> Unit,
    onPickTo: () -> Unit,
    onSwapStations: () -> Unit,
    onSelectPopularRoute: (PopularRoute) -> Unit,
    onJourneyTypeChange: (JourneyType) -> Unit,
    onTravelClassChange: (TravelClass) -> Unit,
    onIncrementAdults: () -> Unit,
    onDecrementAdults: () -> Unit,
    onIncrementChildren: () -> Unit,
    onDecrementChildren: () -> Unit,
    onBookDemoTicket: () -> Unit,
    onOpenTicket: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HeroBanner(strings = strings)

            Column(
                modifier = Modifier
                    .widthIn(max = if (isWide) 1040.dp else 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                DemoNoticeBanner(text = strings.demoBannerFull)
                Spacer(modifier = Modifier.height(14.dp))

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.15f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            StationSelectorCard(
                                fromStation = state.fromStation,
                                toStation = state.toStation,
                                strings = strings,
                                onPickFrom = onPickFrom,
                                onPickTo = onPickTo,
                                onSwapStations = onSwapStations
                            )
                            PopularRoutesRow(
                                strings = strings,
                                activeFrom = state.fromStation.code,
                                activeTo = state.toStation.code,
                                onSelect = onSelectPopularRoute
                            )
                            JourneyDetailsCard(
                                state = state,
                                strings = strings,
                                onJourneyTypeChange = onJourneyTypeChange,
                                onTravelClassChange = onTravelClassChange,
                                onIncrementAdults = onIncrementAdults,
                                onDecrementAdults = onDecrementAdults,
                                onIncrementChildren = onIncrementChildren,
                                onDecrementChildren = onDecrementChildren
                            )
                        }
                        Column(
                            modifier = Modifier.weight(0.85f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            FareCalculatorCard(
                                fare = state.fareBreakdown,
                                canBook = state.canBook,
                                strings = strings,
                                onBookDemoTicket = onBookDemoTicket
                            )
                            if (latestTicket != null) {
                                LatestTicketQuickCard(
                                    ticket = latestTicket,
                                    strings = strings,
                                    onClick = { onOpenTicket(latestTicket.id) }
                                )
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        StationSelectorCard(
                            fromStation = state.fromStation,
                            toStation = state.toStation,
                            strings = strings,
                            onPickFrom = onPickFrom,
                            onPickTo = onPickTo,
                            onSwapStations = onSwapStations
                        )
                        PopularRoutesRow(
                            strings = strings,
                            activeFrom = state.fromStation.code,
                            activeTo = state.toStation.code,
                            onSelect = onSelectPopularRoute
                        )
                        JourneyDetailsCard(
                            state = state,
                            strings = strings,
                            onJourneyTypeChange = onJourneyTypeChange,
                            onTravelClassChange = onTravelClassChange,
                            onIncrementAdults = onIncrementAdults,
                            onDecrementAdults = onDecrementAdults,
                            onIncrementChildren = onIncrementChildren,
                            onDecrementChildren = onDecrementChildren
                        )
                        FareCalculatorCard(
                            fare = state.fareBreakdown,
                            canBook = state.canBook,
                            strings = strings,
                            onBookDemoTicket = onBookDemoTicket
                        )
                        if (latestTicket != null) {
                            LatestTicketQuickCard(
                                ticket = latestTicket,
                                strings = strings,
                                onClick = { onOpenTicket(latestTicket.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(strings: AppStrings) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_sealdah_hero)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(174.dp)
            .background(RailDeepNavy)
    ) {
        AsyncImage(
            model = R.drawable.img_sealdah_hero,
            contentDescription = "Sealdah suburban local train",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            RailDeepNavy.copy(alpha = 0.92f),
                            RailCobalt.copy(alpha = 0.72f),
                            RailCobalt.copy(alpha = 0.25f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OneRailLogoBadge(
                    size = 28.dp,
                    borderColor = Color.White.copy(alpha = 0.35f)
                )
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = strings.heroEyebrow,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.heroTitle,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.heroSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 2
            )
        }
    }
}

@Composable
private fun StationSelectorCard(
    fromStation: Station,
    toStation: Station,
    strings: AppStrings,
    onPickFrom: () -> Unit,
    onPickTo: () -> Unit,
    onSwapStations: () -> Unit
) {
    var rotationTarget by remember { mutableFloatStateOf(0f) }
    val rotation by animateFloatAsState(
        targetValue = rotationTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "swap_rotation"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                StationFieldRow(
                    label = strings.fromLabel,
                    station = fromStation,
                    dotColor = RailCobalt,
                    isHindi = strings.isHindi,
                    testTag = "from_station_selector",
                    onClick = onPickFrom
                )

                // Connector track divider
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val lineColor = MaterialTheme.colorScheme.outline
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawLine(
                                color = lineColor,
                                start = Offset(size.width / 2f, 0f),
                                end = Offset(size.width / 2f, size.height),
                                strokeWidth = 4f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                            )
                        }
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 56.dp)
                    )
                }

                StationFieldRow(
                    label = strings.toLabel,
                    station = toStation,
                    dotColor = MaterialTheme.colorScheme.tertiary,
                    isHindi = strings.isHindi,
                    testTag = "to_station_selector",
                    onClick = onPickTo
                )
            }

            // Floating Swap Button with 48.dp touch target
            Surface(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(48.dp)
                    .testTag("swap_stations_button")
                    .clip(CircleShape)
                    .clickable {
                        rotationTarget += 180f
                        onSwapStations()
                    },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = strings.swapDesc,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(rotation)
                    )
                }
            }
        }
    }
}

@Composable
private fun StationFieldRow(
    label: String,
    station: Station,
    dotColor: Color,
    isHindi: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(end = 54.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(dotColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = corridorColor(station.corridor).copy(alpha = 0.12f)
                ) {
                    Text(
                        text = station.code,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = corridorColor(station.corridor),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = station.displayName(isHindi),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PopularRoutesRow(
    strings: AppStrings,
    activeFrom: String,
    activeTo: String,
    onSelect: (PopularRoute) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = strings.popularRoutes,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(SealdahStations.popularRoutes) { route ->
                val isSelected = route.fromCode == activeFrom && route.toCode == activeTo
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(route) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = route.fromCode,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = route.toCode,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JourneyDetailsCard(
    state: BookingUiState,
    strings: AppStrings,
    onJourneyTypeChange: (JourneyType) -> Unit,
    onTravelClassChange: (TravelClass) -> Unit,
    onIncrementAdults: () -> Unit,
    onDecrementAdults: () -> Unit,
    onIncrementChildren: () -> Unit,
    onDecrementChildren: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = strings.journeyDetails,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Journey Type & Class selectors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.journeyType,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SegmentedOptionRow(
                        options = JourneyType.entries.toList(),
                        selected = state.journeyType,
                        label = { if (strings.isHindi) it.labelHi else it.labelEn },
                        onSelect = onJourneyTypeChange
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.travelClass,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SegmentedOptionRow(
                    options = TravelClass.entries.toList(),
                    selected = state.travelClass,
                    label = { if (strings.isHindi) it.labelHi else "${it.labelEn} (${it.code})" },
                    onSelect = onTravelClassChange
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Passenger steppers
            Text(
                text = strings.passengers,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PassengerStepperRow(
                title = strings.adultsLabel,
                subtitle = strings.adultsHint,
                count = state.adults,
                canDecrement = state.adults > 1,
                canIncrement = state.adults < 6,
                testTagPrefix = "adults",
                onDecrement = onDecrementAdults,
                onIncrement = onIncrementAdults
            )

            PassengerStepperRow(
                title = strings.childrenLabel,
                subtitle = strings.childrenHint,
                count = state.children,
                canDecrement = state.children > 0,
                canIncrement = state.children < 4,
                testTagPrefix = "children",
                onDecrement = onDecrementChildren,
                onIncrement = onIncrementChildren
            )
        }
    }
}

@Composable
private fun <T> SegmentedOptionRow(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            options.forEach { option ->
                val isSelected = option == selected
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(option) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = label(option),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PassengerStepperRow(
    title: String,
    subtitle: String,
    count: Int,
    canDecrement: Boolean,
    canIncrement: Boolean,
    testTagPrefix: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_minus")
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = canDecrement, onClick = onDecrement),
                shape = RoundedCornerShape(12.dp),
                color = if (canDecrement) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease $title",
                        tint = if (canDecrement) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Box(
                modifier = Modifier.width(30.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(targetState = count, label = "${testTagPrefix}_count") { value ->
                    Text(
                        text = value.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_plus")
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = canIncrement, onClick = onIncrement),
                shape = RoundedCornerShape(12.dp),
                color = if (canIncrement) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase $title",
                        tint = if (canIncrement) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FareCalculatorCard(
    fare: FareBreakdown,
    canBook: Boolean,
    strings: AppStrings,
    onBookDemoTicket: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Route,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = strings.fareBreakdown,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            FareRow(
                label = strings.distanceLabel,
                value = "${fare.distanceKm} km"
            )
            FareRow(
                label = strings.routeLabel,
                value = if (strings.isHindi) fare.viaNameHi else fare.viaNameEn
            )
            FareRow(
                label = "${strings.adultFareLabel} (₹${fare.adultSingleFare} × ${fare.adults})",
                value = "₹${fare.adultSingleFare * fare.adults}"
            )
            if (fare.children > 0) {
                FareRow(
                    label = "${strings.childFareLabel} (₹${fare.childSingleFare} × ${fare.children})",
                    value = "₹${fare.childSingleFare * fare.children}"
                )
            }
            if (fare.journeyType == JourneyType.RETURN) {
                FareRow(
                    label = strings.returnMultiplierLabel,
                    value = "₹${fare.totalFare}"
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = strings.totalDemoFare,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.demoBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "₹${fare.totalFare}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.fareNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!canBook) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.sameStationWarning,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onBookDemoTicket,
                enabled = canBook,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("book_demo_ticket_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ConfirmationNumber,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${strings.bookDemoCta} • ₹${fare.totalFare}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun FareRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun LatestTicketQuickCard(
    ticket: DemoTicket,
    strings: AppStrings,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("latest_ticket_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.recentTicketTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${ticket.fromCode} → ${ticket.toCode}  •  ₹${ticket.totalFare}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${ticket.demoRefId} • ${formatShortDate(ticket.bookedAtMillis, strings.isHindi)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Train,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = strings.viewTicket,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
