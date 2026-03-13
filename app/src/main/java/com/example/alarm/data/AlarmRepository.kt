package com.example.alarm.data

import kotlinx.coroutines.flow.Flow

class AlarmRepository(private val dao: AlarmDao) {
    fun observeAlarms(): Flow<List<AlarmEntity>> = dao.observeAll()

    suspend fun getAlarmById(id: Long): AlarmEntity? = dao.getById(id)

    suspend fun insertAlarm(alarm: AlarmEntity): Long = dao.insert(alarm)

    suspend fun updateAlarm(alarm: AlarmEntity) = dao.update(alarm)

    suspend fun deleteAlarm(alarm: AlarmEntity) = dao.delete(alarm)
}
