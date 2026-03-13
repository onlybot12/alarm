package com.example.alarm.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.alarm.receiver.AlarmReceiver
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZoneId

class AlarmScheduler(private val context: Context) {

    private val alarmManager: AlarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(alarm: AlarmEntity) {
        if (!alarm.isEnabled) {
            cancel(alarm.id)
            return
        }
        val triggerAtMillis = computeNextTrigger(alarm)
        val pendingIntent = buildPendingIntent(alarm.id, alarm.label)
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    fun cancel(alarmId: Long) {
        val pendingIntent = buildPendingIntent(alarmId, "")
        alarmManager.cancel(pendingIntent)
    }

    fun snooze(alarmId: Long, minutes: Int) {
        val pendingIntent = buildPendingIntent(alarmId, "")
        val triggerAt = System.currentTimeMillis() + minutes * 60_000L
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    private fun buildPendingIntent(alarmId: Long, label: String): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmReceiver.EXTRA_LABEL, label)
        }
        return PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun computeNextTrigger(alarm: AlarmEntity): Long {
        val now = LocalDateTime.now()
        var next = now
            .withHour(alarm.hour)
            .withMinute(alarm.minute)
            .withSecond(0)
            .withNano(0)

        if (alarm.repeatDays.isEmpty()) {
            if (!next.isAfter(now)) next = next.plusDays(1)
            return next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }

        repeat(8) {
            val dayNumber = next.dayOfWeek.toAppDayNumber()
            if (dayNumber in alarm.repeatDays && next.isAfter(now)) {
                return next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }
            next = next.plusDays(1).withHour(alarm.hour).withMinute(alarm.minute)
        }
        return next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}

private fun DayOfWeek.toAppDayNumber(): Int {
    return when (this) {
        DayOfWeek.MONDAY -> 1
        DayOfWeek.TUESDAY -> 2
        DayOfWeek.WEDNESDAY -> 3
        DayOfWeek.THURSDAY -> 4
        DayOfWeek.FRIDAY -> 5
        DayOfWeek.SATURDAY -> 6
        DayOfWeek.SUNDAY -> 7
    }
}
