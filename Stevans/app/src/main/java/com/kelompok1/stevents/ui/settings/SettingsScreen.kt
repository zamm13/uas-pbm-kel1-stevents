package com.kelompok1.stevents.ui.settings

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok1.stevents.R
import com.kelompok1.stevents.data.ThemeMode
import com.kelompok1.stevents.ui.components.CustomReminderDialog
import com.kelompok1.stevents.ui.components.SectionLabel
import com.kelompok1.stevents.ui.components.ShimmerBox
import com.kelompok1.stevents.ui.components.isCustomReminder
import com.kelompok1.stevents.ui.components.reminderLabel
import com.kelompok1.stevents.ui.components.reminderPresets
import com.kelompok1.stevents.ui.theme.steventsCardShadow
import com.kelompok1.stevents.ui.theme.successColor
import com.kelompok1.stevents.ui.theme.warningAmberColor
import com.kelompok1.stevents.ui.theme.warningAmberContainerColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var themeExpanded by remember { mutableStateOf(false) }
    var reminderExpanded by remember { mutableStateOf(false) }
    var showCustomReminderDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
        val alarmGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
        } else true
        viewModel.updatePermissionStatus(notifGranted, alarmGranted)
    }

    if (showCustomReminderDialog) {
        CustomReminderDialog(
            initialMinutes = state.defaultReminderMinutes?.takeIf { isCustomReminder(it) },
            onDismissRequest = { showCustomReminderDialog = false },
            onConfirm = { viewModel.setDefaultReminder(it) }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(stringResource(R.string.kebijakan_privasi)) },
            text = { Text(stringResource(R.string.kebijakan_privasi_isi)) },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    ),
                    onClick = { showPrivacyDialog = false }
                ) {
                    Text(stringResource(R.string.tutup))
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.pengaturan)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "brand") {
                BrandCard()
            }

            if (state.isLoading) {
                item(key = "skeleton") {
                    SettingsSkeleton()
                }
            } else {
                item(key = "tampilan") {
                    SettingsSection(title = stringResource(R.string.tampilan)) {
                        SettingsCard {
                            Box {
                                val themeText = stringResource(
                                    when (state.themeMode) {
                                        ThemeMode.SYSTEM -> R.string.tema_sistem
                                        ThemeMode.LIGHT -> R.string.tema_terang
                                        ThemeMode.DARK -> R.string.tema_gelap
                                    }
                                )
                                SettingsRow(
                                    icon = Icons.Default.Palette,
                                    title = stringResource(R.string.tema),
                                    value = themeText,
                                    onClick = { themeExpanded = true },
                                    trailingIcon = Icons.Default.ExpandMore
                                )
                                DropdownMenu(
                                    expanded = themeExpanded,
                                    onDismissRequest = { themeExpanded = false }
                                ) {
                                    listOf(
                                        ThemeMode.SYSTEM to R.string.tema_sistem,
                                        ThemeMode.LIGHT to R.string.tema_terang,
                                        ThemeMode.DARK to R.string.tema_gelap
                                    ).forEach { (mode, labelRes) ->
                                        DropdownMenuItem(
                                            text = { Text(stringResource(labelRes)) },
                                            onClick = {
                                                viewModel.setThemeMode(mode)
                                                themeExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "pengingat_bawaan") {
                    SettingsSection(title = stringResource(R.string.pengingat)) {
                        SettingsCard {
                            Box {
                                SettingsRow(
                                    icon = Icons.Default.NotificationsActive,
                                    title = stringResource(R.string.pengingat_bawaan),
                                    value = reminderLabel(state.defaultReminderMinutes),
                                    onClick = { reminderExpanded = true },
                                    trailingIcon = Icons.Default.ExpandMore
                                )
                                DropdownMenu(
                                    expanded = reminderExpanded,
                                    onDismissRequest = { reminderExpanded = false }
                                ) {
                                    reminderPresets.forEach { minutes ->
                                        DropdownMenuItem(
                                            text = { Text(reminderLabel(minutes)) },
                                            onClick = {
                                                viewModel.setDefaultReminder(minutes)
                                                reminderExpanded = false
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.kustom)) },
                                        onClick = {
                                            reminderExpanded = false
                                            showCustomReminderDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "izin") {
                    SettingsSection(title = stringResource(R.string.izin)) {
                        PermissionCard(
                            notificationGranted = state.notificationPermissionGranted,
                            exactAlarmGranted = state.exactAlarmPermissionGranted,
                            onOpenNotificationSettings = {
                                context.startActivity(
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    }
                                )
                            },
                            onOpenAlarmSettings = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    context.startActivity(
                                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                    )
                                }
                            }
                        )
                    }
                }

                item(key = "tentang") {
                    SettingsSection(title = stringResource(R.string.tentang)) {
                        SettingsCard {
                            SettingsRow(
                                icon = Icons.Default.Lock,
                                title = stringResource(R.string.kebijakan_privasi),
                                onClick = { showPrivacyDialog = true },
                                trailingIcon = Icons.Default.ChevronRight
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 64.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsRow(
                                icon = Icons.Default.Info,
                                title = stringResource(R.string.versi_aplikasi),
                                value = state.appVersion,
                                showIconContainer = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(
            text = title,
            modifier = Modifier.padding(start = 4.dp)
        )
        content()
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .steventsCardShadow(elevation = 4.dp, shape = shape),
        shape = shape,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(content = { content() })
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    value: String? = null,
    onClick: (() -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    showIconContainer: Boolean = true
) {
    val modifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    } else {
        Modifier.fillMaxWidth()
    }

    Row(
        modifier = modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showIconContainer) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PermissionCard(
    notificationGranted: Boolean,
    exactAlarmGranted: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onOpenAlarmSettings: () -> Unit
) {
    val hasMissingPermission = !notificationGranted || !exactAlarmGranted
    val accent = if (hasMissingPermission) warningAmberColor() else successColor()
    val shape = RoundedCornerShape(20.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .steventsCardShadow(elevation = 4.dp, shape = shape),
        shape = shape,
        color = if (hasMissingPermission) {
            warningAmberContainerColor()
        } else {
            MaterialTheme.colorScheme.surface
        }
    ) {
        Column {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (hasMissingPermission) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.izin),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(
                            if (hasMissingPermission) R.string.perlu_perhatian else R.string.semua_izin_aktif
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasMissingPermission) warningAmberColor() else successColor()
                    )
                }
            }

            HorizontalDivider(
                color = if (hasMissingPermission) {
                    warningAmberColor().copy(alpha = 0.2f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
            )

            PermissionRow(
                title = stringResource(R.string.izin_notifikasi),
                granted = notificationGranted,
                explanation = stringResource(R.string.penjelasan_izin_notifikasi),
                actionLabel = stringResource(R.string.buka_setelan),
                onAction = onOpenNotificationSettings
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = if (hasMissingPermission) {
                    warningAmberColor().copy(alpha = 0.2f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
            )

            PermissionRow(
                title = stringResource(R.string.izin_alarm),
                granted = exactAlarmGranted,
                explanation = stringResource(R.string.penjelasan_izin_alarm),
                actionLabel = stringResource(R.string.buka_setelan),
                onAction = onOpenAlarmSettings
            )
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    explanation: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    val statusColor = if (granted) successColor() else warningAmberColor()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(statusColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(if (granted) R.string.izin_diberikan else R.string.izin_ditolak),
                style = MaterialTheme.typography.labelMedium,
                color = statusColor
            )
        }
        if (!granted) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.secondary
                ),
                onClick = onAction,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun BrandLogo(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sizePx = with(LocalDensity.current) { 48.dp.roundToPx() }
    val logo = remember(context, sizePx) {
        context.packageManager.getApplicationIcon(context.packageName)
            .toBitmap(sizePx, sizePx)
            .asImageBitmap()
    }

    Image(
        bitmap = logo,
        contentDescription = null,
        modifier = modifier.clip(RoundedCornerShape(14.dp)),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun BrandCard() {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .steventsCardShadow(elevation = 6.dp, shape = shape),
        shape = shape,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrandLogo(modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.tagline_aplikasi),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsSkeleton() {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            shape = RoundedCornerShape(20.dp)
        )
        repeat(3) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShimmerBox(
                    modifier = Modifier
                        .width(96.dp)
                        .height(12.dp),
                    shape = RoundedCornerShape(6.dp)
                )
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }
    }
}
