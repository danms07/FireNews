package com.example.firenews.notifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFCMService: FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        Log.e("TOKEN",token)
        super.onNewToken(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val body=message.notification?.body
        Log.e("Notification","Body: $body")
        super.onMessageReceived(message)
    }

}