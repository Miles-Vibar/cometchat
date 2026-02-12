package com.mobileoptima.calldialer.core.security

import kotlinx.coroutines.Deferred

object KeyProvider {
    fun getAuthKey(): String {
        val helper = SecurityHelper(Seed.secretKey)
        return helper.decrypt(Seed.authKey)
    }
}