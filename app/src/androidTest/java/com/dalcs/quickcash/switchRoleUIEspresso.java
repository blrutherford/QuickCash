package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.dalcs.quickcash.ui.EmailValidationActivity;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class switchRoleUIEspresso {
    ActivityScenario<EmailValidationActivity> activityScenario;

    @Before
    public void setup(){
        activityScenario= ActivityScenario.launch(EmailValidationActivity.class);
        activityScenario.onActivity(EmailValidationActivity::setupSubmitBtn);
    }

    @Test
    public void validEmailTest(){
        onView(withId(R.id.inputEmailText)).perform(typeText("testing@xyz.com"));
        onView(withId(R.id.regSubmitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("Incorrect E-mail")));
    }

    @Test
    public void invalidEmailTest(){
        onView(withId(R.id.inputEmailText)).perform(typeText("test45@gmail.com"));
        onView(withId(R.id.regSubmitButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("Incorrect E-mail")));
    }
}