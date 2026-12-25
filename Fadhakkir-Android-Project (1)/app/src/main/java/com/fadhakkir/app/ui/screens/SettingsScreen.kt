package com.fadhakkir.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fadhakkir.app.data.UserSettings
import com.fadhakkir.app.domain.HijriCalendarManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onDarkModeChange: (Int) -> Unit,
    onHijriOffsetChange: (Int) -> Unit,
    onGeneralReminderChange: (Boolean, Int) -> Unit
) {
    val dayInfo = remember(settings.hijriOffset) {
        HijriCalendarManager.getTodayInfo(settings.hijriOffset)
    }
    val generalIntervals = listOf(15, 30, 60, 120, 180)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // المظهر والوضع الليلي
        ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("المظهر والوضع الليلي", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "تلقائي", 1 to "نهاري", 2 to "ليلي").forEach { (mode, label) ->
                        FilterChip(
                            selected = settings.darkModeOverride == mode,
                            onClick = { onDarkModeChange(mode) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        // تعديل التقويم الهجري (-3 إلى +3 أيام)
        ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ضبط التقويم الهجري (أم القرى)", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "التاريخ المعروض حاليًا: ${dayInfo.formattedHijriDate}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("إزاحة اليوم (-٣ إلى +٣):", style = MaterialTheme.typography.bodyMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onHijriOffsetChange((settings.hijriOffset - 1).coerceIn(-3, 3)) }
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص يوم")
                        }
                        Text("${settings.hijriOffset} يوم", style = MaterialTheme.typography.titleSmall)
                        IconButton(
                            onClick = { onHijriOffsetChange((settings.hijriOffset + 1).coerceIn(-3, 3)) }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "زيادة يوم")
                        }
                    }
                }
            }
        }

        // إعدادات التذكير الدوري بالأذكار
        ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("التذكير الدوري بالأذكار", style = MaterialTheme.typography.titleMedium)
                    Switch(
                        checked = settings.generalReminderEnabled,
                        onCheckedChange = { onGeneralReminderChange(it, settings.generalIntervalMinutes) }
                    )
                }
                Text("الفاصل الزمني بين الأذكار الدورية:", style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    generalIntervals.forEach { mins ->
                        FilterChip(
                            selected = settings.generalIntervalMinutes == mins,
                            onClick = { onGeneralReminderChange(settings.generalReminderEnabled, mins) },
                            label = { Text("$mins د") }
                        )
                    }
                }
            }
        }

        // معلومات المرجعية الشرعية
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("عن تطبيق فَذَكِّر", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "جميع الأذكار مستقاة من السنة النبوية الصحيحة وفق مرجعية الموسوعة الحديثية (الدرر السنية). يعمل التطبيق محليًا بدعم كامل لمعماريتي 32 بت و 64 بت.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
