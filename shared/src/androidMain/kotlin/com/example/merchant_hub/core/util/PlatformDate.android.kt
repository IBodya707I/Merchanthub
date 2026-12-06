package com.example.merchant_hub.core.util

import java.util.Calendar

actual fun currentLocalEpochDays(): Int {
    val cal = Calendar.getInstance()
    return civilToEpochDays(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH)
    )
}
