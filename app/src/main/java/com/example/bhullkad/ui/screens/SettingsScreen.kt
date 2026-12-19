package com.example.bhullkad.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bhullkad.data.ThemeMode
import com.example.bhullkad.notifications.NotificationHelper
import com.example.bhullkad.ui.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val resetHour by viewModel.resetHour.collectAsStateWithLifecycle()
    val resetMinute by viewModel.resetMinute.collectAsStateWithLifecycle()

    val todoRemindersEnabled by viewModel.todoRemindersEnabled.collectAsStateWithLifecycle()
    val quietHoursEnabled by viewModel.quietHoursEnabled.collectAsStateWithLifecycle()
    val quietHoursStartHour by viewModel.quietHoursStartHour.collectAsStateWithLifecycle()
    val quietHoursStartMinute by viewModel.quietHoursStartMinute.collectAsStateWithLifecycle()
    val quietHoursEndHour by viewModel.quietHoursEndHour.collectAsStateWithLifecycle()
    val quietHoursEndMinute by viewModel.quietHoursEndMinute.collectAsStateWithLifecycle()
    val calendarRemindersEnabled by viewModel.calendarRemindersEnabled.collectAsStateWithLifecycle()

    var pendingPermissionAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val action = pendingPermissionAction
        pendingPermissionAction = null
        if (granted) {
            action?.invoke()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Allow notification permission in Settings to receive reminders.")
            }
        }
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                pendingPermissionAction = action
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        action()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            ThemeSettingRow(themeMode = themeMode, onThemeSelected = viewModel::setThemeMode)
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            ResetTimeRow(hour = resetHour, minute = resetMinute, onTimeSet = viewModel::setResetTime)
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            Text(
                text = "Notifications",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 4.dp),
            )

            SwitchSettingRow(
                icon = Icons.Default.NotificationsActive,
                title = "Pending To-Do Reminders",
                subtitle = "Remind me every 2 hours when tasks are pending",
                checked = todoRemindersEnabled,
                onCheckedChange = { enabled ->
                    if (enabled) {
                        runWithNotificationPermission {
                            viewModel.setTodoRemindersEnabled(true)
                        }
                    } else {
                        viewModel.setTodoRemindersEnabled(false)
                    }
                },
            )

            SwitchSettingRow(
                icon = Icons.Default.Bedtime,
                title = "Quiet Hours",
                subtitle = "Pause 2-hour alerts between ${formatTime(quietHoursStartHour, quietHoursStartMinute)} and ${formatTime(quietHoursEndHour, quietHoursEndMinute)}",
                checked = quietHoursEnabled,
                onCheckedChange = viewModel::setQuietHoursEnabled,
            )

            AnimatedVisibility(visible = quietHoursEnabled) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    QuietTimePickerRow(
                        label = "Start Time",
                        hour = quietHoursStartHour,
                        minute = quietHoursStartMinute,
                        onTimeSet = viewModel::setQuietHoursStart,
                    )
                    QuietTimePickerRow(
                        label = "End Time",
                        hour = quietHoursEndHour,
                        minute = quietHoursEndMinute,
                        onTimeSet = viewModel::setQuietHoursEnd,
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp),
            )

            SwitchSettingRow(
                icon = Icons.Default.Event,
                title = "Calendar Event Reminders",
                subtitle = "Daily summary at 6:00 AM for today's events",
                checked = calendarRemindersEnabled,
                onCheckedChange = { enabled ->
                    if (enabled) {
                        runWithNotificationPermission {
                            viewModel.setCalendarRemindersEnabled(true)
                        }
                    } else {
                        viewModel.setCalendarRemindersEnabled(false)
                    }
                },
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    runWithNotificationPermission {
                        val sent = NotificationHelper.showTestNotification(context)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                if (sent) {
                                    "Test notification sent!"
                                } else {
                                    "Notifications are disabled in system settings."
                                }
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            ) {
                Icon(Icons.Default.Notifications, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Test Notification")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SwitchSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(24.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun QuietTimePickerRow(
    label: String,
    hour: Int,
    minute: Int,
    onTimeSet: (Int, Int) -> Unit,
) {
    val context = LocalContext.current
    val formatted = remember(hour, minute) { formatTime(hour, minute) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                TimePickerDialog(
                    context,
                    { _, h, m -> onTimeSet(h, m) },
                    hour,
                    minute,
                    false,
                ).show()
            }
            .padding(start = 72.dp, end = 24.dp, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = formatted,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun ThemeSettingRow(themeMode: ThemeMode, onThemeSelected: (ThemeMode) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = true }
            .padding(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icon = when (themeMode) {
            ThemeMode.LIGHT -> Icons.Default.LightMode
            ThemeMode.DARK -> Icons.Default.DarkMode
            ThemeMode.SYSTEM -> Icons.Default.SettingsSuggest
        }
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(24.dp))
        Column {
            Text("App Theme", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = when (themeMode) {
                    ThemeMode.LIGHT -> "Light"
                    ThemeMode.DARK -> "Dark"
                    ThemeMode.SYSTEM -> "System default"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("System default") },
                onClick = { onThemeSelected(ThemeMode.SYSTEM); expanded = false }
            )
            DropdownMenuItem(
                text = { Text("Light") },
                onClick = { onThemeSelected(ThemeMode.LIGHT); expanded = false }
            )
            DropdownMenuItem(
                text = { Text("Dark") },
                onClick = { onThemeSelected(ThemeMode.DARK); expanded = false }
            )
        }
    }
}

@Composable
private fun ResetTimeRow(hour: Int, minute: Int, onTimeSet: (Int, Int) -> Unit) {
    val context = LocalContext.current
    val formattedTime = remember(hour, minute) { formatTime(hour, minute) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                TimePickerDialog(
                    context,
                    { _, h, m -> onTimeSet(h, m) },
                    hour,
                    minute,
                    false
                ).show()
            }
            .padding(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(24.dp))
        Column {
            Text("Daily Reset Time", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Clears completed tasks at $formattedTime",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatTime(hour: Int, minute: Int): String {
    val amPm = if (hour >= 12) "PM" else "AM"
    val h = if (hour % 12 == 0) 12 else hour % 12
    val m = minute.toString().padStart(2, '0')
    return "$h:$m $amPm"
}
