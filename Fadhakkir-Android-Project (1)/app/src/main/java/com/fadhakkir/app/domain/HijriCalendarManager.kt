package com.fadhakkir.app.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

data class IslamicDayInfo(
    val arabicDayName: String,
    val formattedHijriDate: String,
    val hijriDay: Int,
    val hijriMonth: Int,
    val hijriYear: Int,
    val isFriday: Boolean,
    val isArafah: Boolean,
    val specialOccasionTitle: String?,
    val specialDhikr: String?
)

object HijriCalendarManager {

    private val hijriMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val arabicDays = mapOf(
        DayOfWeek.SATURDAY to "السبت",
        DayOfWeek.SUNDAY to "الأحد",
        DayOfWeek.MONDAY to "الإثنين",
        DayOfWeek.TUESDAY to "الثلاثاء",
        DayOfWeek.WEDNESDAY to "الأربعاء",
        DayOfWeek.THURSDAY to "الخميس",
        DayOfWeek.FRIDAY to "الجمعة"
    )

    fun getTodayInfo(dayOffset: Int = 0): IslamicDayInfo {
        val today = LocalDate.now()
        val safeOffset = dayOffset.coerceIn(-3, 3)
        val adjustedDate = today.plusDays(safeOffset.toLong())
        val hijri = HijrahDate.from(adjustedDate)

        val day = hijri.get(ChronoField.DAY_OF_MONTH)
        val month = hijri.get(ChronoField.MONTH_OF_YEAR)
        val year = hijri.get(ChronoField.YEAR)

        val isFriday = today.dayOfWeek == DayOfWeek.FRIDAY
        val isArafah = (month == 12 && day == 9)

        val (occasionTitle, specialDhikr) = when {
            isArafah -> "يوم عرفة المبارك (٩ ذو الحجة)" to
                "لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير"
            isFriday -> "يوم الجمعة المبارك" to
                "أكثروا من الصلاة على النبي ﷺ — اللهم صلِّ وسلم وبارك على نبينا محمد"
            else -> null to null
        }

        val monthName = hijriMonths[(month - 1).coerceIn(0, 11)]
        return IslamicDayInfo(
            arabicDayName = arabicDays[today.dayOfWeek] ?: "",
            formattedHijriDate = "$day $monthName ${year}هـ",
            hijriDay = day,
            hijriMonth = month,
            hijriYear = year,
            isFriday = isFriday,
            isArafah = isArafah,
            specialOccasionTitle = occasionTitle,
            specialDhikr = specialDhikr
        )
    }
}
