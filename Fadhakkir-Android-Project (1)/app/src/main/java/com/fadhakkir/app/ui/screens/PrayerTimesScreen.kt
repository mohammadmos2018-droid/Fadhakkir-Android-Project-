package com.fadhakkir.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fadhakkir.app.data.UserSettings
import com.fadhakkir.app.domain.PrayerDisplayItem
import com.fadhakkir.app.domain.PrayerOffsets
import com.fadhakkir.app.domain.PrayerTimesManager

@Composable
fun PrayerTimesScreen(
    settings: UserSettings,
    onCitySelected: (String, Double, Double, String) -> Unit,
    onOffsetsChanged: (PrayerOffsets) -> Unit
) {
    var showCityMenu by remember { mutableStateOf(false) }

    val prayers = remember(
        settings.latitude,
        settings.longitude,
        settings.prayerOffsets,
        settings.prayerMethodName
    ) {
        PrayerTimesManager.getDisplayList(
            settings.latitude,
            settings.longitude,
            settings.prayerOffsets,
            settings.prayerMethodName
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("المدينة الحالية", style = MaterialTheme.typography.labelMedium)
                            Text(settings.cityName, style = MaterialTheme.typography.titleLarge)
                        }
                        Box {
                            OutlinedButton(onClick = { showCityMenu = true }) {
                                Text("تغيير المدينة")
                            }
                            DropdownMenu(
                                expanded = showCityMenu,
                                onDismissRequest = { showCityMenu = false }
                            ) {
                                PrayerTimesManager.presetCities.forEach { city ->
                                    DropdownMenuItem(
                                        text = { Text(city.nameAr) },
                                        onClick = {
                                            showCityMenu = false
                                            onCitySelected(city.nameAr, city.latitude, city.longitude, city.methodName)
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = "أي تعديل بالدقيقة (الإزاحة) يُضاف تلقائيًا إلى الحساب الفلكي طوال أيام السنة مع تعاقب الفصول.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        items(prayers, key = { it.key }) { prayer ->
            PrayerOffsetCard(
                item = prayer,
                onAdjust = { delta ->
                    val cur = settings.prayerOffsets
                    val updated = when (prayer.key) {
                        "fajr" -> cur.copy(fajr = (cur.fajr + delta).coerceIn(-30, 30))
                        "dhuhr" -> cur.copy(dhuhr = (cur.dhuhr + delta).coerceIn(-30, 30))
                        "asr" -> cur.copy(asr = (cur.asr + delta).coerceIn(-30, 30))
                        "maghrib" -> cur.copy(maghrib = (cur.maghrib + delta).coerceIn(-30, 30))
                        "isha" -> cur.copy(isha = (cur.isha + delta).coerceIn(-30, 30))
                        else -> cur
                    }
                    onOffsetsChanged(updated)
                }
            )
        }
    }
}

@Composable
private fun PrayerOffsetCard(
    item: PrayerDisplayItem,
    onAdjust: (Int) -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (item.isNext) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = item.arabicName, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = item.formattedTime,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onAdjust(-1) }) {
                    Icon(Icons.Rounded.Remove, contentDescription = "إنقاص دقيقة")
                }
                Text(
                    text = "${if (item.offsetMinutes > 0) "+" else ""}${item.offsetMinutes} د",
                    style = MaterialTheme.typography.titleSmall
                )
                IconButton(onClick = { onAdjust(1) }) {
                    Icon(Icons.Rounded.Add, contentDescription = "زيادة دقيقة")
                }
            }
        }
    }
}
