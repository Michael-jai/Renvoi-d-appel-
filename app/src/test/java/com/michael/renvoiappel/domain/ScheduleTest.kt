package com.michael.renvoiappel.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.LocalDateTime
import java.time.LocalTime

class ScheduleTest {

    // Lundi 30 novembre 2026
    private fun at(day: Int, h: Int, m: Int = 0) = LocalDateTime.of(2026, 11, day, h, m)

    private val evenings = Schedule(
        id = 1, type = ForwardingType.UNCONDITIONAL, number = "0612345678",
        start = LocalTime.of(18, 0), end = LocalTime.of(8, 0),
        days = setOf(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY),
    )

    @Test fun overnightWindow() {
        assertTrue(evenings.isActiveAt(at(30, 19)))
        assertTrue(evenings.isActiveAt(LocalDateTime.of(2026, 12, 1, 7, 59)))
        assertFalse(evenings.isActiveAt(LocalDateTime.of(2026, 12, 1, 8, 0)))
        assertFalse(evenings.isActiveAt(at(30, 12)))
    }

    @Test fun nextTransitions() {
        assertEquals(at(30, 18) to true, evenings.nextTransition(at(30, 12)))
        assertEquals(LocalDateTime.of(2026, 12, 1, 8, 0) to false, evenings.nextTransition(at(30, 18)))
    }

    @Test fun weekendSkipped() {
        // Vendredi 4 décembre 18:00 → samedi 08:00, puis rien avant lundi 7 à 18:00
        val saturdayNoon = LocalDateTime.of(2026, 12, 5, 12, 0)
        assertFalse(evenings.isActiveAt(saturdayNoon))
        assertEquals(LocalDateTime.of(2026, 12, 7, 18, 0) to true, evenings.nextTransition(saturdayNoon))
    }

    @Test fun sameDayWindow() {
        val lunch = evenings.copy(start = LocalTime.of(12, 0), end = LocalTime.of(14, 0), days = setOf(SATURDAY))
        val sat = LocalDateTime.of(2026, 12, 5, 13, 0)
        assertTrue(lunch.isActiveAt(sat))
        assertEquals(LocalDateTime.of(2026, 12, 5, 14, 0) to false, lunch.nextTransition(sat))
    }

    @Test fun disabledHasNoTransition() {
        assertNull(evenings.copy(enabled = false).nextTransition(at(30, 12)))
    }

    @Test fun encodeDecode() {
        val s = evenings.copy(type = ForwardingType.NO_REPLY, delay = 15)
        assertEquals(s, Schedule.decode(s.encode()))
    }
}
