package com.dalcs.quickcash.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.util.Job;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

// Use the AndroidJUnit4 runner for instrumented tests
@RunWith(AndroidJUnit4.class)
public class JobApplicationReviewActivityEspressoTest {

    // This is a helper method to create an Intent with a mock Job object.
    // This is much cleaner than creating it inside the @Rule declaration.
    private static Intent createIntentWithJob() {
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, JobApplicationReviewActivity.class);

        // Create a fake Job object for our test
        Job mockJob = new Job();
        mockJob.setJobId("test-job-123");
        mockJob.setTitle("Espresso Test Developer");
        mockJob.setCategory("Software Engineering");
        mockJob.setPayRate("75.00");
        mockJob.setDescription("Write amazing Espresso tests for Android apps.");
        mockJob.setEmployerId("test-employer-456");
        mockJob.setLocation("Remote");
        mockJob.setTimestamp(System.currentTimeMillis()); // Use a long for the timestamp

        // Put the entire serializable Job object into the intent
        intent.putExtra("JOB_OBJECT", mockJob);
        return intent;
    }

    // This rule launches the activity with our custom intent before each test
    @Rule
    public ActivityScenarioRule<JobApplicationReviewActivity> activityRule =
            new ActivityScenarioRule<>(createIntentWithJob());

    @Test
    public void jobDetails_areCorrectlyDisplayed_onActivityLaunch() {
        // Test 1: Check if the Job Title is displayed correctly
        onView(withId(R.id.jobDetailsTitle))
                .check(matches(withText("Espresso Test Developer")));

        // Test 2: Check if the Pay Rate is displayed correctly (including formatting)
        onView(withId(R.id.jobDetailsPayRate))
                .check(matches(withText("$75.00 / hour")));

        // Test 3: Check if the Job Type/Category is displayed correctly
        onView(withId(R.id.jobDetailsType))
                .check(matches(withText("Software Engineering")));

        // Test 4: Check if the Job Description is displayed correctly
        onView(withId(R.id.jobDetailsDescription))
                .check(matches(withText("Write amazing Espresso tests for Android apps.")));
    }
}
