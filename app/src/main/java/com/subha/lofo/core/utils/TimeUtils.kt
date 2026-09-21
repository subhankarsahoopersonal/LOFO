package com.subha.lofo.core.utils

import android.text.format.DateUtils
import java.time.Instant

fun String.toRelativeTime(): String {
    return try {
        // Parse the ISO 8601 timestamp from Supabase
        val timeInMillis = Instant.parse(this).toEpochMilli()
        val now = System.currentTimeMillis()

        // Let Android generate "2 mins ago", "1 hour ago", etc.
        DateUtils.getRelativeTimeSpanString(
            timeInMillis,
            now,
            DateUtils.MINUTE_IN_MILLIS
        ).toString()
    } catch (e: Exception) {
        "Just now" // Fallback if the string is empty or invalid
    }
}