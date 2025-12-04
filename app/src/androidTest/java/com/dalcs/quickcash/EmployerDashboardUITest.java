package com.dalcs.quickcash;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.not;

import com.dalcs.quickcash.firebase.JobCRUD;
import com.dalcs.quickcash.util.Job;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class EmployerDashboardUITest {
    private static final String email = "paypal@gmail.com";
    private static final String password = "Test1!";

    @Before
    public void setUp() throws InterruptedException {
        launchAppAndLogin();
        deleteAllJobsForTestUser();
    }

    private void launchAppAndLogin(){
        ActivityScenario.launch(com.dalcs.quickcash.ui.LoginActivity.class);
        onView(withId(R.id.etEmail)).perform(typeText(email));
        onView(withId(R.id.etPassword)).perform(typeText(password), closeSoftKeyboard());
        onView(withId(R.id.loginBtn)).perform(click());
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void deleteAllJobsForTestUser() throws InterruptedException {
        JobCRUD jobCRUD = new JobCRUD();
        String employerId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        final CountDownLatch latch = new CountDownLatch(1);

        jobCRUD.getJobsByPosterId(employerId, new JobCRUD.OnJobsLoadedListener() {
            @Override
            public void onJobsLoaded(List<Job> jobs) {
                if (jobs.isEmpty()) {
                    latch.countDown();
                } else {
                    final CountDownLatch deleteLatch = new CountDownLatch(jobs.size());
                    JobCRUD.OnJobDeletedListener deleteListener = () -> deleteLatch.countDown();
                    JobCRUD.OnErrorListener errorListener = e -> deleteLatch.countDown();

                    for (Job job : jobs) {
                        jobCRUD.deleteJob(job.getJobId(), deleteListener, errorListener);
                    }
                    try {
                        deleteLatch.await(10, TimeUnit.SECONDS);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    latch.countDown();
                }
            }
        }, new JobCRUD.OnErrorListener() {
            @Override
            public void onError(Exception e) {
                latch.countDown();
            }
        });

        latch.await(20, TimeUnit.SECONDS);
    }

    private void createJob(){
        ActivityScenario.launch(com.dalcs.quickcash.ui.JobPostingActivity.class);
        onView(withId(R.id.jobNameEditText)).perform(typeText("Test Job"));
        onView(withId(R.id.jobLocationEditText)).perform(typeText("Halifax"));
        onView(withId(R.id.payRateEditText)).perform(typeText("100"));
        onView(withId(R.id.jobDescriptionEditText)).perform(typeText("Test Description"));
        onView(withId(R.id.jobCategorySpinner)).perform(click());
        onView(withText("Other")).perform(click());
        onView(withText("Post Job")).perform(click());
    }

    private void markJobComplete() throws InterruptedException {
        JobCRUD jobCRUD = new JobCRUD();
        String employerId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        final CountDownLatch latch = new CountDownLatch(1);

        jobCRUD.getJobsByPosterId(employerId, new JobCRUD.OnJobsLoadedListener() {
            @Override
            public void onJobsLoaded(List<Job> jobs) {
                if (jobs.isEmpty()) {
                    latch.countDown();
                    return;
                }

                Job jobToComplete = jobs.get(0);
                jobToComplete.setComplete(true);

                final CountDownLatch updateLatch = new CountDownLatch(1);
                jobCRUD.updateJob(jobToComplete, new JobCRUD.OnJobUpdatedListener() {
                    @Override
                    public void onJobUpdated() {
                        updateLatch.countDown();
                    }
                }, new JobCRUD.OnErrorListener() {
                    @Override
                    public void onError(Exception e) {
                        updateLatch.countDown();
                    }
                });

                try {
                    updateLatch.await(10, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                latch.countDown();
            }
        }, new JobCRUD.OnErrorListener() {
            @Override
            public void onError(Exception e) {
                latch.countDown();
            }
        });

        latch.await(20, TimeUnit.SECONDS);
    }

    @Test
    public void testShowsMessageForEmptyJobPosting() throws InterruptedException{
        Thread.sleep(3000);
        // Run the setup again in case the test account has lingering posts
        deleteAllJobsForTestUser();
        launchAppAndLogin();
        onView(withText("No Current Job Postings.")).check(matches(isDisplayed()));
    }

    @Test
    public void showsJobFromFirebase() throws InterruptedException {
        createJob();
        Thread.sleep(3000);
        ActivityScenario.launch(com.dalcs.quickcash.ui.EmployerDashboardActivity.class);
        // So it doesn't falsely pass from the input box on post job screen
        onView(withId(R.id.postedJobsHeader)).check(matches(isDisplayed()));
        onView(withText("Test Job - $100")).check(matches(isDisplayed()));
        deleteAllJobsForTestUser();
    }

    @Test
    public void showsCompletePaymentButtonWhenComplete() throws InterruptedException {
        createJob();
        markJobComplete();
        Thread.sleep(3000);
        ActivityScenario.launch(com.dalcs.quickcash.ui.EmployerDashboardActivity.class);
        onView(withText("Complete Payment")).check(matches(isDisplayed()));
        deleteAllJobsForTestUser();
    }

    @Test
    public void showsJobInProgressButtonWhenNotComplete() throws InterruptedException {
        createJob();
        Thread.sleep(3000);
        ActivityScenario.launch(com.dalcs.quickcash.ui.EmployerDashboardActivity.class);
        onView(withText("Job in Process")).check(matches(isDisplayed()));
        deleteAllJobsForTestUser();
    }
}
