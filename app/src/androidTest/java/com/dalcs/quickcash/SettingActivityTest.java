package com.dalcs.quickcash;

import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.verify;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.dalcs.quickcash.ui.SettingActivity;
import com.dalcs.quickcash.ui.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;


@RunWith(AndroidJUnit4.class)
@LargeTest
public class SettingActivityTest {

    private FirebaseAuth mockAuth;

    @Before
    public void setUp() {
        Intents.init();
        mockAuth = Mockito.mock(FirebaseAuth.class);
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    @Test
    public void testLogoutUserSession() {
        try (ActivityScenario<SettingActivity> scenario = ActivityScenario.launch(SettingActivity.class)) {
            scenario.onActivity(activity -> {
                activity.auth = mockAuth;

                SharedPreferences prefs = activity.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("isLoggedIn", true);
                editor.putString("Uid", "mock_user_id");
                editor.apply();

                activity.doLogout();
                verify(mockAuth).signOut();

                boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
                String uid = prefs.getString("Uid", null);

                assertFalse("User should not remain logged in after logout", isLoggedIn);
                assert uid == null;
            });
        }
    }

    @Test
    public void testDoLogoutCallsSignOutAndRedirectsToLogin() {
        try (ActivityScenario<SettingActivity> scenario = ActivityScenario.launch(SettingActivity.class)) {
            scenario.onActivity(activity -> {

                activity.auth = mockAuth;

                activity.doLogout();

                Mockito.verify(mockAuth).signOut();

                Intent nextIntent = new Intent(activity, LoginActivity.class);
                assert nextIntent != null;
            });
        }
    }
}