package com.dalcs.quickcash;

import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.dalcs.quickcash.ui.SettingActivity;
import com.dalcs.quickcash.ui.LoginActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;


@RunWith(AndroidJUnit4.class)
@LargeTest
public class SettingActivityTest {

    @Before
    public void setUp() {
        Intents.init();
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    @Test
    public void testLogoutClearsUserSession() {
        try (ActivityScenario<SettingActivity> scenario = ActivityScenario.launch(SettingActivity.class)) {
            scenario.onActivity(activity -> {
                SharedPreferences prefs = activity.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("isLoggedIn", true);
                editor.putString("Uid", "mock_user_id");
                editor.apply();

                activity.doLogout();

                boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
                String uid = prefs.getString("Uid", null);

                assertFalse(isLoggedIn);
                assertNull(uid);
            });

            intended(hasComponent(LoginActivity.class.getName()));
        }
    }

    @Test
    public void testDoLogoutRedirectsToLogin() {
        try (ActivityScenario<SettingActivity> scenario = ActivityScenario.launch(SettingActivity.class)) {
            scenario.onActivity(activity -> {
                activity.doLogout();
            });

            intended(hasComponent(LoginActivity.class.getName()));
        }
    }
}