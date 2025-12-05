package com.dalcs.quickcash.util;

import android.app.PendingIntent;

import com.dalcs.quickcash.firebase.UserCRUD;

public class JobNotificationManager {
    private final UserCRUD userCRUD;
    private final NotificationSender sender;

    public JobNotificationManager(UserCRUD userCRUD, NotificationSender sender){
        this.userCRUD = userCRUD;
        this.sender = sender;
    }

    public void handleNewJob(String title, String location, PendingIntent intent, String uid){

        userCRUD.getUserLocation(uid, userCity -> {
            if(location.equalsIgnoreCase(userCity)){
                sender.showNotification(
                        "New Job Near You!",
                        title,
                        intent
                );
            }
        });
    }
}
