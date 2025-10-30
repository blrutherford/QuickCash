package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.not;

import android.os.SystemClock;

import androidx.test.espresso.NoMatchingRootException;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.ui.ResetPasswordActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ResetPasswordEspresso {

    @Rule
    public ActivityScenarioRule<ResetPasswordActivity> rule =
            new ActivityScenarioRule<>(ResetPasswordActivity.class);

    @Test
    public void screen_showsEmailAndSubmit() {
        onView(withId(R.id.etEmail)).check(matches(isDisplayed()));
        onView(withId(R.id.btnSubmit)).check(matches(isDisplayed()));
    }

    // Branch: !email.equals(emailAuth) && !isValid(email)
    @Test
    public void invalidEmail_setsInlineError() {
        onView(withId(R.id.etEmail)).perform(typeText("abc"), closeSoftKeyboard());
        onView(withId(R.id.btnSubmit)).perform(click());

        onView(withId(R.id.etEmail)).check(matches(hasErrorText("Enter a valid email")));
        onView(withId(R.id.btnSubmit)).check(matches(isEnabled())); // early return keeps enabled
    }
}
