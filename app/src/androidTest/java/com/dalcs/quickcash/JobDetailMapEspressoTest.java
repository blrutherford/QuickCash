package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.dalcs.quickcash.ui.Employee.Search.JobDetail;
import com.dalcs.quickcash.ui.Employee.Search.JobMapActivity;

import org.hamcrest.Matchers;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class JobDetailMapEspressoTest {

    private static final String TEST_TITLE = "testJobwithLocation";
    private static final String TEST_LOCATION =
            "1600 Amphitheatre Pkwy, Mountain View, CA 94043, USA";

    @Rule
    public ActivityScenarioRule<JobDetail> rule =
            new ActivityScenarioRule<>(
                    new Intent(
                            ApplicationProvider.getApplicationContext(),
                            JobDetail.class
                    )
                            .putExtra("title", TEST_TITLE)
                            .putExtra("location", TEST_LOCATION)
                            .putExtra("category", "Plumbing")
                            .putExtra("employerId", "abc123")
                            .putExtra("payRate", "20")
                            .putExtra("timestamp", System.currentTimeMillis())
                            .putExtra("description", "happy")
            );

    @Before
    public void setUp() {
        Intents.init();
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    @Test
    public void viewOnMap_withValidLocation_opensJobMapActivity() {
        onView(withId(R.id.viewOnMap)).perform(click());

        intended(Matchers.allOf(
                hasComponent(JobMapActivity.class.getName()),
                hasExtra("location", TEST_LOCATION),
                hasExtra("title", TEST_TITLE)
        ));
    }
}
