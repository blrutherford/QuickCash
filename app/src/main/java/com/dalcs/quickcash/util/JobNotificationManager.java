package com.dalcs.quickcash.util;

import android.app.PendingIntent;
import android.content.Context;

/**
 * class to choose when notifications are sent
 */
public class JobNotificationManager {
    //initialize variables
    private final Context context;
    private final NotificationSender sender;

    /**
     * constructor
     * @param context apps current context
     * @param sender notification sender class
     */
    public JobNotificationManager(Context context, NotificationSender sender){
        this.context = context;
        this.sender = sender;
    }

    /**
     * Get job details and send if locations match
     * @param title job title
     * @param location location
     * @param intent current state of the app
     * @param uid user id of receiver
     */
    public void handleNewJob(String title, String location, PendingIntent intent, String uid){

        String userCity = context
                .getSharedPreferences("quickcash", Context.MODE_PRIVATE)
                        .getString("user_city", null);

        if(location.equalsIgnoreCase(userCity)){
            sender.showNotification("New Job Near You!",
                    title,
                    intent);
        }
    }
}
