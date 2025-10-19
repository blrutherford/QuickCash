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
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.dalcs.quickcash.ui.EmailValidationActivity;
import com.google.errorprone.annotations.DoNotMock;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */


@RunWith(AndroidJUnit4.class)
public class SwitchRoleUIEspresso {

    @BeforeClass
    public static void signInUser() throws Exception {
        final CountDownLatch latch = new CountDownLatch(1);

        FirebaseAuth.getInstance().signInWithEmailAndPassword("testrole@gmail.com", "password")
                .addOnCompleteListener(task -> {
                   latch.countDown();
                });
        latch.await(10, TimeUnit.SECONDS);
        }
    public ActivityScenario<EmailValidationActivity> activityScenario;

    @Before
    public void setup(){
        activityScenario= ActivityScenario.launch(EmailValidationActivity.class);
    }

    @Test
    public void validEmailTest(){
        onView(withId(R.id.inputEmailText)).perform(typeText("testrole@gmail.com"));
        onView(withId(R.id.emailValidationButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText("")));
    }

    @Test
    public void invalidEmailTest(){
        onView(withId(R.id.inputEmailText)).perform(typeText("test@gmail.com"));
        onView(withId(R.id.emailValidationButton)).perform(click());
        onView(withId(R.id.statusLabel)).check(matches(withText(R.string.INVALID_EMAIL)));
    }
}