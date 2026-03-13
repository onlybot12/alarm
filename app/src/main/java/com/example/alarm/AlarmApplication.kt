package com.example.alarm

import android.app.Application
import com.example.alarm.data.AlarmDatabase
import com.example.alarm.data.AlarmRepository

class AlarmApplication : Application() {
    val database by lazy { AlarmDatabase.getInstance(this) }
    val repository by lazy { AlarmRepository(database.alarmDao()) }
}
