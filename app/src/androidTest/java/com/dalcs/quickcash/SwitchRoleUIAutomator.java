package com.dalcs.quickcash;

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

import com.dalcs.quickcash.firebase.UserCRUD;
import com.google.firebase.auth.FirebaseAuth;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@RunWith(AndroidJUnit4.class)
public class SwitchRoleUIAutomator {
    private static final int LAUNCH_TIMEOUT = 5000;
    final String launcherPackage = "com.dalcs.quickcash";
    private UiDevice device;

    @Before
    public void setup() throws InterruptedException {
        device  = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());

        final CountDownLatch latch = new CountDownLatch(1);
        FirebaseAuth.getInstance().signInWithEmailAndPassword("testrole@gmail.com", "password")
                .addOnCompleteListener(task -> {
                    latch.countDown();
                });
        latch.await(10, TimeUnit.SECONDS);

        Context context = ApplicationProvider.getApplicationContext();
        Intent launcherIntent = new Intent();
        launcherIntent.setClassName("com.dalcs.quickcash", "com.dalcs.quickcash.ui.SettingActivity");
        launcherIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launcherIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);
        }

    @Test
    public void setupToEmailValidation() throws  UiObjectNotFoundException {
        UiObject submitBtn = device.findObject(new UiSelector().text("Switch Role"));
        submitBtn.clickAndWaitForNewWindow();

        device.waitForIdle(5000);
        UiObject dbLabel = device.findObject(new UiSelector().text("Email Verification"));
        assertTrue(dbLabel.exists());
    }

    @Test
    public void emailValidationWindowEmployer() throws UiObjectNotFoundException {
        UiObject submitBtn = device.findObject(new UiSelector().text("Switch Role"));
        submitBtn.clickAndWaitForNewWindow();
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("testrole@gmail.com");
        UiObject btn = device.findObject(new UiSelector().text("Submit"));
        btn.clickAndWaitForNewWindow();
        boolean dashboardVisible = device.wait(Until.hasObject(By.text("Employer Dashboard")), 10000);
        assertTrue(dashboardVisible);
    }

    @Test
    public void emailValidationWindowEmployee() throws UiObjectNotFoundException {
        UiObject submitBtn = device.findObject(new UiSelector().text("Switch Role"));
        submitBtn.clickAndWaitForNewWindow();
        UiObject emailBox = device.findObject(new UiSelector().text("Email"));
        emailBox.setText("testrole@gmail.com");
        UiObject btn = device.findObject(new UiSelector().text("Submit"));
        btn.clickAndWaitForNewWindow();
        boolean dashboardVisible = device.wait(Until.hasObject(By.text("Employee Dashboard")), 10000);
        assertTrue(dashboardVisible);
    }

}