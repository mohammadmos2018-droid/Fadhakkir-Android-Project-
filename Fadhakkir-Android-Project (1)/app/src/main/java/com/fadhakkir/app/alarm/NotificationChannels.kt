package com.fadhakkir.app.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build

object NotificationChannels {
    const val GENERAL_CHANNEL_ID = "fadhakkir_general_dhikr"
    const val CUSTOM_CHANNEL_ID = "fadhakkir_custom_dhikr"

    fun createAll(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)

            val generalAudio = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val generalChannel = NotificationChannel(
                GENERAL_CHANNEL_ID,
                "الأذكار الدورية والمناسبات",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات الأذكار الدورية، أذكار الصباح والمساء، وتذكيرات الجمعة وعرفة"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 220, 150, 220)
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                    generalAudio
                )
            }

            val customAudio = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val customChannel = NotificationChannel(
                CUSTOM_CHANNEL_ID,
                "الأذكار المخصصة (مميزة)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "قناة مستقلة للأذكار المخصصة بنغمة صوتية ونمط اهتزاز مختلفين"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 450, 200, 180, 200, 450)
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    customAudio
                )
            }

            manager.createNotificationChannel(generalChannel)
            manager.createNotificationChannel(customChannel)
        }
    }
}
