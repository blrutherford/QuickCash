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

import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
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

@RunWith(MockitoJUnitRunner.class)
public class NotificationSenderTest {

    NotificationSender sender;
    DatabaseReference mockDbRef;
    UserCRUD userCRUD;
    JobCRUD jobCRUD;
    MockedStatic<FirebaseAuth> mock;

    @Before
    public void setup(){
        userCRUD = mock(UserCRUD.class);
        mockDbRef = mock(DatabaseReference.class);
        jobCRUD = new JobCRUD(userCRUD, mockDbRef);
        jobCRUD.userCRUD = userCRUD;

        sender = mock(NotificationSender.class);
        mock = mockStatic(FirebaseAuth.class);
        FirebaseAuth mAuth = mock(FirebaseAuth.class);
        mock.when(FirebaseAuth::getInstance).thenReturn(mAuth);
        when(mAuth.getUid()).thenReturn("user123");
    }

    @After
    public void teardown(){
        mock.close();
    }

    @Test
    public void testSendNotifSuccess(){
        simulateNewJob("Halifax", "Halifax");
        verify(sender, times(1)).showLocalNotif(eq("New Job Near You!"), eq("Test Job"));
    }

    @Test
    public void testSendNotifFailure(){
        simulateNewJob("Halifax", "Toronto");

        verify(sender, times(0)).showLocalNotif(anyString(), anyString());

    }

    private void simulateNewJob(String jobCity, String userCity){
        doAnswer(invocation -> {
            UserLocation.LocationCallback callback = invocation.getArgument(1);
            callback.onLocationResult(userCity);
            return null;
        }).when(jobCRUD.userCRUD).getUserLocation(anyString(), any());

        Job testJob = new Job();
        testJob.setTitle("Test Job");
        testJob.setLocation(jobCity);
        testJob.setDescription("This is a test job to check if notifications are working");

        jobCRUD.checkJobMatch(testJob, job ->sender.showLocalNotif("New Job Near You!", job.getTitle()));
    }

}
