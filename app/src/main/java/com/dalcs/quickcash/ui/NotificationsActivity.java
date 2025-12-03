package com.dalcs.quickcash.ui;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.JobsCallback;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.util.AccessTokenListener;
import com.dalcs.quickcash.util.Job;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.auth.oauth2.GoogleCredentials;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NotificationsActivity extends AppCompatActivity {

    private static final String CREDENTIALS_FILE_PATH = "quickcash-f0692-6c4ec3cc256c.json";
    private static final String PUSH_NOTIFICATION_ENDPOINT = "https://fcm.googleapis.com/v1/projects/quickcash-f0692/messages:send";
    private RequestQueue requestQueue;
    public UserCRUD userCRUD;
    public JobCRUD jobCrud;

    public void setRequestQueue(RequestQueue queue){
        this.requestQueue = queue;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);
        init();
        setListeners();

        jobCrud = new JobCRUD(this, FirebaseDatabase.getInstance().getReference("jobs"), new UserCRUD());

        jobCrud.listenForNewJob(new JobsCallback() {
            @Override
            public void onJobsLoaded(List<Job> jobs) {

            }

            @Override
            public void onError(String error) {

            }

            @Override
            public void onJobAdded(Job job) {
                jobCrud.checkAndSendNotification(job);
            }
        });

        Button btnTest = findViewById(R.id.btnTestJob);
        btnTest.setOnClickListener(v -> simulateNewJob());
    }

    private void init(){
        if (requestQueue == null){
            requestQueue = Volley.newRequestQueue(this);
        }
        FirebaseMessaging.getInstance().subscribeToTopic("jobs");
    }

    private void setListeners(){
        getAccessToken(this, new AccessTokenListener() {
            @Override
            public void onAccessTokenReceived(String token) {
                sendNotification(token);
            }

            @Override
            public void onAccessTokenError(Exception exception) {
                Toast.makeText(NotificationsActivity.this, "Error getting access token: "+ exception.getMessage(), Toast.LENGTH_LONG).show();
                exception.printStackTrace();
            }
        });


    }

    public void getAccessToken(Context context, AccessTokenListener listener){
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            try {
                InputStream serviceAccountStream = context.getAssets().open(CREDENTIALS_FILE_PATH);
                GoogleCredentials googleCreds = GoogleCredentials
                        .fromStream(serviceAccountStream)
                        .createScoped(Collections.singletonList("https://www.googleapis.com/auth/firebase.messaging"));
                googleCreds.refreshIfExpired();
                String token = googleCreds.getAccessToken().getTokenValue();
                listener.onAccessTokenReceived(token);
                Log.d("token", "token"+token);
            } catch (IOException e){
                listener.onAccessTokenError(e);
            }
        });
        executorService.shutdown();
    }

    public void sendNotification(String authToken){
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
            Toast.makeText(this, "Error creating notification payload", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    public void simulateNewJob(){
        Job testJob = new Job();
        testJob.setTitle("Test Job");
        testJob.setLocation("Mountain View");
        testJob.setDescription("This is a test job to check if notifications are working");

        if(jobCrud != null){
            jobCrud.checkAndSendNotification(testJob);
        }
    }
}