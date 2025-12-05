package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.util.ViewPushNotificationActivity;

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
                            .putExtra("jobId", "123")
                            .putExtra("jobLocation", "Halifax")

            );

    /**
     Test to make sure notification fields are displayed properly
     */
    @Test
    public void fieldsAreDisplayed(){
        onView(withId(R.id.titleTV)).check(matches(withText("Test Title")));
        onView(withId(R.id.bodyTV)).check(matches(withText("Test Body")));
        onView(withId(R.id.jobIdTV)).check(matches(withText("123")));
        onView(withId(R.id.jobLocationTV)).check(matches(withText("Halifax")));
    }

    @Test
    public void recyclerViewIsDisplayed(){
        onView(withId(R.id.notificationsRecycler))
                .check(matches(isDisplayed()));
    }

    @Test
    public void addNotificationUpdatesRecycler(){
        activityRule.getScenario().onActivity(activity -> {
            activity.addNotificationForTesting(
                    "New Job",
                    "A job was posted",
                    "999",
                    "Halifax"
            );
        });

        onView(withText("New Job"))
                .check(matches(isDisplayed()));
        onView(withText("A job was posted"))
                .check(matches(isDisplayed()));
    }

    @Test
    public void firebaseAddsNotif(){
        activityRule.getScenario().onActivity(activity -> {
            activity.fakeFirebaseCallbackForTetsing(
                    "Job Title",
                    "Neww job available",
                    "555",
                    "Halifax"
            );
        });
    }

    @Test
    public void clickNotifOpensDetails(){
        activityRule.getScenario().onActivity(activity -> {
            activity.addNotificationForTesting(
                    "Click Test",
                    "Body",
                    "321",
                    "Halifax"
            );
        });

        onView(withText("Click Test")).perform(click());
        onView(withId(R.id.jobIdTV)).check(matches(withText("321")));
    }
}
