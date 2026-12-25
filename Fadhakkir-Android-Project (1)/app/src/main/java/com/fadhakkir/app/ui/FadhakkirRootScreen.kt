package com.fadhakkir.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.fadhakkir.app.data.UserSettings
import com.fadhakkir.app.domain.PrayerOffsets
import com.fadhakkir.app.ui.screens.*

private enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("الرئيسية", Icons.Rounded.Home),
    ADHKAR("الأذكار", Icons.Rounded.AutoStories),
    PRAYERS("المواقيت", Icons.Rounded.AccessTime),
    CUSTOM("مخصص", Icons.Rounded.NotificationsActive),
    SETTINGS("الإعدادات", Icons.Rounded.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FadhakkirRootScreen(
    settings: UserSettings,
    onDarkModeChange: (Int) -> Unit,
    onHijriOffsetChange: (Int) -> Unit,
    onGeneralReminderChange: (Boolean, Int) -> Unit,
    onSaveCustomReminder: (Boolean, String, Int, String) -> Unit,
    onCitySelected: (String, Double, Double, String) -> Unit,
    onOffsetsChanged: (PrayerOffsets) -> Unit
) {
    var currentTab by remember { mutableStateOf(AppTab.HOME) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (currentTab == AppTab.HOME) "فَذَكِّر" else currentTab.label,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentTab) {
                AppTab.HOME -> HomeScreen(
                    settings = settings,
                    onOpenAdhkar = { currentTab = AppTab.ADHKAR },
                    onOpenPrayers = { currentTab = AppTab.PRAYERS }
                )
                AppTab.ADHKAR -> AdhkarScreen()
                AppTab.PRAYERS -> PrayerTimesScreen(
                    settings = settings,
                    onCitySelected = onCitySelected,
                    onOffsetsChanged = onOffsetsChanged
                )
                AppTab.CUSTOM -> CustomDhikrScreen(
                    settings = settings,
                    onSaveCustom = onSaveCustomReminder
                )
                AppTab.SETTINGS -> SettingsScreen(
                    settings = settings,
                    onDarkModeChange = onDarkModeChange,
                    onHijriOffsetChange = onHijriOffsetChange,
                    onGeneralReminderChange = onGeneralReminderChange
                )
            }
        }
    }
}
