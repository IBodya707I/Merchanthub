package com.example.merchant_hub.core.network

import eu.anifantakis.lib.ksafe.KSafe

actual val gatewayBaseUrl: String = "http://localhost:5000"

actual fun createKSafe(): KSafe = KSafe()
