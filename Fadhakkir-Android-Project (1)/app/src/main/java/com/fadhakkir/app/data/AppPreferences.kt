package com.fadhakkir.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.fadhakkir.app.domain.PrayerOffsets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fadhakkir_prefs")

data class UserSettings(
    val darkModeOverride: Int = 0, // 0 = النظام، 1 = نهاري، 2 = ليلي
    val hijriOffset: Int = 0,      // -3 إلى +3 أيام
    val generalReminderEnabled: Boolean = true,
    val generalIntervalMinutes: Int = 60,
    val customReminderEnabled: Boolean = false,
    val customDhikrText: String = "",
    val customIntervalMinutes: Int = 30,
    val singleDayOnlyDateIso: String = "", // مثال: 2026-05-26 لتخصيص ذكر واحد ليوم محدد فقط
    val cityName: String = "مكة المكرمة",
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val prayerMethodName: String = "UMM_AL_QURA",
    val prayerOffsets: PrayerOffsets = PrayerOffsets()
)

class AppPreferences(private val context: Context) {

    private object Keys {
        val DARK_MODE = intPreferencesKey("dark_mode")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val GENERAL_ENABLED = booleanPreferencesKey("general_enabled")
        val GENERAL_INTERVAL = intPreferencesKey("general_interval")
        val CUSTOM_ENABLED = booleanPreferencesKey("custom_enabled")
        val CUSTOM_TEXT = stringPreferencesKey("custom_text")
        val CUSTOM_INTERVAL = intPreferencesKey("custom_interval")
        val SINGLE_DAY_ISO = stringPreferencesKey("single_day_iso")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val PRAYER_METHOD = stringPreferencesKey("prayer_method")
        val OFFSET_FAJR = intPreferencesKey("offset_fajr")
        val OFFSET_DHUHR = intPreferencesKey("offset_dhuhr")
        val OFFSET_ASR = intPreferencesKey("offset_asr")
        val OFFSET_MAGHRIB = intPreferencesKey("offset_maghrib")
        val OFFSET_ISHA = intPreferencesKey("offset_isha")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            darkModeOverride = prefs[Keys.DARK_MODE] ?: 0,
            hijriOffset = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-3, 3),
            generalReminderEnabled = prefs[Keys.GENERAL_ENABLED] ?: true,
            generalIntervalMinutes = prefs[Keys.GENERAL_INTERVAL] ?: 60,
            customReminderEnabled = prefs[Keys.CUSTOM_ENABLED] ?: false,
            customDhikrText = prefs[Keys.CUSTOM_TEXT] ?: "",
            customIntervalMinutes = prefs[Keys.CUSTOM_INTERVAL] ?: 30,
            singleDayOnlyDateIso = prefs[Keys.SINGLE_DAY_ISO] ?: "",
            cityName = prefs[Keys.CITY_NAME] ?: "مكة المكرمة",
            latitude = prefs[Keys.LATITUDE] ?: 21.4225,
            longitude = prefs[Keys.LONGITUDE] ?: 39.8262,
            prayerMethodName = prefs[Keys.PRAYER_METHOD] ?: "UMM_AL_QURA",
            prayerOffsets = PrayerOffsets(
                fajr = prefs[Keys.OFFSET_FAJR] ?: 0,
                dhuhr = prefs[Keys.OFFSET_DHUHR] ?: 0,
                asr = prefs[Keys.OFFSET_ASR] ?: 0,
                maghrib = prefs[Keys.OFFSET_MAGHRIB] ?: 0,
                isha = prefs[Keys.OFFSET_ISHA] ?: 0
            )
        )
    }

    suspend fun getSnapshot(): UserSettings = settingsFlow.first()

    suspend fun setDarkMode(mode: Int) {
        context.dataStore.edit { it[Keys.DARK_MODE] = mode }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-3, 3) }
    }

    suspend fun updateGeneralReminder(enabled: Boolean, intervalMinutes: Int) {
        context.dataStore.edit {
            it[Keys.GENERAL_ENABLED] = enabled
            it[Keys.GENERAL_INTERVAL] = intervalMinutes.coerceAtLeast(15)
        }
    }

    suspend fun updateCustomReminder(
        enabled: Boolean,
        text: String,
        intervalMinutes: Int,
        singleDayOnlyDateIso: String
    ) {
        context.dataStore.edit {
            it[Keys.CUSTOM_ENABLED] = enabled
            it[Keys.CUSTOM_TEXT] = text
            it[Keys.CUSTOM_INTERVAL] = intervalMinutes.coerceAtLeast(10)
            it[Keys.SINGLE_DAY_ISO] = singleDayOnlyDateIso
        }
    }

    suspend fun updateLocation(city: String, lat: Double, lon: Double, methodName: String) {
        context.dataStore.edit {
            it[Keys.CITY_NAME] = city
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
            it[Keys.PRAYER_METHOD] = methodName
        }
    }

    suspend fun updatePrayerOffsets(offsets: PrayerOffsets) {
        context.dataStore.edit {
            it[Keys.OFFSET_FAJR] = offsets.fajr
            it[Keys.OFFSET_DHUHR] = offsets.dhuhr
            it[Keys.OFFSET_ASR] = offsets.asr
            it[Keys.OFFSET_MAGHRIB] = offsets.maghrib
            it[Keys.OFFSET_ISHA] = offsets.isha
        }
    }
}
