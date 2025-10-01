package com.example.firenews.appcheck;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.util.Log;

import com.example.firenews.BuildConfig;
import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory;
import com.google.firebase.crashlytics.FirebaseCrashlytics;


import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.Arrays;


public class AndroidApplication extends Application {

    final static String DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET";
    final static String PREFS_TEMPLATE = "com.google.firebase.appcheck.debug.store.%s";
    final static String TOKEN = "D763789E-CB60-4AB0-BE35-4001BD33EF87";


    @Override
    public void onCreate() {

        super.onCreate();
        FirebaseApp.initializeApp(this);
        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();

        if (BuildConfig.DEBUG) {
            overrideDebugToken(TOKEN);
            firebaseAppCheck.installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
            );

        } else {
            firebaseAppCheck.installAppCheckProviderFactory(
                    PlayIntegrityAppCheckProviderFactory.getInstance()
            );
        }

        FirebaseAppCheck.getInstance()
                .getAppCheckToken(true)
                .addOnFailureListener((exception) -> {
                    FirebaseCrashlytics.getInstance().recordException(exception);
                }).addOnSuccessListener((result) ->{

                });



    }

    public static NetworkInterface getActiveWifiInterface(Context context) throws SocketException, UnknownHostException {
        WifiManager wifiManager = (WifiManager)context.getSystemService(Context.WIFI_SERVICE);
        //Return dynamic information about the current Wi-Fi connection, if any is active.
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();
        if(wifiInfo == null) return null;
        InetAddress address = intToInet(wifiInfo.getIpAddress());
        return NetworkInterface.getByInetAddress(address);
    }

    public static byte byteOfInt(int value, int which) {
        int shift = which * 8;
        return (byte)(value >> shift);
    }

    public static InetAddress intToInet(int value) {
        byte[] bytes = new byte[4];
        for(int i = 0; i<4; i++) {
            bytes[i] = byteOfInt(value, i);
        }
        try {
            return InetAddress.getByAddress(bytes);
        } catch (UnknownHostException e) {
            // This only happens if the byte array has a bad length
            return null;
        }
    }

    public void overrideDebugToken(String token){
        final String DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET";
        final String PREFS_TEMPLATE = "com.google.firebase.appcheck.debug.store.%s";
        String persistenceKey = FirebaseApp.getInstance().getPersistenceKey();
        String prefsName = String.format(PREFS_TEMPLATE, persistenceKey);
        SharedPreferences sharedPreferences = getSharedPreferences(prefsName, Context.MODE_PRIVATE);
        sharedPreferences.edit().putString(DEBUG_SECRET_KEY, token).commit();
    }

    public void setPersistantToken(){
        String persistenceKey = FirebaseApp.getInstance().getPersistenceKey();
        String prefsName = String.format(PREFS_TEMPLATE, persistenceKey);
        SharedPreferences sharedPreferences = getSharedPreferences(prefsName, Context.MODE_PRIVATE);
        sharedPreferences.edit().putString(DEBUG_SECRET_KEY, TOKEN).commit();
    }
}


