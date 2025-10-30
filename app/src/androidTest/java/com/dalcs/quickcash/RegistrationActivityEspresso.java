package com.dalcs.quickcash;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.withDecorView;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

import android.view.View;
import android.widget.Spinner;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.dalcs.quickcash.firebase.UserCRUD;
import com.dalcs.quickcash.ui.RegistrationActivity;
import com.google.android.gms.tasks.Tasks;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class RegistrationActivityEspresso {

    @Rule
    public ActivityScenarioRule<RegistrationActivity> rule =
            new ActivityScenarioRule<>(RegistrationActivity.class);

    private View decor() {
        final View[] v = new View[1];
        rule.getScenario().onActivity(a -> v[0] = a.getWindow().getDecorView());
        return v[0];
    }

    private void selectValidRole() {
        rule.getScenario().onActivity(a -> {
            Spinner sp = a.findViewById(R.id.regRoleSpinner);
            if (sp != null && sp.getAdapter() != null && sp.getAdapter().getCount() > 1) {
                sp.setSelection(1);
            }
        });
    }

    @Test
    public void showsToast_whenLocalValidationFails() {
        onView(withId(R.id.regEmailEditText)).perform(replaceText(""));
        onView(withId(R.id.regPasswordEditText)).perform(replaceText(""));
        onView(withId(R.id.regSubmitButton)).perform(click());

        onView(withText("Email field cannot be empty."))
                .inRoot(withDecorView(not(is(decor()))))
                .check(matches(withText("Email field cannot be empty.")));
    }

    @Test
    public void showsSuccessToast_whenRegistrationSucceeds() {
        RegistrationActivity.setTestUserCRUD(new UserCRUD() {
            @Override public com.google.android.gms.tasks.Task<Void> registerUser(String e, String p, String r) {
                return Tasks.forResult(null);
            }
        });

        onView(withId(R.id.regEmailEditText)).perform(replaceText("test@example.com"));
        onView(withId(R.id.regPasswordEditText)).perform(replaceText("123456"));
        selectValidRole();
        onView(withId(R.id.regSubmitButton)).perform(click());

        onView(withText("Registration successful!"))
                .inRoot(withDecorView(not(is(decor()))))
                .check(matches(withText("Registration successful!")));
    }

    @After
    public void tearDown() {
        RegistrationActivity.setTestUserCRUD(null);
    }
}

