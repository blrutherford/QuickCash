package com.dalcs.quickcash.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.robolectric.Shadows.shadowOf;

import android.content.Intent;
import android.widget.TextView;

import com.dalcs.quickcash.R;
import com.dalcs.quickcash.util.Job;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowActivity;

import java.util.Date;

@RunWith(RobolectricTestRunner.class)
public class JobApplicationReviewActivityTest {

    private JobApplicationReviewActivity activity;
    private Job mockJob;

    @Before
    public void setUp() {
        // Create a mock Job object to pass to the activity
        mockJob = new Job();
        mockJob.setTitle("Android Developer");
        mockJob.setPayRate("50.00");
        mockJob.setCategory("Tech"); // Assuming setCategory exists
        mockJob.setDescription("Develop amazing Android apps.");
        mockJob.setEmployerId("employer123");
        mockJob.setJobId("job456");
        mockJob.setLocation("Remote");
        mockJob.setTimestamp(new Date());

        // Create an intent with the mock Job object
        Intent intent = new Intent();
        intent.putExtra("JOB_OBJECT", mockJob);

        // Build the activity with the intent
        ActivityController<JobApplicationReviewActivity> controller = Robolectric.buildActivity(JobApplicationReviewActivity.class, intent);
        activity = controller.create().start().resume().get();
    }

    @Test
    public void activityShouldNotBeNull() {
        assertNotNull("Activity should not be null", activity);
    }

    @Test
    public void jobDetailsShouldBePopulatedCorrectly() {
        TextView title = activity.findViewById(R.id.jobDetailsTitle);
        TextView payRate = activity.findViewById(R.id.jobDetailsPayRate);
        TextView type = activity.findViewById(R.id.jobDetailsType);
        TextView description = activity.findViewById(R.id.jobDetailsDescription);

        assertEquals("Title does not match", "Android Developer", title.getText().toString());
        assertEquals("Pay rate does not match", "$50.00 / hour", payRate.getText().toString());
        assertEquals("Job type does not match", "Tech", type.getText().toString());
        assertEquals("Description does not match", "Develop amazing Android apps.", description.getText().toString());
    }

    @Test
    public void activityShouldFinishWhenJobObjectIsNull() {
        // Create a new activity without passing the JOB_OBJECT extra
        ActivityController<JobApplicationReviewActivity> controller = Robolectric.buildActivity(JobApplicationReviewActivity.class);
        JobApplicationReviewActivity nullJobActivity = controller.create().get();

        ShadowActivity shadowActivity = shadowOf(nullJobActivity);
        Assert.assertEquals("Activity should finish if no job object is provided", true, shadowActivity.isFinishing());
    }
}
