package com.dalcs.quickcash.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.dalcs.quickcash.R;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Class to send push notifications to a users device
 */
public class NotificationSender {

    //initialize variables
    private static final String PUSH_NOTIFICATION_ENDPOINT = "https://fcm.googleapis.com/v1/projects/quickcash-f0692/messages:send";
    public final AccessTokenProvider tokenProvider;
    private final RequestQueue requestQueue;
    private final Context context;

    /**
     * Constructor
     * @param context global information about app environment
     */
    public NotificationSender(Context context) {
        this.tokenProvider = new AccessTokenProvider(context);
        this.requestQueue = Volley.newRequestQueue(context);
        this.context = context.getApplicationContext();
    }

    public interface DeviceTokenCallback {
        void onToken(String token);
    }

    public void getDeviceToken(DeviceTokenCallback callback){
        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(callback::onToken)
                .addOnFailureListener(e -> Log.e("FCM_DEVICE_TOKEN", "Failed", e));
    }

    /**
     * sends notification through firebase
     * @param authToken token for FCM API
     */
    public void sendJobNotification(String authToken, String deviceToken){
        //create the JSON object
        try {
            JSONObject notification = new JSONObject();
            notification.put("title", "New Job Near You!");
            notification.put("body", "A new job has been posted in your area.");

            JSONObject message = new JSONObject();
            message.put("token", deviceToken);
            message.put("notification", notification);

            JSONObject root = new JSONObject();
            root.put("message", message);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    PUSH_NOTIFICATION_ENDPOINT,
                    root,
                    response -> Log.d("FCM", "Notification sent: " + response),
                    error -> Log.e("FCM", "Error sending notification", error)
            ) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json; charset=UTF-8");
                    headers.put("Authorization", "Bearer "+ authToken);
                    Log.d("NotificationHeaders", "Headers: " + headers.toString());
                    return headers;
                }
            };

            requestQueue.add(request);
        } catch (JSONException e){
            Log.e("NotificationJSONException", "Error creating notification JSON: " + e.getMessage());
            //Toast.makeText(this, "Error creating notification payload", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    /**
     * Show local notifications for testing
     * @param title title of notification
     * @param message body of message
     */
    public void showLocalNotif(String title, String message){
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        int id = (int) System.currentTimeMillis();
        if(manager == null){
            Log.e("NotificationError", "NotificationManager is null.");
            return;
        }

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("jobs", "jobs", NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "jobs")
                .setSmallIcon(R.drawable.baseline_notifications_24)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        manager.notify((int) System.currentTimeMillis(),builder.build());
    }
}
