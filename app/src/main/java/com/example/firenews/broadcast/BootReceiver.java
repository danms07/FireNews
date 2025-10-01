package com.example.firenews.broadcast;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.example.firenews.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        //Uncomment to get an Application Context
        //Context appContext=context.getApplicationContext();

        //If the user is signed, update the presence in the DB
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseDatabase database = FirebaseDatabase.getInstance();
            DatabaseReference myRef = database.getReference("presence");
            myRef.child(user.getUid()).setValue("online");
        }

        //Notification just to get a visual confirmation once that the value have been updated in the database
        String channelID="Notification_channel";
        NotificationCompat.Builder builder=new NotificationCompat.Builder(context,channelID)
                .setSmallIcon(R.mipmap.app_icon)
                .setContentTitle(context.toString())
                .setContentText(intent.getAction());

        NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
        notificationManager.notify(1,builder.build());
    }
}
