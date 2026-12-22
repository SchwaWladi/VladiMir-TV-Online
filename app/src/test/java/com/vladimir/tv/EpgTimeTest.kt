package com.vladimir.tv

import org.junit.Assert.*
import org.junit.Test
import java.util.TimeZone

class EpgTimeTest {
    @Test fun explicitTimezonesRepresentSameInstant() {
        val utc = EpgTime.parse("20261222130000 +0000")
        assertTrue(utc > 0L)
        assertEquals(utc, EpgTime.parse("20261222140000 +0100"))
        assertEquals(utc, EpgTime.parse("20261222160000 +03:00"))
        assertEquals(utc, EpgTime.parse("20261222080000 -0500"))
        assertEquals(utc, EpgTime.parse("20261222130000Z"))
        assertEquals(utc, EpgTime.parse("202612221300 UTC"))
    }

    @Test fun noZoneIsUtcAndMalformedDatesRejected() {
        val before = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Europe/Berlin"))
            assertEquals(EpgTime.parse("20261222000000 +0000"), EpgTime.parse("20261222"))
            assertEquals(0L, EpgTime.parse("20260230000000 +0000"))
            assertEquals(0L, EpgTime.parse("20261222140000 +0160"))
            assertEquals(0L, EpgTime.parse("20261222140000 +0100 garbage"))
            assertEquals(0L, EpgTime.parse(null))
        } finally { TimeZone.setDefault(before) }
    }
}
