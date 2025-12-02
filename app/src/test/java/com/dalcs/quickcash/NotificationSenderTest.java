package com.dalcs.quickcash;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.android.volley.*;
import com.android.volley.toolbox.JsonObjectRequest;

import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.JobsCallback;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.ui.NotificationsActivity;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.NotificationSender;
import com.dalcs.quickcash.util.UserLocation;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;

import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class NotificationSenderTest {

    DatabaseReference mockRef;
    Query mockQuery;
    NotificationsActivity activity;
    UserCRUD userCRUD;
    JobCRUD jobCRUD;
    Job testJob;

    @Before
    public void setup(){
        activity = mock(NotificationsActivity.class);
        userCRUD = mock(UserCRUD.class);
        jobCRUD = new JobCRUD();

        activity.userCRUD = userCRUD;
        activity.jobCrud = jobCRUD;
        testJob = new Job();
        testJob.setLocation("Halifax");
    }

    @Test
    public void testSendNotifSuccess(){
        doAnswer(invocation -> {
            UserLocation.LocationCallback callback = invocation.getArgument(1);
            callback.onLocationResult("Halifax");
            return null;
        }).when(userCRUD).getUserLocation(anyString(), any());

        jobCRUD.checkAndSendNotification(testJob);

        verify(activity, times(1)).sendNotification("token123");
    }

    @Test
    public void testSend(){
    }

}
