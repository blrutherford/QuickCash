package com.dalcs.quickcash.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.dalcs.quickcash.R;

/**
 * class to create notification channels to send
 */
public class NotificationSender {
    //initialize variables
    private final Context context;
    private static final String CHANNEL_ID = "jobs";
    private static final String CHANNEL_NAME =  "jobs";

    /**
     * Constructor
     * @param context apps current context
     */
    public NotificationSender(Context context){
        this.context = context;
        createNotificationChannel();
    }

    /**
     * Create channel to send notification
     */
    public void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH);

            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if(manager != null){
                manager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Show the notification on the app
     * @param title job title
     * @param body job details
     * @param intent intent
     */
    public void showNotification(String title, String body, PendingIntent intent){
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.baseline_notifications_24)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(intent);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if(manager != null){
            int notificationId = (int) System.currentTimeMillis();
            manager.notify(notificationId, builder.build());
        }
    }
}
