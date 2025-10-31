package com.dalcs.quickcash;

import android.os.IBinder;
import android.view.WindowManager;

import androidx.test.espresso.Root;

import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

/** Matches a platform Toast window. */
public class ToastMatcher extends TypeSafeMatcher<Root> {


    @Override protected boolean matchesSafely(Root root) {
        if ((root.getWindowLayoutParams().get().type == WindowManager.LayoutParams.TYPE_TOAST)) {
            IBinder windowToken = root.getDecorView().getWindowToken();
            IBinder appToken = root.getDecorView().getApplicationWindowToken();
            return windowToken == appToken; // this window isn't contained by any other window.
        }
        return false;
    }
    @Override public void describeTo(Description description) {
        description.appendText("is toast");
    }
}
