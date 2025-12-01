package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertFalse;

import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.ui.ApplicationActivity;
import com.dalcs.quickcash.R;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ApplicationActivityTest {

    @Rule
    public ActivityScenarioRule<ApplicationActivity> rule =
            new ActivityScenarioRule<>(
                    new Intent(
                            ApplicationProvider.getApplicationContext(),
                            ApplicationActivity.class
                    ).putExtra("jobTitle", "Test Job")
            );

    @Test // attempting to submit an empty does not crash it
    public void emptyCoverLetter_noCrash() {
        onView(withId(R.id.etCoverLetter)).check(matches(withText("")));
        onView(withId(R.id.btnSubmitApplication)).perform(click());
    }

    @Test // cover letter with text gets submitted
    public void validCoverLetter_submits() {
        onView(withId(R.id.etCoverLetter))
                .perform(typeText("Cover letter."), closeSoftKeyboard());
        onView(withId(R.id.btnSubmitApplication)).perform(click());
    }

    @Test // empty cover letter does not get submitted
    public void emptyCoverLetter_notSubmitted() {
        onView(withId(R.id.etCoverLetter)).check(matches(withText("")));
        onView(withId(R.id.btnSubmitApplication)).perform(click());

        rule.getScenario().onActivity(activity ->
                assertFalse(activity.isFinishing())
        );
    }
}
