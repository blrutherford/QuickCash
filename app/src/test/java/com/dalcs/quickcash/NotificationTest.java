package com.dalcs.quickcash;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.PendingIntent;

import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.util.JobNotificationManager;
import com.dalcs.quickcash.util.NotificationSender;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.UserLocation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;
import org.robolectric.versioning.AndroidVersions;

@RunWith(MockitoJUnitRunner.class)
public class NotificationTest {

    NotificationSender sender;
    UserCRUD userCRUD;
    JobNotificationManager manager;
    PendingIntent intent;
    String uid;


    @Before
    public void setup(){
        userCRUD = mock(UserCRUD.class);
        sender = mock(NotificationSender.class);
        manager = new JobNotificationManager(userCRUD, sender);
        intent = mock(PendingIntent.class);
        uid = "user123";
    }

    @Test
    public void testSendNotifSuccess(){
        simulateNewJob("Halifax", "Halifax");
        verify(sender, times(1)).showNotification(anyString(), anyString(), any());
    }

    @Test
    public void testSendNotifFailure(){
        simulateNewJob("Halifax", "Toronto");

        verify(sender, times(0)).showNotification(anyString(), anyString(), any());

    }

    public void simulateNewJob(String jobCity, String userCity){
        doAnswer(invocation -> {
            UserLocation.LocationCallback callback = invocation.getArgument(1);
            callback.onLocationResult(userCity);
            return null;
        }).when(userCRUD).getUserLocation(eq(uid), any());

        Job job = new Job();
        job.setTitle("Test job");
        job.setDescription("Unit test notification");
        job.setLocation(jobCity);

        manager.handleNewJob(job.getTitle(), job.getLocation(), intent, "user123");

    }

}
