package com.dalcs.quickcash;
import static androidx.test.espresso.Espresso.onView;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class NotifictionsUIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.dalcs.quickcash";
    private UiDevice device;
    private static final String TEST_EMAIL = "testnotifs@gmail.com";
    private static final String TEST_PASSWORD = "password";

    @Before
    public void setup() throws InterruptedException {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());

        final CountDownLatch latch = new CountDownLatch(1);
        FirebaseAuth.getInstance().signInWithEmailAndPassword(TEST_EMAIL, TEST_PASSWORD)
                .addOnCompleteListener(task -> {
                    latch.countDown();
                });
        latch.await(10, TimeUnit.SECONDS);
    }

    private void launchEmployeeActivity() {
        Context context = ApplicationProvider.getApplicationContext();
        Intent launcherIntent = new Intent();
        launcherIntent.setClassName("com.dalcs.quickcash", "com.dalcs.quickcash.ui.EmployeeActivity");
        launcherIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launcherIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
    }

    @Test
    public void notificationScreenExists() throws UiObjectNotFoundException {
        launchEmployeeActivity();

        UiObject submitBtn = device.findObject(new UiSelector().text("Notifications"));
        assertTrue("Notification button not found", submitBtn.exists());
        submitBtn.clickAndWaitForNewWindow();

        boolean labelFound = device.wait(
                Until.hasObject(By.text("Notifications")),
                5000
        );
        assertTrue("Notification label not found", labelFound);
    }

    @Test
    public void clickNotification(){
        activityRule.get

    }

    @Test
    public void method(){

    }
}
