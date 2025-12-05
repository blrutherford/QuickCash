package com.dalcs.quickcash.util;

import android.app.PendingIntent;
import android.content.Context;

import com.dalcs.quickcash.firebase.UserCRUD;

public class JobNotificationManager {
    private final Context context;
    private final NotificationSender sender;

    public JobNotificationManager(Context context, NotificationSender sender){
        this.context = context;
        this.sender = sender;
    }

    public void handleNewJob(String title, String location, PendingIntent intent, String uid){

        String userCity = context
                .getSharedPreferences("quickcash", Context.MODE_PRIVATE)
                        .getString("user_city", null);

        if(userCity != null && location.equalsIgnoreCase(userCity)){
            sender.showNotification("New Job Near You!",
                    title,
                    intent);
        }
    }
}
