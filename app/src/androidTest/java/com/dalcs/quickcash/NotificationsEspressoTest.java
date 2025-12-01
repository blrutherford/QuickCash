package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.ui.ViewPushNotificationActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class NotificationsEspressoTest {

    @Rule
    public ActivityScenarioRule<ViewPushNotificationActivity> activityRule =
            new ActivityScenarioRule<>(
                    new Intent(
                            ApplicationProvider.getApplicationContext(),
                            ViewPushNotificationActivity.class
                    )
                            .putExtra("title", "Test Title")
                            .putExtra("body", "Test Body")
                            .putExtra("jobID", "123")
                            .putExtra("location", "Halifax")

            );

    @Test
    public void fieldsAreDisplayed(){
        onView(withId(R.id.titleTV)).check(matches(withText("Test Title")));
        onView(withId(R.id.bodyTV)).check(matches(withText("Test Body")));
        onView(withId(R.id.jobIdTV)).check(matches(withText("123")));
        onView(withId(R.id.jobLocationTV)).check(matches(withText("Halifax")));
    }
}
