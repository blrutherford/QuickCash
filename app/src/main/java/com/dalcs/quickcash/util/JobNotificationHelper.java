package com.dalcs.quickcash.util;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.auth.oauth2.GoogleCredentials;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * helper class for sending logic
 */
public class JobNotificationHelper {
    //initialize variables
    private RequestQueue requestQueue;
    private final Context context;
    private static final String CREDENTIALS_FILE_PATH = "quickcash-f0692-5c1c57a5996e.json";
    static final String PUSH_NOTIFICATION_ENDPOINT = "https://fcm.googleapis.com/v1/projects/quickcash-f0692/messages:send";

    /**
     * constructor
     * @param context apps current context
     */
    public JobNotificationHelper(Context context){
        this.context = context;
        this.requestQueue = Volley.newRequestQueue(context);
    }

    /**
     * get the token so that a notification can be sent
     * @param listener listener thats waiting for the token
     */
    public void getAccessToken(AccessTokenListener listener) {
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            try {
                InputStream serviceAccountStream = context.getAssets().open(CREDENTIALS_FILE_PATH);
                GoogleCredentials googleCredentials = GoogleCredentials
                        .fromStream(serviceAccountStream)
                        .createScoped(Collections.singletonList("https://www.googleapis.com/auth/firebase.messaging"));

                googleCredentials.refreshIfExpired(); // This will refresh the token if it's expired
                String token = googleCredentials.getAccessToken().getTokenValue();
                listener.onAccessTokenReceived(token);
                Log.d("token","token"+token);
            } catch (IOException e) {
                listener.onAccessTokenError(e);
            }
        });
        executorService.shutdown();
    }

    /**
     * send the notification to the device
     * @param job job that the notification is referencing
     */
    public void sendNotifToDevice(Job job){
        getAccessToken(new AccessTokenListener() {
            @Override
            public void onAccessTokenReceived(String token) {
                //send notif once token received
                sendNotification(token, job);
            }

            @Override
            public void onAccessTokenError(Exception exception) {
                Toast.makeText(context, "Error getting access token: " + exception.getMessage(), Toast.LENGTH_LONG).show();
                exception.printStackTrace();
            }
        });

    }

    /**
     * Send the notification
     * @param authToken FCM token
     * @param job job topic
     */
    public void sendNotification(String authToken, Job job) {
        try {
            // Build the notification payload
            JSONObject notificationJSONBody = new JSONObject();
            notificationJSONBody.put("title", "New Job Created: " + job.title);
            notificationJSONBody.put("body", "A new job is created in your city.");

            JSONObject android= new JSONObject();
            android.put("notification", notificationJSONBody);

            JSONObject dataJSON = new JSONObject();
            dataJSON.put("jobId", String.valueOf(job.getJobId()));
            dataJSON.put("title", job.title);
            dataJSON.put("category", job.category);
            dataJSON.put("employerId", String.valueOf(job.employerId));
            dataJSON.put("jobLocation", job.location);
            dataJSON.put("payRate", String.valueOf(job.payRate));
            dataJSON.put("description", job.description);
            dataJSON.put("timestamp", String.valueOf(job.getTimestamp()));

            JSONObject messageJSONBody = new JSONObject();
            messageJSONBody.put("topic", "jobs");
            messageJSONBody.put("android", android);
            messageJSONBody.put("data", dataJSON);

            JSONObject pushNotificationJSONBody = new JSONObject();
            pushNotificationJSONBody.put("message", messageJSONBody);

            // Log the complete JSON payload for debugging
            Log.d("FCM", "Payload: " + pushNotificationJSONBody);

            // Create the request
            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    PUSH_NOTIFICATION_ENDPOINT,
                    pushNotificationJSONBody,
                    response -> {
                        Log.d("FCM", "Response: " + response.toString());
                        Toast.makeText(context, "Notification Sent Successfully", Toast.LENGTH_SHORT).show();
                    },
                    error -> {
                        Log.e("FCM", "Error Response: " + error.toString());
                        if (error.networkResponse != null) {
                            Log.e("NotificationError", "Status Code: " + error.networkResponse.statusCode);
                            Log.e("NotificationError", "Error Data: " + new String(error.networkResponse.data));
                        }
                        Toast.makeText(context, "Failed to Send Notification", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json; charset=UTF-8");
                    headers.put("Authorization", "Bearer " + authToken);
                    Log.d("NotificationHeaders", "Headers: " + headers.toString());
                    return headers;
                }
            };

            // Add the request to the queue
            requestQueue.add(request);
        } catch (JSONException e) {
            Log.e("NotificationJSONException", "Error creating notification JSON: " + e.getMessage());
            Toast.makeText(context, "Error creating notification payload", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

}
