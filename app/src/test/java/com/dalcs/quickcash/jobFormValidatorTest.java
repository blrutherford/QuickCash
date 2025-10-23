package com.dalcs.quickcash;

import com.dalcs.quickcash.util.JobFormValidator; // This class does not exist yet
import org.junit.Test;
import static org.junit.Assert.*;

public class JobFormValidatorTest {

    // ===== Job Title Validation Tests =====

    @Test
    public void isTitleValid_withValidTitle_returnsTrue() {
        assertTrue("A non-empty title should be valid.", JobFormValidator.isTitleValid("Mow my lawn"));
    }

    @Test
    public void isTitleValid_withEmptyTitle_returnsFalse() {
        assertFalse("An empty title should be invalid.", JobFormValidator.isTitleValid(""));
    }

    @Test
    public void isTitleValid_withWhitespaceTitle_returnsFalse() {
        assertFalse("A title with only whitespace should be invalid.", JobFormValidator.isTitleValid("   "));
    }

    // ===== Job Description Validation Tests =====

    @Test
    public void isDescriptionValid_withValidDescription_returnsTrue() {
        assertTrue("A non-empty description should be valid.", JobFormValidator.isDescriptionValid("Need help with my front yard."));
    }

    @Test
    public void isDescriptionValid_withEmptyDescription_returnsFalse() {
        assertFalse("An empty description should be invalid.", JobFormValidator.isDescriptionValid(""));
    }

    // ===== Job Location Validation Tests =====

    @Test
    public void isLocationValid_withValidLocation_returnsTrue() {
        assertTrue("A non-empty location should be valid.", JobFormValidator.isLocationValid("Halifax, NS"));
    }

    @Test
    public void isLocationValid_withEmptyLocation_returnsFalse() {
        assertFalse("An empty location should be invalid.", JobFormValidator.isLocationValid(""));
    }

    // ===== Pay Rate Validation Tests =====

    @Test
    public void isPayRateValid_withValidInteger_returnsTrue() {
        assertTrue("A valid integer pay rate should be valid.", JobFormValidator.isPayRateValid("20"));
    }

    @Test
    public void isPayRateValid_withValidDecimal_returnsTrue() {
        assertTrue("A valid decimal pay rate should be valid.", JobFormValidator.isPayRateValid("18.50"));
    }

    @Test
    public void isPayRateValid_withZeroPayRate_returnsFalse() {
        assertFalse("A pay rate of 0 should be invalid.", JobFormValidator.isPayRateValid("0"));
    }

    @Test
    public void isPayRateValid_withNegativePayRate_returnsFalse() {
        assertFalse("A negative pay rate should be invalid.", JobFormValidator.isPayRateValid("-15.00"));
    }

    @Test
    public void isPayRateValid_withEmptyPayRate_returnsFalse() {
        assertFalse("An empty pay rate should be invalid.", JobFormValidator.isPayRateValid(""));
    }

    @Test
    public void isPayRateValid_withNonNumericPayRate_returnsFalse() {
        assertFalse("A non-numeric pay rate should be invalid.", JobFormValidator.isPayRateValid("Twenty Dollars"));
    }

    // ===== Job Category Validation Tests =====

    @Test
    public void isCategoryValid_withValidCategory_returnsTrue() {
        assertTrue("A selected category should be valid.", JobFormValidator.isCategoryValid("Landscaping"));
    }

    @Test
    public void isCategoryValid_withNullCategory_returnsFalse() {
        assertFalse("A null category should be invalid.", JobFormValidator.isCategoryValid(null));
    }

    @Test
    public void isCategoryValid_withPromptCategory_returnsFalse() {
        // This test assumes you have a prompt like "Select a category" in your Spinner
        assertFalse("A default prompt category should be invalid.", JobFormValidator.isCategoryValid("Select a category"));
    }
}
