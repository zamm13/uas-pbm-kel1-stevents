package com.kelompok1.stevents.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kelompok1.stevents.R
import com.kelompok1.stevents.data.Kategori
import com.kelompok1.stevents.ui.theme.IllustrationAccent
import com.kelompok1.stevents.ui.theme.LocalSteventsDarkTheme
import com.kelompok1.stevents.ui.theme.accentColor
import com.kelompok1.stevents.ui.theme.kategoriColor
import com.kelompok1.stevents.ui.theme.steventsHeaderGradient

@Composable
fun kategoriLabel(kategori: Kategori): String = when (kategori) {
    Kategori.KULIAH -> stringResource(R.string.kuliah)
    Kategori.UJIAN -> stringResource(R.string.ujian)
    Kategori.ACARA -> stringResource(R.string.acara)
    Kategori.ORGANISASI -> stringResource(R.string.organisasi)
}

fun kategoriIcon(kategori: Kategori): ImageVector = when (kategori) {
    Kategori.KULIAH -> Icons.AutoMirrored.Filled.MenuBook
    Kategori.UJIAN -> Icons.Default.Edit
    Kategori.ACARA -> Icons.Default.Star
    Kategori.ORGANISASI -> Icons.Default.Group
}

@Composable
fun reminderLabel(minutes: Int?): String = when (minutes) {
    null -> stringResource(R.string.tanpa_pengingat)
    10 -> stringResource(R.string.menit_sebelum, 10)
    60 -> stringResource(R.string.jam_sebelum)
    1440 -> stringResource(R.string.hari_sebelum)
    else -> stringResource(R.string.menit_sebelum, minutes)
}

@Composable
fun SteventsPill(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingIconTint: Color? = null,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primary,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) selectedContainerColor else MaterialTheme.colorScheme.surface,
        label = "chipContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) selectedContentColor else MaterialTheme.colorScheme.onSurface,
        label = "chipContent"
    )
    val iconContainerColor by animateColorAsState(
        targetValue = if (selected) Color.White else Color.Transparent,
        label = "chipIconContainer"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) {
            leadingIconTint ?: selectedContentColor
        } else {
            leadingIconTint ?: MaterialTheme.colorScheme.onSurface
        },
        label = "chipIcon"
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { this.selected = selected },
        shape = RoundedCornerShape(50),
        color = containerColor,
        contentColor = contentColor,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CategoryPill(
    kategori: Kategori?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val label = if (kategori == null) stringResource(R.string.semua) else kategoriLabel(kategori)
    val isDark = LocalSteventsDarkTheme.current
    val iconTint = when {
        kategori == null -> null
        selected -> kategoriColor(kategori, isDark = false)
        else -> kategoriColor(kategori, isDark = isDark)
    }

    SteventsPill(
        selected = selected,
        onClick = onClick,
        label = label,
        leadingIcon = kategori?.let { kategoriIcon(it) },
        leadingIconTint = iconTint
    )
}

@Composable
fun CategoryFilterRow(
    selectedFilter: Kategori?,
    onSelectFilter: (Kategori?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CategoryPill(
            kategori = null,
            selected = selectedFilter == null,
            onClick = { onSelectFilter(null) }
        )
        Kategori.entries.forEach { kategori ->
            CategoryPill(
                kategori = kategori,
                selected = selectedFilter == kategori,
                onClick = { onSelectFilter(kategori) }
            )
        }
    }
}

@Composable
fun CategorySelector(
    selected: Kategori,
    onSelect: (Kategori) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Kategori.entries.forEach { kategori ->
            CategoryPill(
                kategori = kategori,
                selected = selected == kategori,
                onClick = { onSelect(kategori) }
            )
        }
    }
}

@Composable
fun EmptyCalendarIllustration(modifier: Modifier = Modifier) {
    val gradient = steventsHeaderGradient()
    val lineColor = MaterialTheme.colorScheme.primaryContainer
    val accent = accentColor()
    Box(
        modifier = modifier
            .size(88.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(gradient)
            .padding(14.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val ringW = w * 0.12f
            val ringH = h * 0.26f
            drawRoundRect(
                color = IllustrationAccent,
                topLeft = Offset(w * 0.24f, 0f),
                size = Size(ringW, ringH),
                cornerRadius = CornerRadius(ringW / 2f, ringW / 2f)
            )
            drawRoundRect(
                color = IllustrationAccent,
                topLeft = Offset(w * 0.64f, 0f),
                size = Size(ringW, ringH),
                cornerRadius = CornerRadius(ringW / 2f, ringW / 2f)
            )

            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.06f, h * 0.15f),
                size = Size(w * 0.88f, h * 0.78f),
                cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
            )

            drawLine(
                color = lineColor,
                start = Offset(w * 0.25f, h * 0.45f),
                end = Offset(w * 0.75f, h * 0.45f),
                strokeWidth = w * 0.07f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = lineColor,
                start = Offset(w * 0.25f, h * 0.66f),
                end = Offset(w * 0.55f, h * 0.66f),
                strokeWidth = w * 0.07f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = accent,
                radius = w * 0.05f,
                center = Offset(w * 0.72f, h * 0.66f)
            )
        }
    }
}
