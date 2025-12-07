package com.dalcs.quickcash.util;

/**
 * Interface for payment processing operations
 */
public interface IPaymentProcessor {
    /**
     * Process a payment with the given amount and description
     * @param amount Payment amount as String
     * @param paymentDescription Description of the payment
     * @param employeeEmail - The email of the employee to be paid
     * @return 1 for success, 0 for failure
     */
    int processPayment(String amount, String paymentDescription, final String employeeEmail);

    int processPayment(double amount, String paymentDescription, String employeeEmail);
}