package com.dalcs.quickcash.utilTest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.dalcs.quickcash.model.EmployerJobSummary;
import com.dalcs.quickcash.model.JobApplication;
import com.dalcs.quickcash.util.Validator;

import org.junit.Test;

public class ValidatorTest {

    // ===== General Test =====
    @Test
    public void isStringNotEmpty(){
        assertTrue(Validator.isStringNotEmpty("Some string"));
    }

    // ===== Job Title Validation Tests =====

    @Test
    public void isTitleValid_withValidTitle_returnsTrue() {
        assertTrue("A non-empty title should be valid.", Validator.isStringNotEmpty("Mow my lawn"));
    }

    @Test
    public void isTitleValid_withEmptyTitle_returnsFalse() {
        assertFalse("An empty title should be invalid.", Validator.isStringNotEmpty(""));
    }

    @Test
    public void isTitleValid_withWhitespaceTitle_returnsFalse() {
        assertFalse("A title with only whitespace should be invalid.", Validator.isStringNotEmpty("   "));
    }

    // ===== Job Description Validation Tests =====

    @Test
    public void isDescriptionValid_withValidDescription_returnsTrue() {
        assertTrue("A non-empty description should be valid.", Validator.isStringNotEmpty("Need help with my front yard."));
    }

    @Test
    public void isDescriptionValid_withEmptyDescription_returnsFalse() {
        assertFalse("An empty description should be invalid.", Validator.isStringNotEmpty(""));
    }

    // ===== Job Location Validation Tests =====

    @Test
    public void isLocationValid_withValidLocation_returnsTrue() {
        assertTrue("A non-empty location should be valid.", Validator.isStringNotEmpty("Halifax, NS"));
    }

    @Test
    public void isLocationValid_withEmptyLocation_returnsFalse() {
        assertFalse("An empty location should be invalid.", Validator.isStringNotEmpty(""));
    }

    // ===== Pay Rate Validation Tests =====

    @Test
    public void isPayRateValid_withValidInteger_returnsTrue() {
        assertTrue("A valid integer pay rate should be valid.", Validator.isPayRateValid("20"));
    }

    @Test
    public void isPayRateValid_withValidDecimal_returnsTrue() {
        assertTrue("A valid decimal pay rate should be valid.", Validator.isPayRateValid("18.50"));
    }

    @Test
    public void isPayRateValid_withZeroPayRate_returnsFalse() {
        assertFalse("A pay rate of 0 should be invalid.", Validator.isPayRateValid("0"));
    }

    @Test
    public void isPayRateValid_withNegativePayRate_returnsFalse() {
        assertFalse("A negative pay rate should be invalid.", Validator.isPayRateValid("-15.00"));
    }

    @Test
    public void isPayRateValid_withEmptyPayRate_returnsFalse() {
        assertFalse("An empty pay rate should be invalid.", Validator.isPayRateValid(""));
    }

    @Test
    public void isPayRateValid_withNonNumericPayRate_returnsFalse() {
        assertFalse("A non-numeric pay rate should be invalid.", Validator.isPayRateValid("Twenty Dollars"));
    }

    /*
    Test the login forms and potential input using the validator methods
     */
    @Test
    public void emptyEmailIsDetected() {
        assertTrue(Validator.isStringEmpty(""));
        assertTrue(Validator.isStringEmpty("   "));
        assertTrue(Validator.isStringEmpty("") || Validator.isStringEmpty("pass"));
    }

    @Test
    public void emptyPasswordIsDetected() {
        assertTrue(Validator.isStringEmpty(""));
        assertTrue(Validator.isStringEmpty("   "));
        assertTrue(Validator.isStringNotEmpty("a@b.com"));
    }

    @Test
    public void emailValidationWorks() {
        assertTrue(Validator.checkValidEmail("user@example.com"));
        assertFalse(Validator.checkValidEmail("invalid"));
        assertFalse(Validator.checkValidEmail("user@bad"));
    }

    @Test
    public void dalEmailValidationWorks() {
        assertTrue(Validator.checkDALEmail("student@dal.ca"));
        assertFalse(Validator.checkDALEmail("student@example.com"));
    }

    @Test
    public void passwordValidationWorks() {
        assertTrue(Validator.checkValidPassword("123456"));
        assertFalse(Validator.checkValidPassword("123"));
        assertTrue(Validator.checkPasswordLength("abcdef"));
        assertFalse(Validator.checkPasswordLength("abc"));
    }

    /*
    * Email Validation Test
    */
    @Test
    public void validEmail_returnsTrue() {
        assertTrue(Validator.checkValidEmail("test@example.com"));
    }

    @Test
    public void invalidEmail_returnsFalse() {
        assertFalse(Validator.checkValidEmail("not-an-email"));
    }

    @Test
    public void nullEmail_returnsFalse() {
        assertFalse(Validator.checkValidEmail(null));
    }

    @Test public void email_withPlusAlias_isValid() {
        assertTrue(Validator.checkValidEmail("first.last+note@dal.ca"));}

    @Test public void email_withSpaces_isTrimmedAndValid() {
        assertTrue(Validator.checkValidEmail("  user@outlook.com  "));}

    @Test public void emptyOrBlank_returnsFalse() {
        assertFalse(Validator.checkValidEmail(""));
        assertFalse(Validator.checkValidEmail("   "));
    }

    // ===== Application Track Management Validation Tests =====
    @Test
    public void isStringEmpty_nullOrBlank_returnsTrue() {
        assertTrue(Validator.isStringEmpty(null));
        assertTrue(Validator.isStringEmpty(""));
        assertTrue(Validator.isStringEmpty("   "));
    }

    @Test
    public void isStringEmpty_nonBlank_returnsFalse() {
        assertFalse(Validator.isStringEmpty("x"));
        assertFalse(Validator.isStringEmpty("  job  "));
    }

    @Test
    public void isPayRateValid_validNumbers_returnTrue() {
        assertTrue(Validator.isPayRateValid("10"));
        assertTrue(Validator.isPayRateValid("15.50"));
    }

    @Test
    public void isPayRateValid_invalidValues_returnFalse() {
        assertFalse(Validator.isPayRateValid(null));
        assertFalse(Validator.isPayRateValid(""));
        assertFalse(Validator.isPayRateValid("abc"));
        assertFalse(Validator.isPayRateValid("-5"));
    }

    @Test
    public void isEmployeeApplicationConstructor_setsFieldsCorrectly() {
        JobApplication app = new JobApplication("Baby sitt my kid", "user123", "APPLIED");
        assertEquals("Baby sitt my kid", app.getJobTitle());
        assertEquals("user123", app.getEmployerName());
        assertEquals("APPLIED", app.getStatus());
    }

    @Test
    public void isEmployerApplicationConstructor_setsFieldsCorrectly() {
        EmployerJobSummary job =
                new EmployerJobSummary("job123", "Baby sitt my kid", "Watch my kid");

        assertEquals("job123", job.getJobId());
        assertEquals("Baby sitt my kid", job.getJobTitle());
        assertEquals("Watch my kid", job.getDescription());
    }

    @Test
    public void setters_updateFields() {
        EmployerJobSummary job = new EmployerJobSummary();
        job.setJobId("id456");
        job.setJobTitle("XL");
        job.setEmployerName("user123");
        job.setApplicationCount(3);
        job.setDescription("Some description");

        assertEquals("id456", job.getJobId());
        assertEquals("XL", job.getJobTitle());
        assertEquals("user123", job.getEmployerName());
        assertEquals(3, job.getApplicationCount());
        assertEquals("Some description", job.getDescription());
    }
}
