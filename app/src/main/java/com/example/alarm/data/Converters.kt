package com.example.alarm.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromRepeatDays(value: Set<Int>): String = value.sorted().joinToString(",")

    @TypeConverter
    fun toRepeatDays(value: String): Set<Int> =
        value.split(",")
            .filter { it.isNotBlank() }
            .map { it.toInt() }
            .toSet()
}
