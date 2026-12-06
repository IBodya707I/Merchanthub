package com.example.merchant_hub.core.network

import android.content.Context
import eu.anifantakis.lib.ksafe.KSafe

private var appContext: Context? = null

fun initPlatformContext(context: Context) {
    appContext = context.applicationContext
}

fun requirePlatformContext(): Context =
    requireNotNull(appContext) { "Platform context is not initialized" }

actual val gatewayBaseUrl: String = "http://10.0.2.2:5000"

actual fun createKSafe(): KSafe {
    return KSafe(requirePlatformContext())
}
