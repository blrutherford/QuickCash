package com.dalcs.quickcash.utilTest;

import android.location.Location;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.dalcs.quickcash.util.GeocoderTranslation;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertNotNull;

@RunWith(AndroidJUnit4.class)
public class GeocoderTranslationTest {

    /**
     * Test that the geocoder object correctly translates to a string
     */
    @Test
    public void testGeocoderReturnsString() {

        GeocoderTranslation translator =
                new GeocoderTranslation(
                        InstrumentationRegistry.getInstrumentation().getTargetContext()
                );


        Location testLocation = new Location("test");
        testLocation.setLatitude(44.65);
        testLocation.setLongitude(-63.57);

        final String[] resultHolder = new String[1];

        translator.getCity(testLocation, city -> resultHolder[0] = city);

        //wait while geocoder runs in background
        try { Thread.sleep(800); } catch (Exception ignored) {}

        assertNotNull("Geocoder returned null!", resultHolder[0]);
    }
}
