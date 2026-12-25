package com.fadhakkir.app.domain

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PrayerOffsets(
    val fajr: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
)

data class CityPreset(
    val nameAr: String,
    val latitude: Double,
    val longitude: Double,
    val methodName: String
)

data class PrayerDisplayItem(
    val key: String,
    val arabicName: String,
    val formattedTime: String,
    val offsetMinutes: Int,
    val isNext: Boolean
)

object PrayerTimesManager {

    val presetCities = listOf(
        CityPreset("مكة المكرمة", 21.4225, 39.8262, "UMM_AL_QURA"),
        CityPreset("المدينة المنورة", 24.4672, 39.6112, "UMM_AL_QURA"),
        CityPreset("الرياض", 24.7136, 46.6753, "UMM_AL_QURA"),
        CityPreset("جدة", 21.4858, 39.1925, "UMM_AL_QURA"),
        CityPreset("القاهرة", 30.0444, 31.2357, "EGYPTIAN"),
        CityPreset("القدس الشريف", 31.7683, 35.2137, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("عمّان", 31.9454, 35.9284, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("دمشق", 33.5138, 36.2765, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("بغداد", 33.3152, 44.3661, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("الكويت", 29.3759, 47.9774, "KUWAIT"),
        CityPreset("الدوحة", 25.2854, 51.5310, "QATAR"),
        CityPreset("دبي", 25.2048, 55.2708, "DUBAI"),
        CityPreset("الرباط", 34.0209, -6.8416, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("الجزائر", 36.7538, 3.0588, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("تونس", 36.8065, 10.1815, "MUSLIM_WORLD_LEAGUE"),
        CityPreset("إسطنبول", 41.0082, 28.9784, "MUSLIM_WORLD_LEAGUE")
    )

    fun resolveMethod(name: String): CalculationMethod {
        return try {
            CalculationMethod.valueOf(name)
        } catch (_: Exception) {
            CalculationMethod.UMM_AL_QURA
        }
    }

    /**
     * يحسب المواقيت فلكيًا لأي يوم في السنة مع تطبيق إزاحات المستخدم بالدقيقة،
     * مما يجعل المواقيت تتحدث تلقائيًا طوال العام مع تعاقب الفصول.
     */
    fun calculateForDate(
        latitude: Double,
        longitude: Double,
        offsets: PrayerOffsets,
        methodName: String = "UMM_AL_QURA",
        date: Date = Date()
    ): PrayerTimes {
        val coordinates = Coordinates(latitude, longitude)
        val components = DateComponents.from(date)
        val params = resolveMethod(methodName).parameters
        params.adjustments.fajr = offsets.fajr
        params.adjustments.dhuhr = offsets.dhuhr
        params.adjustments.asr = offsets.asr
        params.adjustments.maghrib = offsets.maghrib
        params.adjustments.isha = offsets.isha
        return PrayerTimes(coordinates, components, params)
    }

    fun getDisplayList(
        latitude: Double,
        longitude: Double,
        offsets: PrayerOffsets,
        methodName: String = "UMM_AL_QURA",
        date: Date = Date()
    ): List<PrayerDisplayItem> {
        val pt = calculateForDate(latitude, longitude, offsets, methodName, date)
        val next = pt.nextPrayer()
        val formatter = SimpleDateFormat("hh:mm a", Locale("ar"))

        return listOf(
            PrayerDisplayItem("fajr", "الفجر", formatter.format(pt.fajr), offsets.fajr, next == Prayer.FAJR),
            PrayerDisplayItem("dhuhr", "الظهر", formatter.format(pt.dhuhr), offsets.dhuhr, next == Prayer.DHUHR),
            PrayerDisplayItem("asr", "العصر", formatter.format(pt.asr), offsets.asr, next == Prayer.ASR),
            PrayerDisplayItem("maghrib", "المغرب", formatter.format(pt.maghrib), offsets.maghrib, next == Prayer.MAGHRIB),
            PrayerDisplayItem("isha", "العشاء", formatter.format(pt.isha), offsets.isha, next == Prayer.ISHA)
        )
    }
}
