package com.example.merchant_hub.core.network

import eu.anifantakis.lib.ksafe.KSafe

expect val gatewayBaseUrl: String

expect fun createKSafe(): KSafe
