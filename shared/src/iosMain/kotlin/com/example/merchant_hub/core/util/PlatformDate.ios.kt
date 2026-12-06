package com.example.merchant_hub.core.util

import platform.Foundation.NSDate
import platform.Foundation.NSTimeZone
import platform.Foundation.localTimeZone
import platform.Foundation.secondsFromGMT
import platform.Foundation.timeIntervalSince1970
import kotlin.math.floor

actual fun currentLocalEpochDays(): Int {
    val nowSeconds = NSDate().timeIntervalSince1970
    val offsetSeconds = NSTimeZone.localTimeZone.secondsFromGMT.toDouble()
    return floor((nowSeconds + offsetSeconds) / 86400.0).toInt()
}
