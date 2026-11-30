package com.example.merchant_hub.core.network

import android.content.Context
import eu.anifantakis.lib.ksafe.KSafe

private var appContext: Context? = null

fun initPlatformContext(context: Context) {
    appContext = context.applicationContext
}

actual val gatewayBaseUrl: String = "http://10.0.2.2:5000"

actual val ordersServiceFallbackUrl: String = "http://10.0.2.2:5096"

actual fun createKSafe(): KSafe {
    val ctx = requireNotNull(appContext) { "Platform context is not initialized" }
    return KSafe(ctx)
}
