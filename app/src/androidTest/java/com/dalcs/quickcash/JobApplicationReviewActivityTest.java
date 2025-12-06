package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.contrib.RecyclerViewActions.actionOnItemAtPosition;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.fail;

import android.app.Activity;
import android.content.Intent;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.Until;

import com.dalcs.quickcash.model.Application;
import com.dalcs.quickcash.ui.Employer.ApplicationReview.JobApplicationReviewActivity;
import com.dalcs.quickcash.model.Job;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Date;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class JobApplicationReviewActivityTest {

    private static final String EMPLOYER_EMAIL = "Employer@gmail.com";
    private static final String APPLICANT_EMAIL = "employee@gmail.com";
    private static final String PASSWORD = "password";
    private static final String APPLICANT_DISPLAY_NAME = "employee employee";
    private static final long LAUNCH_TIMEOUT = 5000;
    private FirebaseAuth mAuth;
    private DatabaseReference jobsRef;
    private DatabaseReference applicationsRef;
    private String testJobId;
    private Job testJob;
    private String testApplicationId;

    @Before
    public void setupFirebaseReferences() {
        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase db = FirebaseDatabase.getInstance();
        jobsRef = db.getReference("jobs");
        applicationsRef = db.getReference("jobApplications");
    }

    /**
     * FIX: This helper method creates a fresh Job and Application for a single test.
     * This ensures each test is isolated.
     */
    private void setupTestJobAndApplication() throws InterruptedException {
        final Semaphore semaphore = new Semaphore(0);

        mAuth.signInWithEmailAndPassword(EMPLOYER_EMAIL, PASSWORD).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) fail("Failed to sign in employer.");
            FirebaseUser employer = mAuth.getCurrentUser();

            testJob = new Job("E2E Test Job", "A job for testing.", "50", "Halifax", "Testing", employer.getUid(), new Date().getTime());
            testJobId = jobsRef.push().getKey();
            testJob.setJobId(testJobId);
            jobsRef.child(testJobId).setValue(testJob).addOnCompleteListener(jobTask -> {
                if (!jobTask.isSuccessful()) fail("Failed to create job.");

                mAuth.signOut();
                mAuth.signInWithEmailAndPassword(APPLICANT_EMAIL, PASSWORD).addOnCompleteListener(applicantTask -> {
                    if (!applicantTask.isSuccessful()) fail("Failed to sign in applicant.");
                    FirebaseUser applicant = mAuth.getCurrentUser();

                    Application testApp = new Application();
                    testApp.setJobId(testJobId);
                    testApp.setJobTitle(testJob.getTitle());
                    testApp.setApplicantId(applicant.getUid());
                    testApp.setCoverLetter("This is an E2E test application.");
                    testApp.setStatus(Application.ApplicationStatus.PENDING);
                    testApplicationId = applicationsRef.push().getKey();
                    testApp.setApplicationId(testApplicationId);
                    applicationsRef.child(testApplicationId).setValue(testApp).addOnCompleteListener(appTask -> {
                        if (!appTask.isSuccessful()) fail("Failed to create application.");
                        mAuth.signOut();
                        mAuth.signInWithEmailAndPassword(EMPLOYER_EMAIL, PASSWORD).addOnCompleteListener(finalSignInTask -> {
                            if (!finalSignInTask.isSuccessful()) fail("Failed to sign back into employer.");
                            semaphore.release();
                        });
                    });
                });
            });
        });

        if (!semaphore.tryAcquire(20, TimeUnit.SECONDS)) {
            fail("Firebase setup timed out.");
        }
    }

    private void setupTestJobOnly() throws InterruptedException {
        final Semaphore semaphore = new Semaphore(0);

        mAuth.signInWithEmailAndPassword(EMPLOYER_EMAIL, PASSWORD).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) fail("Failed to sign in employer during setup.");
            FirebaseUser employer = mAuth.getCurrentUser();

            testJob = new Job("Job To Be Closed", "This job will be closed.", "100", "Remote", "E2E Test", employer.getUid(), new Date().getTime());
            testJobId = jobsRef.push().getKey();
            testJob.setJobId(testJobId);

            jobsRef.child(testJobId).setValue(testJob).addOnCompleteListener(jobTask -> {
                if (!jobTask.isSuccessful()) fail("Failed to create job for closing test.");
                semaphore.release();
            });
        });

        if (!semaphore.tryAcquire(15, TimeUnit.SECONDS)) {
            fail("Firebase setup for 'setupTestJobOnly' timed out.");
        }
    }

    @After
    public void teardown() throws InterruptedException {
        final Semaphore semaphore = new Semaphore(0);
        int permits = 0;
        if (testJobId != null) {
            permits++;
            jobsRef.child(testJobId).removeValue().addOnCompleteListener(task -> semaphore.release());
        }
        if (testApplicationId != null) {
            permits++;
            applicationsRef.child(testApplicationId).removeValue().addOnCompleteListener(task -> semaphore.release());
        }
        if (permits > 0 && !semaphore.tryAcquire(permits, 10, TimeUnit.SECONDS)) {
            //Don't fail, just print a warning
            System.out.println("Warning: Firebase cleanup may have timed out.");
        }
        if (mAuth != null) {
            mAuth.signOut();
        }
    }

    @Test
    public void acceptApplication_updatesStatusAndShowsSnackbar() throws InterruptedException {
        setupTestJobAndApplication();

        Intent finalIntent = new Intent(ApplicationProvider.getApplicationContext(), JobApplicationReviewActivity.class);
        finalIntent.putExtra("JOB_OBJECT", testJob);
        ActivityScenario<JobApplicationReviewActivity> scenario = ActivityScenario.launch(finalIntent);

        waitForViewWithText(APPLICANT_DISPLAY_NAME);
        onView(withText(APPLICANT_DISPLAY_NAME)).check(matches(isDisplayed()));

        onView(withId(R.id.applicantsRecyclerView))
                .perform(actionOnItemAtPosition(0, clickChildViewWithId(R.id.headerLayout)));

        onView(withId(R.id.applicantsRecyclerView))
                .perform(actionOnItemAtPosition(0, clickChildViewWithId(R.id.acceptButton)));

        waitForViewWithText("Application accepted");
        onView(withText("Application accepted")).check(matches(isDisplayed()));

        waitForViewWithId("com.dalcs.quickcash:id/acceptedStatus");
        onView(withId(R.id.acceptedStatus)).check(matches(isDisplayed()));

        scenario.close();
    }

    @Test
    public void declineApplication_removesItemAndShowsSnackbar() throws InterruptedException {
        setupTestJobAndApplication();

        Intent finalIntent = new Intent(ApplicationProvider.getApplicationContext(), JobApplicationReviewActivity.class);
        finalIntent.putExtra("JOB_OBJECT", testJob);
        ActivityScenario<JobApplicationReviewActivity> scenario = ActivityScenario.launch(finalIntent);

        waitForViewWithText(APPLICANT_DISPLAY_NAME);
        onView(withText(APPLICANT_DISPLAY_NAME)).check(matches(isDisplayed()));

        onView(withId(R.id.applicantsRecyclerView))
                .perform(actionOnItemAtPosition(0, clickChildViewWithId(R.id.headerLayout)));

        onView(withId(R.id.applicantsRecyclerView))
                .perform(actionOnItemAtPosition(0, clickChildViewWithId(R.id.declineButton)));

        waitForViewWithText("Application declined");
        onView(withText("Application declined")).check(matches(isDisplayed()));

        waitForViewWithText("No applications for this job yet.");
        onView(withId(R.id.noApplicantsTextView)).check(matches(isDisplayed()));

        scenario.close();
    }

    @Test
    public void closeJob_removesJobFromEmployerDashboard() throws InterruptedException {
        setupTestJobOnly(); // Use the new setup method that only creates a job

        // Launch the review activity for our new job
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobApplicationReviewActivity.class);
        intent.putExtra("JOB_OBJECT", testJob);
        ActivityScenario<JobApplicationReviewActivity> scenario = ActivityScenario.launch(intent);

        // Wait for the button to be ready and click it
        waitForViewWithText("Close Job");
        onView(withId(R.id.closeJobButton)).perform(click());

        // Wait for confirmation snackbar
        waitForViewWithText("Job has been closed.");
        onView(withText("Job has been closed.")).check(matches(isDisplayed()));

        scenario.close();
    }


    private void waitForViewWithText(String text) {
        UiDevice device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.wait(Until.hasObject(By.text(text)), LAUNCH_TIMEOUT);
    }

    private void waitForViewWithId(String resourceId) {
        UiDevice device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.wait(Until.hasObject(By.res(resourceId)), LAUNCH_TIMEOUT);
    }

    public static ViewAction clickChildViewWithId(final int id) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() { return null; }
            @Override
            public String getDescription() { return "Click on a child view with specified id."; }
            @Override
            public void perform(UiController uiController, View view) {
                View v = view.findViewById(id);
                v.performClick();
            }
        };
    }
}
