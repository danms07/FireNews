package com.example.firenews.appcheck

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.AppCheckProvider
import com.google.firebase.appcheck.AppCheckToken
import com.google.firebase.appcheck.debug.internal.StorageHelper

class DebugAppCheckProvider(firebaseApp: FirebaseApp) : AppCheckProvider {
    override fun getToken(): Task<AppCheckToken> {
        // Logic to exchange proof of authenticity for an App Check token and
        //   expiration time.
        // ...

        val token="D763789E-CB60-4AB0-BE35-4001BD33EF87"
        // Refresh the token early to handle clock skew.
        val expMillis = 3600L

        // Create AppCheckToken object.
        val appCheckToken: AppCheckToken = DebugAppCheckToken(token, expMillis)

        return Tasks.forResult(appCheckToken)
    }
}
