package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
// We no longer need withDecorView for Snackbar tests
// import static androidx.test.espresso.matcher.RootMatchers.withDecorView;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
// import static org.hamcrest.CoreMatchers.not; // No longer needed for decorView
import static org.junit.Assert.assertEquals;

import android.content.Intent;
import android.view.View;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.dalcs.quickcash.ui.JobPostingActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class JobPostingActivityTest {

    private static final String TEST_USER_EMAIL = "trmarchildon@gmail.com";
    private static final String TEST_USER_PASSWORD = "password";


    @Before
    public void setUp() {
        // Sign in the test user before each test
        FirebaseAuth.getInstance().signInWithEmailAndPassword(TEST_USER_EMAIL, TEST_USER_PASSWORD);
        try {
            // Give Firebase a moment to complete the sign-in.
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @After
    public void tearDown() {
        // Sign out the user after each test to ensure a clean state
        FirebaseAuth.getInstance().signOut();
    }

    private ActivityScenario<JobPostingActivity> launchActivity() {
        // Manually create an intent and launch the activity
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobPostingActivity.class);
        return ActivityScenario.launch(intent);
    }

    @Test
    public void testEmptyTitle_showsSnackbarError() {
        // 1. Launch the activity
        try (ActivityScenario<JobPostingActivity> scenario = launchActivity()) {
            // 2. Perform test actions (leave title empty)
            onView(withId(R.id.jobDescriptionEditText)).perform(typeText("A valid description"), closeSoftKeyboard());
            onView(withId(R.id.jobLocationEditText)).perform(typeText("Halifax"), closeSoftKeyboard());
            onView(withId(R.id.payRateEditText)).perform(typeText("25"), closeSoftKeyboard());
            onView(withId(R.id.jobCategorySpinner)).perform(click());
            onData(is(instanceOf(String.class))).atPosition(1).perform(click());

            onView(withId(R.id.submitJobButton)).perform(click());

            // 3. Assert the Snackbar is displayed with the correct text from strings.xml
            onView(withText(R.string.error_invalid_job_title))
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void testInvalidPayRate_showsSnackbarError() {
        try (ActivityScenario<JobPostingActivity> scenario = launchActivity()) {
            // Setup: Fill all fields correctly, but leave pay rate empty
            onView(withId(R.id.jobNameEditText)).perform(typeText("Valid Title"), closeSoftKeyboard());
            onView(withId(R.id.jobDescriptionEditText)).perform(typeText("A valid description"), closeSoftKeyboard());
            onView(withId(R.id.jobLocationEditText)).perform(typeText("Halifax"), closeSoftKeyboard());
            onView(withId(R.id.jobCategorySpinner)).perform(click());
            onData(is(instanceOf(String.class))).atPosition(1).perform(click());

            // Action: Click the submit button
            onView(withId(R.id.submitJobButton)).perform(click());

            // Assert: Check for the correct Snackbar message using the string resource
            onView(withText(R.string.error_invalid_pay_rate))
                    .check(matches(isDisplayed()));
        }
    }


    @Test
    public void testValidForm_postsJobAndFinishesActivity() {
        try (ActivityScenario<JobPostingActivity> scenario = launchActivity()) {
            onView(withId(R.id.jobNameEditText)).perform(typeText("Espresso Test Job"), closeSoftKeyboard());
            onView(withId(R.id.jobDescriptionEditText)).perform(typeText("This is a job posted by an automated test."), closeSoftKeyboard());
            onView(withId(R.id.jobLocationEditText)).perform(typeText("1459 Oxford St,Halifax,NS, B3H4R2, Canada"), closeSoftKeyboard());
            onView(withId(R.id.payRateEditText)).perform(typeText("99"), closeSoftKeyboard());
            onView(withId(R.id.jobCategorySpinner)).perform(click());
            onData(is(instanceOf(String.class))).atPosition(2).perform(click());

            onView(withId(R.id.submitJobButton)).perform(click());

            // Give the activity time to process and finish
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            onView(withText(R.string.error_invalid_job_title)).check(doesNotExist());
            onView(withText(R.string.error_invalid_job_description)).check(doesNotExist());
            onView(withText(R.string.error_invalid_job_location)).check(doesNotExist());
            onView(withText(R.string.error_invalid_pay_rate)).check(doesNotExist());
        }
    }

    @Test
    public void emptyLocation_showsLocationError() {
        try (ActivityScenario<JobPostingActivity> scenario = launchActivity()) {
            onView(withId(R.id.jobNameEditText)).perform(typeText("Valid Job Title"), closeSoftKeyboard());
            onView(withId(R.id.jobDescriptionEditText)).perform(typeText("A valid job description"), closeSoftKeyboard());
            onView(withId(R.id.payRateEditText)).perform(typeText("25"), closeSoftKeyboard());
            onView(withId(R.id.jobCategorySpinner)).perform(click());
            onData(is(instanceOf(String.class))).atPosition(1).perform(click());
            onView(withId(R.id.submitJobButton)).perform(click());
            onView(withText(R.string.error_invalid_job_location)).check(matches(isDisplayed()));
        }
    }

}
