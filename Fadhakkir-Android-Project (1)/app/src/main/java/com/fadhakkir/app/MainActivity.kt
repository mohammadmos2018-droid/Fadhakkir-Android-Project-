package com.fadhakkir.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.fadhakkir.app.alarm.DhikrAlarmScheduler
import com.fadhakkir.app.data.AppPreferences
import com.fadhakkir.app.data.UserSettings
import com.fadhakkir.app.ui.FadhakkirRootScreen
import com.fadhakkir.app.ui.theme.FadhakkirTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = AppPreferences(this)

        setContent {
            val settings by prefs.settingsFlow.collectAsState(initial = UserSettings())
            val scope = rememberCoroutineScope()

            // طلب إذن الإشعارات على أندرويد 13 فأحدث
            val notifPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = { }
            )

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                DhikrAlarmScheduler.syncAllFromSettings(this@MainActivity, prefs.getSnapshot())
            }

            FadhakkirTheme(darkModeOverride = settings.darkModeOverride) {
                FadhakkirRootScreen(
                    settings = settings,
                    onDarkModeChange = { mode ->
                        scope.launch { prefs.setDarkMode(mode) }
                    },
                    onHijriOffsetChange = { offset ->
                        scope.launch { prefs.setHijriOffset(offset) }
                    },
                    onGeneralReminderChange = { enabled, interval ->
                        lifecycleScope.launch {
                            prefs.updateGeneralReminder(enabled, interval)
                            DhikrAlarmScheduler.syncAllFromSettings(this@MainActivity, prefs.getSnapshot())
                        }
                    },
                    onSaveCustomReminder = { enabled, text, interval, singleDayIso ->
                        lifecycleScope.launch {
                            prefs.updateCustomReminder(enabled, text, interval, singleDayIso)
                            DhikrAlarmScheduler.syncAllFromSettings(this@MainActivity, prefs.getSnapshot())
                        }
                    },
                    onCitySelected = { name, lat, lon, method ->
                        scope.launch { prefs.updateLocation(name, lat, lon, method) }
                    },
                    onOffsetsChanged = { offsets ->
                        scope.launch { prefs.updatePrayerOffsets(offsets) }
                    }
                )
            }
        }
    }
}
