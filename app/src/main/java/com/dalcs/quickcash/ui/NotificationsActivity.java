package com.dalcs.quickcash.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.NotificationAdapter;
import com.dalcs.quickcash.util.NotificationItem;
import com.dalcs.quickcash.util.NotificationSender;

import java.util.ArrayList;

/**
 * This class runs the notifications UI components
 * onCreate initializes te layout for the in-app notifications page
 * and displays a notification anytime a new job is added in a users location
 *
 * The greyed out code was for manual testing if the push notification goes through on the emulator
 */

public class NotificationsActivity extends AppCompatActivity {
    //initialize variables
    private NotificationSender notificationSender;
    private JobCRUD jobCrud;
    private RecyclerView recyclerView;
    private NotificationAdapter notificationAdapter;
    private ArrayList<NotificationItem> notifList = new ArrayList<>();

    /**
     * This method sets up all the UI components for noifications
     * @param savedInstanceState The state the app is currently in
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        jobCrud = new JobCRUD();
        notificationSender = new NotificationSender(this);

        //listen for when a new job is added in a users location
        jobCrud.listenForNewJob(matchJob -> {
            //send a notification if it matches
            notificationSender.getDeviceToken(deviceToken -> {
                notificationSender.tokenProvider.getAccessToken(serverToken -> {
                    notificationSender.sendJobNotification(serverToken, deviceToken);
                });
            });

                addNotification(new NotificationItem(
                        "New Job Near You!",
                        matchJob.getTitle(),
                        matchJob.getLocation()
                ));
            });

        recyclerView = findViewById(R.id.notificationsRecycler);
        notificationAdapter = new NotificationAdapter(notifList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(notificationAdapter);


        /*
        //This code was used for testing if the logic actually sends a push notification

        Button testBtn = findViewById(R.id.btnTestJob);
        testBtn.setOnClickListener(v -> {
            Log.d("NotificationsActivity", "Button clicked");
            Job testJob = new Job();
            testJob.setTitle("Test Job");
            testJob.setLocation("Mountain View");
            testJob.setDescription("This is a test");

            notificationSender.showLocalNotif("New Job Near You!", testJob.getTitle());
        });
         */
    }

    private void addNotification(NotificationItem item){
        notifList.add(0, item);
        notificationAdapter.notifyItemInserted(0);
    }
    /*
    //continuation of manual testing

    public void testNotification(){
        simulateNewJob();
    }

    public void simulateNewJob(){
        Job testJob = new Job();
        testJob.setTitle("Test Job");
        testJob.setLocation("Mountain View");
        testJob.setDescription("This is a test");

        notificationSender.showLocalNotif("New Job Near You!", testJob.getTitle());

        notificationSender.tokenProvider.getAccessToken(token -> {
            notificationSender.sendJobNotification(token);
        });
    }
     */

}