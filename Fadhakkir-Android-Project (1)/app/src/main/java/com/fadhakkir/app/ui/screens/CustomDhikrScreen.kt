package com.fadhakkir.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fadhakkir.app.data.UserSettings
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDhikrScreen(
    settings: UserSettings,
    onSaveCustom: (enabled: Boolean, text: String, intervalMinutes: Int, singleDayIso: String) -> Unit
) {
    var enabled by remember(settings.customReminderEnabled) { mutableStateOf(settings.customReminderEnabled) }
    var text by remember(settings.customDhikrText) { mutableStateOf(settings.customDhikrText) }
    var interval by remember(settings.customIntervalMinutes) { mutableIntStateOf(settings.customIntervalMinutes) }
    val todayIso = LocalDate.now().toString()
    var onlyForToday by remember(settings.singleDayOnlyDateIso) {
        mutableStateOf(settings.singleDayOnlyDateIso == todayIso)
    }
    var savedFeedback by remember { mutableStateOf(false) }

    val intervalOptions = listOf(15, 30, 60, 120, 180)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("إشعارات الذكر المخصص المميزة", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "تُرسل الأذكار المخصصة عبر قناة إشعارات مستقلة بنغمة صوتية ونمط اهتزاز مختلفين عن الإشعارات الدورية.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("تفعيل إشعار الذكر المخصص", style = MaterialTheme.typography.titleMedium)
            Switch(checked = enabled, onCheckedChange = { enabled = it })
        }

        OutlinedTextField(
            value = text,
            onValueChange = { text = it; savedFeedback = false },
            label = { Text("اكتب الذكر المخصص هنا") },
            placeholder = { Text("مثال: اللهم إنك عفو تحب العفو فاعف عني") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("تحديد هذا الذكر وحده لهذا اليوم فقط", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "عند التفعيل سيقتصر التذكير اليوم على هذا الذكر فقط دون بقية الأذكار الدورية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Switch(checked = onlyForToday, onCheckedChange = { onlyForToday = it })
        }

        Text("الفاصل الزمني بين الإشعارات (بالدقائق):", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            intervalOptions.forEach { mins ->
                FilterChip(
                    selected = interval == mins,
                    onClick = { interval = mins },
                    label = { Text("$mins د") }
                )
            }
        }

        Button(
            onClick = {
                onSaveCustom(
                    enabled,
                    text.trim(),
                    interval,
                    if (onlyForToday) todayIso else ""
                )
                savedFeedback = true
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("حفظ وجدولة الذكر المخصص")
        }

        if (savedFeedback) {
            Text(
                text = "تم حفظ الإعدادات وجدولة المنبه الدقيق بنجاح.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
