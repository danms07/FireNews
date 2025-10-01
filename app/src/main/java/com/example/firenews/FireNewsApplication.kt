package com.example.firenews

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log
import com.example.firenews.appcheck.AndroidApplication
import com.facebook.appevents.AppEventsLogger
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.messaging.messaging

import java.net.InetAddress
import java.net.NetworkInterface
import java.net.SocketException
import java.net.UnknownHostException


class FireNewsApplication : Application() {
    //CCBA112F-D1E1-421D-B921-7B8192A02472
    //B512EF4C-D658-4E48-81A9-3832990FCC02

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        AppEventsLogger.activateApp(this)
        val firebaseAppCheck = FirebaseAppCheck.getInstance()
        Firebase.messaging.isAutoInitEnabled = true

        firebaseAppCheck.installAppCheckProviderFactory(
            PlayIntegrityAppCheckProviderFactory.getInstance())

        /*if (BuildConfig.DEBUG) {
            val functions = Firebase.functions
            //functions.useEmulator("10.0.2.2", 5001)
            overrideDebugToken("CCBA112F-D1E1-421D-B921-7B8192A02472")
            firebaseAppCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )

        } else {
            firebaseAppCheck.installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
        }*/

        firebaseAppCheck.getAppCheckToken(true).addOnSuccessListener {
            val token=it.token
            Log.i("AppCheck", "Successfully fetched App Check Token: $token")
        }
            .addOnFailureListener{
                Firebase.crashlytics.recordException(it)
            }


        //
        firebaseAppCheck.getAppCheckToken(true)
            .addOnSuccessListener {
                Log.i("App Check", "Retrieved token: ${it.token}")
            }
            .addOnFailureListener {
            Log.e("App Check","App Check failure ${it.message}")
        }
        try {
            val wifiInterface = AndroidApplication.getActiveWifiInterface(this)
            if (wifiInterface != null) {
                Log.i("MTU", "MTU size: " + wifiInterface.mtu)
            }
        } catch (exception: SocketException) {
            Log.e("MTU Exception", exception.toString())
        } catch (exception: UnknownHostException) {
            Log.e("MTU Exception", exception.toString())
        }

        val apiKey=FirebaseApp.getInstance().options.apiKey
        val projectId=FirebaseApp.getInstance().options.projectId

        if(projectId!=null){
            Log.i("Firebase","Project ID: $projectId \t API Key: $apiKey")
        }

        val options=FirebaseOptions.Builder()
            .setApiKey("API_KEY")
            .setApplicationId("APP_ID")
            .setGcmSenderId("GCMSENDER")
            .build()
        val app=FirebaseApp.initializeApp(this,options,"gamification")
    }

    /**
     * @param token: The token generated in your Firebase Console
     */

    private fun overrideDebugToken(token: String) {
        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val prefsName = String.format("com.google.firebase.appcheck.debug.store.%s", persistenceKey)
        val sharedPreferences = getSharedPreferences(prefsName, MODE_PRIVATE)
        sharedPreferences.edit().putString("com.google.firebase.appcheck.debug.DEBUG_SECRET", token).commit()
    }

    companion object{
        const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
        const val PREFS_TEMPLATE = "com.google.firebase.appcheck.debug.store.%s"
    }

    private fun createNotificationChannel(){
        // Create the NotificationChannel.
        val name = "Notification"
        val descriptionText = "Default notification channel"
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val mChannel = NotificationChannel("Notification_channel", name, importance)
        mChannel.description = descriptionText
        // Register the channel with the system. You can't change the importance
        // or other notification behaviors after this.
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(mChannel)
    }

    @Throws(SocketException::class, UnknownHostException::class)
    fun getActiveWifiInterface(context: Context): NetworkInterface? {
        val wifiManager = context.getSystemService(WIFI_SERVICE) as WifiManager
        //Return dynamic information about the current Wi-Fi connection, if any is active.
        val wifiInfo = wifiManager.connectionInfo ?: return null
        val address = intToInet(wifiInfo.ipAddress)
        return NetworkInterface.getByInetAddress(address)
    }

    fun byteOfInt(value: Int, which: Int): Byte {
        val shift = which * 8
        return (value shr shift).toByte()
    }

    fun intToInet(value: Int): InetAddress? {
        val bytes = ByteArray(4)
        for (i in 0..3) {
            bytes[i] = byteOfInt(value, i)
        }
        return try {
            InetAddress.getByAddress(bytes)
        } catch (e: UnknownHostException) {
            // This only happens if the byte array has a bad length
            null
        }
    }
}