package com.vladimir.tv

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal object ArchiveSupport {
    fun appendQuery(base: String, query: String): String {
        val fragment = base.substringAfter('#', "")
        val address = base.substringBefore('#')
        val existing = address.substringAfter('?', "").split('&').filter { it.isNotBlank() }
        val added = query.trimStart('?', '&').split('&').filter { it.isNotBlank() }
        val replaced = added.map { it.substringBefore('=') }.toSet()
        val combined = existing.filterNot { it.substringBefore('=') in replaced } + added
        return address.substringBefore('?') + (if (combined.isEmpty()) "" else "?" + combined.joinToString("&")) +
            (if ('#' in base) "#$fragment" else "")
    }

    fun resolveTemplate(template: String, start: Long, stop: Long, now: Long, startMs: Long): String {
        fun datePart(pattern: String): String = SimpleDateFormat(pattern, Locale.ROOT).format(Date(startMs))
        val values = mapOf(
            "utcend" to stop, "end" to stop, "utc" to start, "start" to start,
            "duration" to (stop - start), "lutc" to now, "now" to now,
            "timestamp" to now, "offset" to (now - start)
        )
        var result = template.replace("&amp;", "&")
        values.forEach { (key, value) ->
            result = result.replace("$" + "{$key}", value.toString()).replace("{$key}", value.toString())
        }
        result = Regex("""(?:\$)?\{duration:(\d+)\}""").replace(result) { match ->
            val unit = match.groupValues[1].toLongOrNull() ?: 0L
            if (unit > 0) ((stop - start) / unit).toString() else match.value
        }
        mapOf("Y" to "yyyy", "m" to "MM", "d" to "dd", "H" to "HH", "M" to "mm", "S" to "ss").forEach { (key, pattern) ->
            result = result.replace("$" + "{$key}", datePart(pattern)).replace("{$key}", datePart(pattern))
        }
        return result
    }
}
