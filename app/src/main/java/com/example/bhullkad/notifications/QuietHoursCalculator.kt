package com.example.bhullkad.notifications

import java.time.ZonedDateTime

object QuietHoursCalculator {

    fun isWithinQuietHours(
        now: ZonedDateTime,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
    ): Boolean {
        val startMinutes = startHour * 60 + startMinute
        val endMinutes = endHour * 60 + endMinute
        if (startMinutes == endMinutes) return false

        val nowMinutes = now.hour * 60 + now.minute
        return if (startMinutes < endMinutes) {
            // Same-day window (e.g., 13:00 to 15:00)
            nowMinutes in startMinutes until endMinutes
        } else {
            // Overnight window (e.g., 22:00 to 07:00)
            nowMinutes >= startMinutes || nowMinutes < endMinutes
        }
    }
}
