package com.example.merchant_hub.core.network

import eu.anifantakis.lib.ksafe.KSafe

actual val gatewayBaseUrl: String = "http://localhost:5000"

actual val ordersServiceFallbackUrl: String = "http://localhost:5096"

actual fun createKSafe(): KSafe = KSafe()
