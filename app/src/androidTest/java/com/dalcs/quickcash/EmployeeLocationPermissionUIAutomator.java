package com.dalcs.quickcash;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.rule.ActivityTestRule;
import androidx.test.platform.app.InstrumentationRegistry;

import com.dalcs.quickcash.ui.EmployeeDashboardActivity;
import com.dalcs.quickcash.util.LocationPermissionManager;
import com.dalcs.quickcash.util.UserLocation;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import com.dalcs.quickcash.R;
import static org.junit.Assert.assertTrue;
import android.Manifest;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.core.app.ActivityScenario;

import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiSelector;

@RunWith(AndroidJUnit4.class)
public class EmployeeLocationPermissionUIAutomator {

    @Rule
    public ActivityTestRule<EmployeeDashboardActivity> rule =
            new ActivityTestRule<>(EmployeeDashboardActivity.class, true, true);

    /**
     * Test that the permission requesting dialog box appears
     * @throws Exception
     */
    @Test
    public void testPermissionDialogAppears() throws Exception {
        UiDevice device = UiDevice.getInstance(
                InstrumentationRegistry.getInstrumentation()
        );

        UiObject allow = device.findObject(
                new UiSelector().textContains("Allow")
        );

        assertTrue(
                "Permission dialog not shown!",
                allow.waitForExists(3000)
        );
    }
}
