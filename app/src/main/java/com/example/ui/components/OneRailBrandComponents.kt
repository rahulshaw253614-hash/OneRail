package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.RailCorridor
import com.example.ui.theme.DemoAmberBg
import com.example.ui.theme.DemoAmberBorder
import com.example.ui.theme.DemoAmberDarkBg
import com.example.ui.theme.DemoAmberDarkText
import com.example.ui.theme.DemoAmberText
import com.example.ui.theme.LineBangaonColor
import com.example.ui.theme.LineCircularColor
import com.example.ui.theme.LineMainColor
import com.example.ui.theme.LineSouthColor
import com.example.ui.theme.RailCobalt
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun corridorColor(corridor: RailCorridor): Color = when (corridor) {
    RailCorridor.HUB -> RailCobalt
    RailCorridor.MAIN -> LineMainColor
    RailCorridor.BANGAON -> LineBangaonColor
    RailCorridor.SOUTH -> LineSouthColor
    RailCorridor.CIRCULAR -> LineCircularColor
}

fun corridorLabel(corridor: RailCorridor, isHindi: Boolean): String =
    if (isHindi) corridor.labelHi else corridor.labelEn

fun formatDateTime(millis: Long, isHindi: Boolean): String {
    val locale = if (isHindi) Locale("hi", "IN") else Locale("en", "IN")
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", locale).format(Date(millis))
}

fun formatShortDate(millis: Long, isHindi: Boolean): String {
    val locale = if (isHindi) Locale("hi", "IN") else Locale("en", "IN")
    return SimpleDateFormat("dd MMM, hh:mm a", locale).format(Date(millis))
}

/**
 * Displays the official OneRail blue rounded-square logo with the white train emblem
 * without redesigning or replacing the asset.
 */
@Composable
fun OneRailLogoBadge(
    size: Dp,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.White.copy(alpha = 0.25f)
) {
    val corner = size * 0.24f
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.app_icon_sealdah)
    } else {
        null
    }
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(corner),
        color = RailCobalt,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp
    ) {
        AsyncImage(
            model = R.drawable.app_icon_sealdah,
            contentDescription = "OneRail Logo",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.clip(RoundedCornerShape(corner))
        )
    }
}

@Composable
fun OneRailTopBar(
    strings: AppStrings,
    currentLanguage: AppLanguage,
    onLanguageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OneRailLogoBadge(size = 40.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.2).sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    DemoPillBadge(label = strings.demoBadge)
                }
                Text(
                    text = strings.divisionSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            // Instant EN / हिं language switcher with >= 48.dp touch target
            Surface(
                modifier = Modifier
                    .testTag("language_switch_button")
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onLanguageClick),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = strings.languageTitle,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (currentLanguage == AppLanguage.ENGLISH) "हिं" else "EN",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun DemoPillBadge(
    label: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val bg = if (isDark) DemoAmberDarkBg else DemoAmberBg
    val fg = if (isDark) DemoAmberDarkText else DemoAmberText
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun DemoNoticeBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val bg = if (isDark) DemoAmberDarkBg else DemoAmberBg
    val fg = if (isDark) DemoAmberDarkText else DemoAmberText
    val border = if (isDark) DemoAmberDarkText.copy(alpha = 0.25f) else DemoAmberBorder
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = fg
            )
        }
    }
}
