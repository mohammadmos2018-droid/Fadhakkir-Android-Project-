package com.fadhakkir.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.fadhakkir.app.data.AppPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    NotificationChannels.createAll(context)
                    val settings = AppPreferences(context).getSnapshot()
                    DhikrAlarmScheduler.syncAllFromSettings(context, settings)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
