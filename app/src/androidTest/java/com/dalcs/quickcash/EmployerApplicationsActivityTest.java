package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.ui.EmployerApplicationsActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class EmployerApplicationsActivityTest {

    private Intent buildIntent() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                EmployerApplicationsActivity.class
        );
        intent.putExtra("JOB_TITLE", "Baby sitt my kid");
        intent.putExtra("EMPLOYER_NAME", "user123");
        return intent;
    }

    @Test
    public void employerApplications_showsListAndCloseButton() {
        try (ActivityScenario<EmployerApplicationsActivity> scenario =
                     ActivityScenario.launch(buildIntent())) {

            onView(withId(R.id.recyclerEmployerApplications))
                    .check(matches(isDisplayed()));

            onView(withId(R.id.buttonCloseJob))
                    .check(matches(isDisplayed()))
                    .check(matches(isEnabled()));

            onView(withId(R.id.buttonCloseJob)).perform(click());
        }
    }
}
