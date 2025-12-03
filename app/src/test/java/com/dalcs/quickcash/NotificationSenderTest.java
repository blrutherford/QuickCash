package com.dalcs.quickcash;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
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
import com.dalcs.quickcash.util.AccessTokenListener;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.NotificationSender;
import com.dalcs.quickcash.util.UserLocation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;

import org.mockito.MockedStatic;
import org.mockito.Mockito;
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

    MockedStatic<FirebaseAuth> mock;

    @Before
    public void setup(){
        activity = mock(NotificationsActivity.class);
        userCRUD = mock(UserCRUD.class);
        mockRef = mock(DatabaseReference.class);
        jobCRUD = spy(new JobCRUD(activity, mockRef, userCRUD));

        doAnswer(invocation -> {
            AccessTokenListener listener = invocation.getArgument(1);
            listener.onAccessTokenReceived("token123");
            return null;
        }).when(activity).getAccessToken(any(), any());

        mock = mockStatic(FirebaseAuth.class);
        FirebaseAuth mockAuth = mock(FirebaseAuth.class);
        when(FirebaseAuth.getInstance()).thenReturn(mockAuth);
        when(mockAuth.getUid()).thenReturn("user123");

        activity.userCRUD = userCRUD;
        activity.jobCrud = jobCRUD;
        testJob = new Job();
        testJob.setLocation("Halifax");
    }

    @After
    public void teardown(){
        mock.close();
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
    public void testSendNotifFailure(){
        doAnswer(invocation -> {
            UserLocation.LocationCallback callback = invocation.getArgument(1);
            callback.onLocationResult("Toronto");
            return null;
        }).when(userCRUD).getUserLocation(anyString(), any());

        jobCRUD.checkAndSendNotification(testJob);

        verify(activity, times(0)).sendNotification(anyString());

    }

}
