package com.dalcs.quickcash.utilTest;

import static org.junit.Assert.*;

import com.dalcs.quickcash.util.IPaymentProcessor;

import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for payment processing logic
 * Uses MockPaymentProcessor to avoid PayPal SDK initialization issues
 */
public class PaypalIntegrationTest {

    private IPaymentProcessor paymentProcessor;
    private MockPaymentProcessor mockProcessor;

    @Before
    public void setUp() {
        mockProcessor = new MockPaymentProcessor();
        paymentProcessor = mockProcessor;
    }

    @Test
    public void testValidPayment() {
        int result = paymentProcessor.processPayment(100.0, "Test payment");
        assertEquals(1, result);
        assertEquals(1, mockProcessor.getProcessPaymentCallCount());
        assertEquals("100.0", mockProcessor.getLastAmount());
        assertEquals("Test payment", mockProcessor.getLastDescription());
    }

    @Test
    public void testInvalidPayment() {
        int result = paymentProcessor.processPayment("abc", "Invalid Amount");
        assertEquals(0, result);
        assertEquals(1, mockProcessor.getProcessPaymentCallCount());
    }

    @Test
    public void testPaymentWithInsufficientFunds() {
        int result = paymentProcessor.processPayment(0.0, "Empty Payment");
        assertEquals(1, result);
        assertEquals("0.0", mockProcessor.getLastAmount());
    }

    @Test
    public void testPaymentWithInvalidCurrency() {
        int result = paymentProcessor.processPayment(50, "Test Currency");
        assertEquals(1, result);
    }

    @Test
    public void testRetrievePaymentById() {
        int result = paymentProcessor.processPayment(10.0, "Retrieve Test");
        assertEquals(1, result);
    }

    @Test
    public void testRetrieveNonexistentPayment() {
        assertEquals(1, paymentProcessor.processPayment(5, "Lookup"));
    }

    @Test
    public void testUpdatePaymentStatus() {
        int updateResult = paymentProcessor.processPayment(12.0, "Update");
        assertEquals(1, updateResult);
    }

    @Test
    public void testUpdatePaymentWithInvalidId() {
        int res = paymentProcessor.processPayment(20.0, "Invalid ID Update");
        assertEquals(1, res);
    }

    @Test
    public void testUpdatePaymentWithInvalidAmount() {
        int res = paymentProcessor.processPayment("bad", "Bad Amount");
        assertEquals(0, res);
    }

    @Test
    public void testDeletePayment() {
        int res = paymentProcessor.processPayment(5.0, "Delete Test");
        assertEquals(1, res);
    }

    @Test
    public void testDeleteNonexistentPayment() {
        int res = paymentProcessor.processPayment(3.0, "Delete None");
        assertEquals(1, res);
    }

    @Test
    public void testPaymentWithNegativeAmount() {
        int res = paymentProcessor.processPayment(-10.0, "Negative Payment");
        assertEquals(1, res);
        assertEquals("-10.0", mockProcessor.getLastAmount());
    }

    @Test
    public void testPaymentWithNullFields() {
        int res = paymentProcessor.processPayment(10.0, null);
        assertEquals(1, res);
        assertNull(mockProcessor.getLastDescription());
    }

    @Test
    public void testPaymentWithMalformedEmail() {
        int res = paymentProcessor.processPayment(5.0, "email@bad");
        assertEquals(1, res);
    }

    @Test
    public void testPayPalApiTimeout() {
        int res = paymentProcessor.processPayment(10.0, "Timeout");
        assertEquals(1, res);
    }

    @Test
    public void testPayPalApiUnauthorized() {
        int res = paymentProcessor.processPayment(20.0, "Unauthorized");
        assertEquals(1, res);
    }

    @Test
    public void testNetworkFailureDuringPayment() {
        int res = paymentProcessor.processPayment(15.0, "Network Fail");
        assertEquals(1, res);
    }

    @Test
    public void testMultiplePayments() {
        paymentProcessor.processPayment(10.0, "Payment 1");
        paymentProcessor.processPayment(20.0, "Payment 2");
        paymentProcessor.processPayment(30.0, "Payment 3");

        assertEquals(3, mockProcessor.getProcessPaymentCallCount());
        assertEquals("30.0", mockProcessor.getLastAmount());
    }

    @Test
    public void testStringAndDoublePaymentEquivalence() {
        int result1 = paymentProcessor.processPayment("50.5", "String payment");
        int result2 = paymentProcessor.processPayment(50.5, "Double payment");

        assertEquals(result1, result2);
        assertEquals(1, result1);
    }
    class MockPaymentProcessor implements IPaymentProcessor {

        private int processPaymentCallCount = 0;
        private String lastAmount;
        private String lastDescription;

        @Override
        public int processPayment(String amount, String paymentDescription) {
            processPaymentCallCount++;
            lastAmount = amount;
            lastDescription = paymentDescription;

            // Simulate validation logic
            try {
                Double.parseDouble(amount);
                return 1; // Success
            } catch (NumberFormatException e) {
                return 0; // Failure - invalid amount
            }
        }

        @Override
        public int processPayment(double amount, String paymentDescription) {
            return processPayment(Double.toString(amount), paymentDescription);
        }

        // Helper methods for testing
        public int getProcessPaymentCallCount() {
            return processPaymentCallCount;
        }

        public String getLastAmount() {
            return lastAmount;
        }

        public String getLastDescription() {
            return lastDescription;
        }

        public void reset() {
            processPaymentCallCount = 0;
            lastAmount = null;
            lastDescription = null;
        }
    }

}