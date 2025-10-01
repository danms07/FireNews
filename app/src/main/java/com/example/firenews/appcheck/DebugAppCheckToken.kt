package com.example.firenews.appcheck

import com.google.firebase.appcheck.AppCheckToken

class DebugAppCheckToken(
    private val token: String,
    private val expiration: Long,
) : AppCheckToken() {
    override fun getToken(): String = token
    override fun getExpireTimeMillis(): Long = expiration
}

