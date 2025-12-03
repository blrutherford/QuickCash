package com.dalcs.quickcash.ui;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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
import com.dalcs.quickcash.util.NotificationSender;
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
    private NotificationSender notificationSender;
    private JobCRUD jobCrud;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        jobCrud = new JobCRUD();
        notificationSender = new NotificationSender(this);

        Button btnTest = findViewById(R.id.btnTestJob);
        btnTest.setOnClickListener(v -> simulateNewJob());
    }

    public void simulateNewJob(){
        Job testJob = new Job();
        testJob.setTitle("Test Job");
        testJob.setLocation("Mountain View");
        testJob.setDescription("This is a test job to check if notifications are working");

        if(jobCrud != null){
            jobCrud.checkJobMatch(testJob);
        }
    }
}