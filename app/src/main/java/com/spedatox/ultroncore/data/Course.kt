package com.spedatox.ultroncore.data

import java.time.LocalTime
import java.time.DayOfWeek

data class Course(
    val id: String,
    val name: String,
    val instructor: String,
    val roomNumber: String,
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val isActive: Boolean = true
) {
    fun getTimeString(): String {
        return "${startTime.hour.toString().padStart(2, '0')}:${startTime.minute.toString().padStart(2, '0')} - " +
                "${endTime.hour.toString().padStart(2, '0')}:${endTime.minute.toString().padStart(2, '0')}"
    }

    fun getDurationInMinutes(): Long {
        return java.time.Duration.between(startTime, endTime).toMinutes()
    }
}

enum class NotificationTime(val minutes: Int, val displayName: String) {
    FIVE_MINUTES(5, "5 dakika önce"),
    TEN_MINUTES(10, "10 dakika önce"),
    FIFTEEN_MINUTES(15, "15 dakika önce"),
    THIRTY_MINUTES(30, "30 dakika önce")
}
