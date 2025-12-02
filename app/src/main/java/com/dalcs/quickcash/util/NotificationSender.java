package com.dalcs.quickcash.util;

import android.util.Log;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class NotificationSender {
    private static final String PUSH_NOTIFICATION_ENDPOINT = "https://fcm.googleapis.com/v1/projects/quickcash-f0692/messages:send";
    private RequestQueue requestQueue;
    JobCRUD jobCRUD;
    UserCRUD userCRUD;

    public NotificationSender(){
        requestQueue = null;
    }

    private void sendNotification(String authToken){
        try {
            JSONObject notification = new JSONObject();
            notification.put("title", "New Job Near You!");
            notification.put("body", "A new job has been posted in your area.");

            JSONObject message = new JSONObject();
            message.put("topic", "jobs");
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
}
