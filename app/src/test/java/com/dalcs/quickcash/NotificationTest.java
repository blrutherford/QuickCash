package com.dalcs.quickcash;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.PendingIntent;
import android.content.Context;
import android.content.SharedPreferences;

import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.util.JobNotificationManager;
import com.dalcs.quickcash.util.NotificationSender;
import com.dalcs.quickcash.util.Job;
import com.dalcs.quickcash.util.UserLocation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.ibm.icu.util.CodePointMap;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;
import org.robolectric.versioning.AndroidVersions;

/**
 * Tests the backend logic for notifications
 */
@RunWith(MockitoJUnitRunner.class)
public class NotificationTest {

    NotificationSender sender;
    UserCRUD userCRUD;
    JobNotificationManager manager;
    PendingIntent intent;
    String uid;
    SharedPreferences prefs;
    SharedPreferences.Editor editor;
    Context context;


    @Before
    public void setup(){
        userCRUD = mock(UserCRUD.class);
        sender = mock(NotificationSender.class);
        context = mock(Context.class);
        prefs = mock(SharedPreferences.class);
        editor = mock(SharedPreferences.Editor.class);
        intent = mock(PendingIntent.class);
        uid = "user123";

        when(context.getSharedPreferences(anyString(), anyInt())).thenReturn(prefs);
        when(prefs.getString(eq("user_city"), eq(null))).thenReturn("Halifax");
        manager = new JobNotificationManager(context, sender);
    }

    @Test
    public void testSendNotifSuccess(){
        simulateNewJob("TestJob", "Halifax");
        verify(sender, times(1)).showNotification(anyString(), anyString(), any());
    }

    @Test
    public void testSendNotifFailure(){
        simulateNewJob("Test Job", "Toronto");

        verify(sender, times(0)).showNotification(anyString(), anyString(), any());

    }

    public void simulateNewJob(String title, String location){
        manager.handleNewJob(title, location, intent, "uid123");
    }

}
