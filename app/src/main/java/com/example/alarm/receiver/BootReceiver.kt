package com.example.alarm.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.alarm.AlarmApplication
import com.example.alarm.data.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == null) return

        val app = context.applicationContext as AlarmApplication
        val scheduler = AlarmScheduler(context)

        CoroutineScope(Dispatchers.IO).launch {
            app.repository.observeAlarms().first().filter { it.isEnabled }.forEach { alarm ->
                scheduler.schedule(alarm)
            }
        }
    }
}
