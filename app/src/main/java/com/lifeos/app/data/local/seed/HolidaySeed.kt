package com.lifeos.app.data.local.seed

import com.lifeos.app.data.local.entity.HolidayEntity
import java.time.LocalDate
import java.time.ZoneId

object HolidaySeed {

    private val WIB: ZoneId = ZoneId.of("Asia/Jakarta")

    private fun date(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month, day).atStartOfDay(WIB).toInstant().toEpochMilli()

    private fun holiday(
        name: String,
        year: Int,
        month: Int,
        day: Int,
        category: String
    ) = HolidayEntity(
        id = "holiday-$year-$month-$day-${name.hashCode()}",
        name = name,
        date = date(year, month, day),
        category = category,
        isNational = category == "Nasional"
    )

    fun holidays(): List<HolidayEntity> = listOf(
        holiday("Tahun Baru 2026", 2026, 1, 1, "Nasional"),
        holiday("Isra Mikraj Nabi Muhammad SAW", 2026, 1, 16, "Keagamaan"),
        holiday("Tahun Baru Imlek 2577", 2026, 2, 17, "Keagamaan"),
        holiday("Hari Suci Nyepi Tahun Baru Saka 1948", 2026, 3, 19, "Keagamaan"),
        holiday("Hari Raya Idul Fitri 1447 H", 2026, 3, 20, "Keagamaan"),
        holiday("Hari Raya Idul Fitri 1447 H (Hari Kedua)", 2026, 3, 21, "Keagamaan"),
        holiday("Wafat Isa Al Masih", 2026, 4, 3, "Keagamaan"),
        holiday("Hari Buruh Internasional", 2026, 5, 1, "Nasional"),
        holiday("Kenaikan Isa Al Masih", 2026, 5, 14, "Keagamaan"),
        holiday("Hari Raya Idul Adha 1447 H", 2026, 5, 27, "Keagamaan"),
        holiday("Hari Lahir Pancasila", 2026, 6, 1, "Nasional"),
        holiday("Tahun Baru Islam 1448 H", 2026, 6, 16, "Keagamaan"),
        holiday("Hari Kemerdekaan Republik Indonesia", 2026, 8, 17, "Nasional"),
        holiday("Maulid Nabi Muhammad SAW", 2026, 8, 25, "Keagamaan"),
        holiday("Hari Raya Natal", 2026, 12, 25, "Keagamaan"),

        holiday("Tahun Baru 2027", 2027, 1, 1, "Nasional"),
        holiday("Isra Mikraj Nabi Muhammad SAW", 2027, 1, 15, "Keagamaan"),
        holiday("Tahun Baru Imlek 2578", 2027, 2, 6, "Keagamaan"),
        holiday("Hari Suci Nyepi Tahun Baru Saka 1949", 2027, 3, 9, "Keagamaan"),
        holiday("Hari Raya Idul Fitri 1448 H", 2027, 3, 10, "Keagamaan"),
        holiday("Hari Raya Idul Fitri 1448 H (Hari Kedua)", 2027, 3, 11, "Keagamaan"),
        holiday("Wafat Isa Al Masih", 2027, 3, 26, "Keagamaan"),
        holiday("Hari Buruh Internasional", 2027, 5, 1, "Nasional"),
        holiday("Kenaikan Isa Al Masih", 2027, 5, 6, "Keagamaan"),
        holiday("Hari Raya Idul Adha 1448 H", 2027, 5, 17, "Keagamaan"),
        holiday("Hari Lahir Pancasila", 2027, 6, 1, "Nasional"),
        holiday("Tahun Baru Islam 1449 H", 2027, 6, 6, "Keagamaan"),
        holiday("Hari Kemerdekaan Republik Indonesia", 2027, 8, 17, "Nasional"),
        holiday("Maulid Nabi Muhammad SAW", 2027, 8, 14, "Keagamaan"),
        holiday("Hari Raya Natal", 2027, 12, 25, "Keagamaan")
    )
}
