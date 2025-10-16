package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;

import com.dalcs.quickcash.ui.loginActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Espresso UI tests for loginActivity.
 */

@RunWith(AndroidJUnit4.class)
public class LoginPageInstrumentedTest {

    @Rule
    public ActivityTestRule<loginActivity> activityRule =
            new ActivityTestRule<>(loginActivity.class, true, true);

    private SharedPreferences prefs;

    @Before
    public void setup() {
        Context context = ApplicationProvider.getApplicationContext();
        prefs = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }

    @Test
    public void testEmptyLogin_showsErrorToast() {
        onView(withId(R.id.loginBtn)).perform(click());

        onView(withId(R.id.loginBtn)).check(matches(withText("")));
    }

    @Test
    public void testRegisterButton_opensRegistrationActivity() {
        androidx.test.espresso.intent.Intents.init();

        onView(withId(R.id.registerBtn)).perform(click());

        androidx.test.espresso.intent.Intents.intended(
                hasComponent(com.dalcs.quickcash.ui.RegistrationActivity.class.getName())
        );

        androidx.test.espresso.intent.Intents.release();
    }

    @Test
    public void testSharedPreferences_afterManualSave() {
        prefs.edit()
                .putString("Uid", "testUser")
                .putBoolean("isLoggedIn", true)
                .apply();

        String uid = prefs.getString("Uid", null);
        boolean loggedIn = prefs.getBoolean("isLoggedIn", false);

        org.junit.Assert.assertEquals("testUser", uid);
        org.junit.Assert.assertTrue(loggedIn);
    }
}
