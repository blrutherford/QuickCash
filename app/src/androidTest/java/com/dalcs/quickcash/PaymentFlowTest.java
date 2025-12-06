package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.fail;

import android.content.Intent;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.Until;

import com.dalcs.quickcash.model.Application;
import com.dalcs.quickcash.model.Job;
import com.dalcs.quickcash.ui.Employer.ApplicationReview.JobApplicationReviewActivity;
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
public class PaymentFlowTest {

    private static final String EMPLOYER_EMAIL = "paypal@gmail.com";
    private static final String APPLICANT_EMAIL = "employee@gmail.com";
    private static final String EMPLOYER_PASSWORD = "Test1!";
    private static final String APPLICANT_PASSWORD = "password";
    private static final String APPLICANT_NAME = "employee employee"; // Adjust if your test user has a different name
    private static final long TIMEOUT = 30000; // Increased timeout for multi-step setup

    private FirebaseAuth mAuth;
    private DatabaseReference jobsRef;
    private DatabaseReference applicationsRef;
    private String testJobId;
    private Job testJob;
    private String testApplicationId;

    @Before
    public void setup() throws InterruptedException {
        mAuth = FirebaseAuth.getInstance();
        FirebaseDatabase db = FirebaseDatabase.getInstance();
        jobsRef = db.getReference("jobs");
        applicationsRef = db.getReference("jobApplications");

        // Clean up any old test data before running a new test
        cleanupFirebaseData();
        // Set up the full workflow: job created, application accepted, then marked as complete by employee
        setupTestJobAndMarkAsCompleteByEmployee();
    }


    private void setupTestJobAndMarkAsCompleteByEmployee() throws InterruptedException {
        final Semaphore semaphore = new Semaphore(0);

        // 1. Sign in as employer to create the job
        mAuth.signInWithEmailAndPassword(EMPLOYER_EMAIL, EMPLOYER_PASSWORD).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) fail("Failed to sign in employer: " + task.getException());
            FirebaseUser employer = mAuth.getCurrentUser();

            // 2. Create the Job
            testJob = new Job("Payment Test Job", "Job for full workflow test.", "25", "Halifax", "Testing", employer.getUid(), new Date().getTime());
            testJobId = jobsRef.push().getKey();
            testJob.setJobId(testJobId);
            jobsRef.child(testJobId).setValue(testJob).addOnCompleteListener(jobTask -> {
                if (!jobTask.isSuccessful()) fail("Failed to create job.");

                // 3. Sign out and sign in as applicant to create the application
                mAuth.signOut();
                mAuth.signInWithEmailAndPassword(APPLICANT_EMAIL, APPLICANT_PASSWORD).addOnCompleteListener(applicantTask -> {
                    if (!applicantTask.isSuccessful()) fail("Failed to sign in applicant: " + applicantTask.getException());
                    FirebaseUser applicant = mAuth.getCurrentUser();

                    // 4. Create the Application
                    Application testApp = new Application();
                    testApp.setJobId(testJobId);
                    testApp.setApplicantId(applicant.getUid());
                    testApp.setCoverLetter("I am ready to work and be paid!");
                    testApplicationId = applicationsRef.push().getKey();
                    testApp.setApplicationId(testApplicationId);
                    applicationsRef.child(testApplicationId).setValue(testApp).addOnCompleteListener(appTask -> {
                        if (!appTask.isSuccessful()) fail("Failed to create application.");

                        // 5. Sign back in as employer and set status to ACCEPTED
                        mAuth.signOut();
                        mAuth.signInWithEmailAndPassword(EMPLOYER_EMAIL, EMPLOYER_PASSWORD).addOnCompleteListener(acceptSignIn -> {
                            if (!acceptSignIn.isSuccessful()) fail("Failed to sign in employer to accept.");
                            applicationsRef.child(testApplicationId).child("status").setValue(Application.ApplicationStatus.ACCEPTED)
                                    .addOnCompleteListener(acceptTask -> {
                                        if (!acceptTask.isSuccessful()) fail("Failed to set status to ACCEPTED.");

                                        // 6. Sign in as Employee to mark the job as COMPLETED
                                        mAuth.signOut();
                                        mAuth.signInWithEmailAndPassword(APPLICANT_EMAIL, APPLICANT_PASSWORD).addOnCompleteListener(completeSignIn -> {
                                            if (!completeSignIn.isSuccessful()) fail("Failed to sign in employee to complete job.");
                                            applicationsRef.child(testApplicationId).child("status").setValue(Application.ApplicationStatus.COMPLETED)
                                                    .addOnCompleteListener(completeTask -> {
                                                        if (!completeTask.isSuccessful()) fail("Failed to set status to COMPLETED.");

                                                        // 7. Final sign-in as Employer to begin the test
                                                        mAuth.signOut();
                                                        mAuth.signInWithEmailAndPassword(EMPLOYER_EMAIL, EMPLOYER_PASSWORD).addOnCompleteListener(finalSignIn -> {
                                                            if (!finalSignIn.isSuccessful()) fail("Failed to sign in employer for the final time.");
                                                            semaphore.release(); // Setup is fully complete
                                                        });
                                                    });
                                        });
                                    });
                        });
                    });
                });
            });
        });

        if (!semaphore.tryAcquire(30, TimeUnit.SECONDS)) { // Increased timeout for the multi-step process
            fail("Firebase setup for full payment workflow timed out.");
        }
    }


    @After
    public void teardown() throws InterruptedException {
        cleanupFirebaseData();
        if (mAuth != null) {
            mAuth.signOut();
        }
    }

    private void cleanupFirebaseData() throws InterruptedException {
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
            System.out.println("Warning: Firebase cleanup may have timed out.");
        }
    }


    @Test
    public void testPaymentButtonIsVisibleForCompletedApplication() {
        // Launch the activity with our test job
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), JobApplicationReviewActivity.class);
        intent.putExtra("JOB_OBJECT", testJob);
        ActivityScenario.launch(intent);

        // Use UiAutomator to wait for the UI to be ready by finding the applicant's name
        waitForViewWithText(APPLICANT_NAME);

        // 1. Expand the applicant item to see the details and buttons
        onView(withId(R.id.applicantsRecyclerView))
                .perform(RecyclerViewActions.actionOnItemAtPosition(0, click()));

        // 2. Use UiAutomator to wait for the "Completed" status text to appear
        waitForViewWithText("Completed");

        // 3. Verify the "Pay Employee" button is visible for the COMPLETED applicant
        onView(withId(R.id.payButton)).perform(scrollTo()).check(matches(isDisplayed()));
    }


    private void waitForViewWithText(String text) {
        UiDevice device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
        device.wait(Until.hasObject(By.text(text)), TIMEOUT);
    }


    // Helper to click a child view inside a RecyclerView item
    public static ViewAction clickChildViewWithId(final int id) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return null;
            }

            @Override
            public String getDescription() {
                return "Click on a child view with specified id.";
            }

            @Override
            public void perform(UiController uiController, View view) {
                View v = view.findViewById(id);
                v.performClick();
            }
        };
    }
}
