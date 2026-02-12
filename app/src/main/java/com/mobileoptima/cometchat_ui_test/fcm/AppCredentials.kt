package com.mobileoptima.cometchat_ui_test.fcm

import com.mobileoptima.calldialer.core.security.SecurityHelper
import com.mobileoptima.calldialer.core.security.Seed
import com.mobileoptima.cometchat_ui_test.BuildConfig

object AppCredentials {
    const val APP_ID: String = BuildConfig.COMETCHAT_APP_ID
    val AUTH_KEY: String = SecurityHelper(Seed.secretKey).decrypt(Seed.authKey)
    const val REGION: String = BuildConfig.COMETCHAT_REGION
}