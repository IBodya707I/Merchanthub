package com.example.merchant_hub.core.util

expect fun currentLocalEpochDays(): Int

fun civilToEpochDays(year: Int, month: Int, day: Int): Int {
    val yr = year - if (month <= 2) 1 else 0
    val era = if (yr >= 0) yr / 400 else (yr - 399) / 400
    val yoe = yr - era * 400
    val doy = (153 * (month + if (month > 2) -3 else 9) + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097 + doe - 719468
}

fun parseIsoDateToEpochDays(dateStr: String): Int? {
    val parts = dateStr.take(10).split("-")
    if (parts.size != 3) return null
    val y = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    val d = parts[2].toIntOrNull() ?: return null
    return civilToEpochDays(y, m, d)
}

fun epochDaysToDayMonth(epochDays: Int): String {
    val z = epochDays + 719468
    val era = if (z >= 0) z / 146097 else (z - 146096) / 146097
    val doe = z - era * 146097
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val day = doy - (153 * mp + 2) / 5 + 1
    val month = mp + if (mp < 10) 3 else -9
    return "${day.toString().padStart(2, '0')}.${month.toString().padStart(2, '0')}"
}
