package com.lifeos.app.core.util

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

fun today(): LocalDate = LocalDate.now(WIB)

fun todayMillis(): Long = today().toMillis()

fun startOfDayMillis(date: LocalDate): Long = date.toMillis()

fun monthDayIndex(date: LocalDate): Int = date.monthValue * 100 + date.dayOfMonth

fun relativeDayLabel(millis: Long?): String {
    if (millis == null) return "Tanpa tanggal"
    val target = millis.toLocalDate()
    val current = today()
    val days = ChronoUnit.DAYS.between(current, target)
    return when {
        days == 0L -> "Hari ini"
        days == 1L -> "Besok"
        days == -1L -> "Kemarin"
        days > 1L -> "$days hari lagi"
        else -> "${-days} hari lalu"
    }
}

fun countdownLabel(millis: Long): String {
    val target = millis.toLocalDate()
    val days = ChronoUnit.DAYS.between(today(), target)
    return when {
        days == 0L -> "Hari ini"
        days > 0L -> "$days hari lagi"
        else -> "Sudah lewat ${-days} hari"
    }
}

fun isToday(millis: Long): Boolean = millis.toLocalDate() == today()

fun Long.isThisMonth(): Boolean {
    val date = toLocalDate()
    val now = today()
    return date.year == now.year && date.month == now.month
}

fun Long.isThisYear(): Boolean = toLocalDate().year == today().year

fun nextBirthday(date: Long, from: LocalDate = today()): LocalDate {
    val original = date.toLocalDate()
    val thisYear = runCatching {
        LocalDate.of(from.year, original.monthValue, original.dayOfMonth)
    }.getOrElse {
        LocalDate.of(from.year, original.monthValue, 1).withDayOfMonth(
            LocalDate.of(from.year, original.monthValue, 1).lengthOfMonth()
        )
    }
    return if (thisYear.isBefore(from)) {
        runCatching {
            LocalDate.of(from.year + 1, original.monthValue, original.dayOfMonth)
        }.getOrElse {
            val base = LocalDate.of(from.year + 1, original.monthValue, 1)
            base.withDayOfMonth(base.lengthOfMonth())
        }
    } else {
        thisYear
    }
}

fun ageOnBirthday(birthYear: Int?, nextBirthday: LocalDate): Int? =
    birthYear?.let { nextBirthday.year - it }

fun calendarGridDates(month: YearMonth): List<LocalDate> {
    val first = month.atDay(1)
    val leading = (first.dayOfWeek.value - 1).coerceAtLeast(0)
    val start = first.minusDays(leading.toLong())
    return (0L until 42L).map { start.plusDays(it) }
}

fun monthRange(month: YearMonth): Pair<Long, Long> {
    val start = month.atDay(1).toMillis()
    val end = month.atEndOfMonth().toMillis()
    return start to end
}

fun weekRangeStart(): Long = today().minusDays(6).toMillis()

fun hourlyGreeting(hour: Int): String = when (hour) {
    in 4..10 -> "Selamat pagi"
    in 11..14 -> "Selamat siang"
    in 15..17 -> "Selamat sore"
    else -> "Selamat malam"
}
