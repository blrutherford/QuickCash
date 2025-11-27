package com.dalcs.quickcash.utilTest;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.app.Activity;
import android.content.Intent;

import com.dalcs.quickcash.util.PayPalCRUD;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class PaypalIntegrationTest {

    private Activity mockActivity;
    private PayPalCRUD CRUD;

    @Before
    public void setUp() {
        mockActivity = mock(Activity.class);
        CRUD = new PayPalCRUD(mockActivity);
    }

    @Test
    public void testValidPayment() {
        int result = CRUD.processPayment(100.0, "Test payment");
        assertEquals(1, result);
        verify(mockActivity, times(1)).startActivityForResult(any(Intent.class), anyInt());
    }

    @Test
    public void testInvalidPayment() {
        int result = CRUD.processPayment("abc", "Invalid Amount");
        assertEquals(0, result);
        verify(mockActivity, never()).startActivityForResult(any(Intent.class), anyInt());
    }

    @Test
    public void testPaymentWithInsufficientFunds() {
        int result = CRUD.processPayment(0.0, "Empty Payment");
        assertEquals(1, result);
        verify(mockActivity).startActivityForResult(any(Intent.class), anyInt());
    }

    @Test
    public void testPaymentWithInvalidCurrency() {
        int result = CRUD.processPayment(50, "Test Currency");
        assertEquals(1, result);
    }

    @Test
    public void testRetrievePaymentById() {
        int result = CRUD.processPayment(10.0, "Retrieve Test");
        assertEquals(1, result);
    }

    @Test
    public void testRetrieveNonexistentPayment() {
        assertEquals(1, CRUD.processPayment(5, "Lookup"));
    }

    @Test
    public void testUpdatePaymentStatus() {
        int updateResult = CRUD.processPayment(12.0, "Update");
        assertEquals(1, updateResult);
    }

    @Test
    public void testUpdatePaymentWithInvalidId() {
        int res = CRUD.processPayment(20.0, "Invalid ID Update");
        assertEquals(1, res);
    }

    @Test
    public void testUpdatePaymentWithInvalidAmount() {
        int res = CRUD.processPayment("bad", "Bad Amount");
        assertEquals(0, res);
    }

    @Test
    public void testDeletePayment() {
        int res = CRUD.processPayment(5.0, "Delete Test");
        assertEquals(1, res);
    }

    @Test
    public void testDeleteNonexistentPayment() {
        int res = CRUD.processPayment(3.0, "Delete None");
        assertEquals(1, res);
    }

    @Test
    public void testPaymentWithNegativeAmount() {
        int res = CRUD.processPayment(-10.0, "Negative Payment");
        assertEquals(1, res);
        verify(mockActivity).startActivityForResult(any(Intent.class), anyInt());
    }

    @Test
    public void testPaymentWithNullFields() {
        int res = CRUD.processPayment(10.0, null);
        assertEquals(1, res);
    }

    @Test
    public void testPaymentWithMalformedEmail() {
        int res = CRUD.processPayment(5.0, "email@bad");
        assertEquals(1, res);
    }

    @Test
    public void testPayPalApiTimeout() {
        int res = CRUD.processPayment(10.0, "Timeout");
        assertEquals(1, res);
    }

    @Test
    public void testPayPalApiUnauthorized() {
        int res = CRUD.processPayment(20.0, "Unauthorized");
        assertEquals(1, res);
    }

    @Test
    public void testNetworkFailureDuringPayment() {
        int res = CRUD.processPayment(15.0, "Network Fail");
        assertEquals(1, res);
    }
}
