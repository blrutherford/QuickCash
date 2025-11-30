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

import java.util.Date;

@RunWith(AndroidJUnit4.class)
public class JobApplicationReviewActivityEspressoTest {

    // This method sets up the Intent before the activity is launched
    private static Intent createIntentWithJob() {
        Context context = ApplicationProvider.getApplicationContext();
        Intent intent = new Intent(context, JobApplicationReviewActivity.class);

        // Create a mock Job object
        Job mockJob = new Job();
        mockJob.setTitle("UI Test Developer");
        mockJob.setPayRate("99.00");
        mockJob.setCategory("Testing"); // Assuming setCategory exists for consistency
        mockJob.setDescription("Write and run Espresso tests.");
        mockJob.setJobId("job-espresso-test");
        mockJob.setEmployerId("employer-espresso-test");
        mockJob.setLocation("Virtual");
        mockJob.setTimestamp(new Date());

        intent.putExtra("JOB_OBJECT", mockJob);
        return intent;
    }

    @Rule
    public ActivityScenarioRule<JobApplicationReviewActivity> activityRule = new ActivityScenarioRule<>(createIntentWithJob());

    @Test
    public void testJobDetailsAreDisplayed() {
        // Check if the Job Title is displayed correctly
        onView(withId(R.id.jobDetailsTitle))
                .check(matches(withText("UI Test Developer")));

        // Check if the Pay Rate is displayed correctly
        onView(withId(R.id.jobDetailsPayRate))
                .check(matches(withText("$99.00 / hour")));

        // Check if the Job Type/Category is displayed correctly
        onView(withId(R.id.jobDetailsType))
                .check(matches(withText("Testing")));

        // Check if the Job Description is displayed correctly
        onView(withId(R.id.jobDetailsDescription))
                .check(matches(withText("Write and run Espresso tests.")));
    }
}
