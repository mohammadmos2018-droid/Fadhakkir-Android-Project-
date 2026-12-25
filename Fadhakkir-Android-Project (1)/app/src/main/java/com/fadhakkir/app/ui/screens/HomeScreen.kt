package com.fadhakkir.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fadhakkir.app.alarm.DhikrAlarmScheduler
import com.fadhakkir.app.data.AdhkarRepository
import com.fadhakkir.app.data.UserSettings
import com.fadhakkir.app.domain.HijriCalendarManager
import com.fadhakkir.app.domain.PrayerTimesManager
import com.fadhakkir.app.ui.theme.LocalUthmanicFont
import java.time.LocalDate

@Composable
fun HomeScreen(
    settings: UserSettings,
    onOpenAdhkar: () -> Unit,
    onOpenPrayers: () -> Unit
) {
    val context = LocalContext.current
    val uthmanicFont = LocalUthmanicFont.current
    val dayInfo = remember(settings.hijriOffset) {
        HijriCalendarManager.getTodayInfo(settings.hijriOffset)
    }
    val prayers = remember(settings.latitude, settings.longitude, settings.prayerOffsets, settings.prayerMethodName) {
        PrayerTimesManager.getDisplayList(
            settings.latitude,
            settings.longitude,
            settings.prayerOffsets,
            settings.prayerMethodName
        )
    }
    val nextPrayer = prayers.firstOrNull { it.isNext } ?: prayers.first()
    val canExactAlarm = DhikrAlarmScheduler.canScheduleExact(context)
    val todayIso = LocalDate.now().toString()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // بطاقة التاريخ الهجري
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "${dayInfo.arabicDayName} — ${dayInfo.formattedHijriDate}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "تقويم أم القرى (الإزاحة الحالية: ${settings.hijriOffset} يوم)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // تنبيه إذن المنبه الدقيق لأندرويد 12 فأحدث
        if (!canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "تفعيل التنبيهات الدقيقة",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "لضمان وصول إشعارات الأذكار في وقتها الدقيق حتى أثناء سكون الهاتف، يُرجى السماح بإذن المنبهات الدقيقة.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = {
                            val intent = Intent(
                                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        }
                    ) {
                        Icon(Icons.Rounded.Alarm, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("السماح بالتنبيهات الدقيقة")
                    }
                }
            }
        }

        // بطاقة آية الكهف بالخط العثماني
        ElevatedCard(
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = AdhkarRepository.SURAH_AL_KAHF_24,
                    fontFamily = uthmanicFont,
                    fontSize = 24.sp,
                    lineHeight = 42.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = AdhkarRepository.SURAH_AL_KAHF_REF,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // بطاقة مناسبة اليوم التلقائية (يوم الجمعة أو يوم عرفة)
        if (dayInfo.specialOccasionTitle != null && dayInfo.specialDhikr != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Text(
                            text = dayInfo.specialOccasionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Text(
                        text = dayInfo.specialDhikr,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 28.sp
                    )
                }
            }
        }

        // بطاقة الذكر المخصص ليوم واحد إذا كان مفعلاً اليوم
        if (settings.customReminderEnabled && settings.customDhikrText.isNotBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val label = if (settings.singleDayOnlyDateIso == todayIso) {
                        "ذِكرك المخصص لهذا اليوم فقط"
                    } else {
                        "ذِكرك المخصص النشط (كل ${settings.customIntervalMinutes} دقيقة)"
                    }
                    Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(text = settings.customDhikrText, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        // ملخص الصلاة القادمة
        ElevatedCard(
            onClick = onOpenPrayers,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "الصلاة القادمة (${settings.cityName})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Text(text = "صلاة ${nextPrayer.arabicName}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = nextPrayer.formattedTime,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // زر سريع لأذكار الصباح والمساء
        Button(
            onClick = onOpenAdhkar,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("فتح أذكار الصباح والمساء", style = MaterialTheme.typography.titleMedium)
        }
    }
}
