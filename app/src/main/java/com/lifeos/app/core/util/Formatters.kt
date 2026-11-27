package com.lifeos.app.core.util

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

val WIB: ZoneId = ZoneId.of("Asia/Jakarta")
val INDONESIAN: Locale = Locale.forLanguageTag("id-ID")

private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", INDONESIAN)
private val dateShortFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", INDONESIAN)
private val dayFormatter = DateTimeFormatter.ofPattern("EEEE", INDONESIAN)
private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", INDONESIAN)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", INDONESIAN)
private val dateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", INDONESIAN)

private val numberFormatter: NumberFormat =
    NumberFormat.getNumberInstance(INDONESIAN).apply { maximumFractionDigits = 0 }

private val decimalFormatter: NumberFormat =
    NumberFormat.getNumberInstance(INDONESIAN).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }

fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(WIB).toLocalDate()

fun Long.toLocalDateTime(): LocalDateTime = Instant.ofEpochMilli(this).atZone(WIB).toLocalDateTime()

fun Long.toLocalTime(): LocalTime = Instant.ofEpochMilli(this).atZone(WIB).toLocalTime()

fun LocalDate.toMillis(): Long = atStartOfDay(WIB).toInstant().toEpochMilli()

fun LocalDateTime.toMillis(): Long = atZone(WIB).toInstant().toEpochMilli()

fun LocalTime.toMillisOn(date: LocalDate): Long = date.atTime(this).atZone(WIB).toInstant().toEpochMilli()

fun combineDateTime(dateMillis: Long, hour: Int, minute: Int): Long =
    dateMillis.toLocalDate().atTime(hour, minute).atZone(WIB).toInstant().toEpochMilli()

fun formatDate(millis: Long?): String =
    millis?.let { dateFormatter.format(it.toLocalDate()) } ?: "—"

fun formatDateShort(millis: Long?): String =
    millis?.let { dateShortFormatter.format(it.toLocalDate()) } ?: "—"

fun formatDayName(millis: Long): String = dayFormatter.format(millis.toLocalDate())

fun formatMonthYear(month: YearMonth): String = monthFormatter.format(month)

fun formatTime(millis: Long?): String =
    millis?.let { timeFormatter.format(it.toLocalDateTime()) } ?: "—"

fun formatDateTime(millis: Long?): String =
    millis?.let { dateTimeFormatter.format(it.toLocalDateTime()) } ?: "—"

fun formatRupiah(amount: Long): String {
    val formatted = numberFormatter.format(kotlin.math.abs(amount))
    return if (amount < 0) "-Rp $formatted" else "Rp $formatted"
}

fun formatCompactRupiah(amount: Long): String {
    val abs = kotlin.math.abs(amount)
    val text = when {
        abs >= 1_000_000_000 -> "${decimalFormatter.format(abs / 1_000_000_000.0)} M"
        abs >= 1_000_000 -> "${decimalFormatter.format(abs / 1_000_000.0)} jt"
        abs >= 1_000 -> "${decimalFormatter.format(abs / 1_000.0)} rb"
        else -> numberFormatter.format(abs)
    }
    return if (amount < 0) "-Rp $text" else "Rp $text"
}

fun formatNumber(value: Long): String = numberFormatter.format(value)

fun formatDecimal(value: Double, maxDigits: Int = 2): String =
    NumberFormat.getNumberInstance(INDONESIAN).apply {
        maximumFractionDigits = maxDigits
        minimumFractionDigits = 0
    }.format(value)

fun parseAmount(text: String): Long = text.filter { it.isDigit() }.toLongOrNull() ?: 0L

fun parseDecimal(text: String): Double =
    text.replace(".", "").replace(",", ".").trim().toDoubleOrNull() ?: 0.0

fun formatPercent(value: Float): String = "${value.toInt()}%"

fun initialsOf(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "L"
        parts.size == 1 -> parts.first().take(1).uppercase(INDONESIAN)
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase(INDONESIAN)
    }
}
