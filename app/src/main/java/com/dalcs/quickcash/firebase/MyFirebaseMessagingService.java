package com.dalcs.quickcash.firebase;

import android.app.PendingIntent;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;
import com.dalcs.quickcash.ui.ViewPushNotificationActivity;
import com.dalcs.quickcash.util.JobNotificationManager;
import com.dalcs.quickcash.util.NotificationSender;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

/**
 * class is for showing notifictions on the top of the device
 */
public class MyFirebaseMessagingService extends FirebaseMessagingService {

    /**
     * creating a token, registering with the firebase messaging service
     */
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d("FCM Token", "Token: " + token);
    }

    /**
     * Message that maps the FCM backend logic to what the app receives
     * This creates the notification
     * @param message Remote message that has been received.
     */
    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);
        Log.d("message received","received"+message);
        // If the notification message received is null, return. safety check
        if (message.getNotification() == null) {
            return;
        }

        // Extract fields from the notification message.
        final String title = message.getNotification().getTitle();
        final String body = message.getNotification().getBody();

        //getting the data
        final Map<String, String> data = message.getData();
        Log.d("NotificationReceived", "Title: " + title + ", Body: " + body + ", Data: " + data);

        final String jobId = data.get("jobId");
        final String jobLocation = data.get("jobLocation");
        final String category = data.get("category");
        final String employerId = data.get("employerId");
        final String payRate = data.get("payRate");
        final String description = data.get("description");
        final String timestamp = data.get("timestamp");

        // Create an intent to start activity when the notification is clicked.
        Intent intent = new Intent(this, ViewPushNotificationActivity.class);
        intent.putExtra("title", title);
        intent.putExtra("category", category);
        intent.putExtra("employerId", employerId);
        intent.putExtra("payRate", payRate);
        intent.putExtra("description", description);
        intent.putExtra("timestamp", timestamp);
        intent.putExtra("jobId", jobId);
        intent.putExtra("jobLocation", jobLocation);
        intent.putExtra("body", body);
        Log.d("FCM_DEBUG", "jobLocation from payload: " + jobLocation);
        String userCity = getSharedPreferences("quickcash", MODE_PRIVATE)
                .getString("user_city", null);
        Log.d("FCM_DEBUG", "userCity from prefs: " + userCity);

        //based on the flag, the notification will be displayed
        PendingIntent pendingIntent = PendingIntent.getActivity(getApplicationContext(), 10, intent,  PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);

        NotificationSender sender = new NotificationSender(this);
        JobNotificationManager manager = new JobNotificationManager(this, sender);

        String uid = FirebaseAuth.getInstance().getUid();
        if(uid != null){
            FirebaseDatabase.getInstance()
                            .getReference("users")
                            .child(uid)
                            .child("role")
                            .get()
                            .addOnSuccessListener(snapshot -> {
                                String role = snapshot.getValue(String.class);

                                if(!"EMPLOYEE".equalsIgnoreCase(role)) return;
                                manager.handleNewJob(title, jobLocation, pendingIntent, uid);
                            });
        }
    }
}
