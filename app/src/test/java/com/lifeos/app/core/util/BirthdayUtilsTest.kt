package com.lifeos.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class BirthdayUtilsTest {

    @Test
    fun `birthday later this year returns this year`() {
        val today = LocalDate.of(2026, 11, 27)
        val date = LocalDate.of(1999, 12, 10).toMillis()

        assertEquals(LocalDate.of(2026, 12, 10), nextBirthday(date, today))
    }

    @Test
    fun `birthday already passed returns next year`() {
        val today = LocalDate.of(2026, 11, 27)
        val date = LocalDate.of(1999, 1, 10).toMillis()

        assertEquals(LocalDate.of(2027, 1, 10), nextBirthday(date, today))
    }

    @Test
    fun `february 29 birthday falls back to february 28`() {
        val today = LocalDate.of(2026, 1, 1)
        val date = LocalDate.of(2000, 2, 29).toMillis()

        assertEquals(LocalDate.of(2026, 2, 28), nextBirthday(date, today))
    }

    @Test
    fun `age is calculated on next birthday`() {
        assertEquals(27, ageOnBirthday(2000, LocalDate.of(2027, 3, 1)))
        assertEquals(null, ageOnBirthday(null, LocalDate.of(2027, 3, 1)))
    }

    @Test
    fun `relative day label describes today tomorrow and overdue`() {
        val today = today()
        assertEquals("Hari ini", relativeDayLabel(today.toMillis()))
        assertEquals("Besok", relativeDayLabel(today.plusDays(1).toMillis()))
        assertEquals("3 hari lagi", relativeDayLabel(today.plusDays(3).toMillis()))
        assertEquals("2 hari lalu", relativeDayLabel(today.minusDays(2).toMillis()))
    }
}
