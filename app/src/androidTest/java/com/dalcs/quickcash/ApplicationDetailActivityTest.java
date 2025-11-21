package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static org.hamcrest.Matchers.not;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.ui.ApplicationDetailActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ApplicationDetailActivityTest {

    private Intent buildIntent(String status) {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                ApplicationDetailActivity.class
        );
        intent.putExtra("JOB_TITLE", "Baby sitt my kid");
        intent.putExtra("EMPLOYER_NAME", "user123");
        intent.putExtra("STATUS", status);
        return intent;
    }

    @Test
    public void markCompletedDisabled_whenStatusIsApplied() {
        try (ActivityScenario<ApplicationDetailActivity> scenario =
                     ActivityScenario.launch(buildIntent("APPLIED"))) {

            onView(withId(R.id.buttonMarkCompleted))
                    .check(matches(not(isEnabled())));
        }
    }

    @Test
    public void markCompletedEnabled_whenStatusIsAccepted() {
        try (ActivityScenario<ApplicationDetailActivity> scenario =
                     ActivityScenario.launch(buildIntent("ACCEPTED"))) {

            onView(withId(R.id.buttonMarkCompleted))
                    .check(matches(isEnabled()));
        }
    }
}
