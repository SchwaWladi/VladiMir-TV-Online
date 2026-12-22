package com.vladimir.tv

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale

internal object EpgTime {
    private val syntax = Regex("""^(\d{8}|\d{10}|\d{12}|\d{14})(?:\s*([+-]\d{2}:?\d{2}|Z|UTC|GMT))?$""", RegexOption.IGNORE_CASE)

    /** XMLTV timestamps without a timezone are UTC, never the TV's local timezone. */
    fun parse(value: String?): Long {
        val match = syntax.matchEntire(value.orEmpty().trim()) ?: return 0L
        val stamp = match.groupValues[1].padEnd(14, '0')
        val rawZone = match.groupValues[2].uppercase(Locale.ROOT)
        val zone = if (rawZone in setOf("", "Z", "UTC", "GMT")) "+0000" else rawZone.replace(":", "")
        if (zone.substring(1, 3).toInt() > 23 || zone.substring(3, 5).toInt() > 59) return 0L
        val text = "$stamp $zone"
        val parser = SimpleDateFormat("yyyyMMddHHmmss Z", Locale.ROOT).apply { isLenient = false }
        val position = ParsePosition(0)
        val date = parser.parse(text, position) ?: return 0L
        return if (position.index == text.length) date.time else 0L
    }
}
