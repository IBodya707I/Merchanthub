package com.example.merchant_hub.ui.common

import kotlin.math.roundToLong

fun formatUah(amount: Double, showDecimals: Boolean = true): String {
    val scaled = (amount * 100.0).roundToLong()
    val integerPart = scaled / 100
    val decimalPart = (scaled % 100).let { if (it < 0) -it else it }
    val intStr = integerPart.toString()
    val formattedInt = buildString {
        for (i in intStr.indices) {
            if (i > 0 && (intStr.length - i) % 3 == 0) {
                append(',')
            }
            append(intStr[i])
        }
    }
    return if (showDecimals) {
        val decStr = decimalPart.toString().padStart(2, '0')
        "₴ $formattedInt.$decStr"
    } else {
        "₴ $formattedInt"
    }
}
