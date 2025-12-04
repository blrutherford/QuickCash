package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.NotificationSender;

public class NotificationsActivity extends AppCompatActivity {
    private NotificationSender notificationSender;
    private JobCRUD jobCrud;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        jobCrud = new JobCRUD();
        notificationSender = new NotificationSender(this);

        jobCrud.listenForNewJob(matchJob -> {
            notificationSender.showLocalNotif("New Job Near You!", "A new job has been posted in your area");
        });

        Button testBtn = findViewById(R.id.btnTestJob);
        testBtn.setOnClickListener(v -> {
            Log.d("NotificationsActivity", "Button clicked");
            Job testJob = new Job();
            testJob.setTitle("Test Job");
            testJob.setLocation("Mountain View");
            testJob.setDescription("This is a test");

            notificationSender.showLocalNotif("New Job Near You!", testJob.getTitle());
        });

    }

    public void testNotification(){
        simulateNewJob();
    }

    public void simulateNewJob(){
        Job testJob = new Job();
        testJob.setTitle("Test Job");
        testJob.setLocation("Mountain View");
        testJob.setDescription("This is a test");

        notificationSender.showLocalNotif("New Job Near You!", testJob.getTitle());
    }
}