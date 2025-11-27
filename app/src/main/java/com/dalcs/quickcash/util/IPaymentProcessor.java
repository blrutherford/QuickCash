package com.dalcs.quickcash.util;

/**
 * Interface for payment processing operations
 */
public interface IPaymentProcessor {
    /**
     * Process a payment with the given amount and description
     * @param amount Payment amount as String
     * @param paymentDescription Description of the payment
     * @return 1 for success, 0 for failure
     */
    int processPayment(String amount, String paymentDescription);

    /**
     * Process a payment with the given amount and description
     * @param amount Payment amount as double
     * @param paymentDescription Description of the payment
     * @return 1 for success, 0 for failure
     */
    int processPayment(double amount, String paymentDescription);
}