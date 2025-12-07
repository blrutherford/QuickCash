package com.dalcs.quickcash.util;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;

import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PayPalService;
import com.paypal.android.sdk.payments.PaymentActivity;

import java.math.BigDecimal;

public class PayPalCRUD implements IPaymentProcessor {
    // Paypal object
    private final PayPalConfiguration payPalConfiguration;
    public static final String CURRENCY = "CAD";
    private final Activity activity;
    private static final int PAYPAL_REQUEST_CODE = 123;
    private static final String TAG = "PayPalCRUD";


    /**
     *
     * @param activity - The activity for the user to be returned to after the payment process is complete
     *
     */
    public PayPalCRUD(Activity activity){
        this.activity = activity;
        //Set the paypal mode to be sandbox and pass the client key
        payPalConfiguration = new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId("AbYQMu70wB_knna3bTc-4Rtir0QzHSDpc2fsvpVtHOjXlKv8ZWZnWUIQLQ17k-LYFleXEN_pV3j5qTzO");
    }

    /**
     *
     * @param amount - the amount taken as a string or double for the payment
     * @param paymentDescription - Description of the payment for records
     * @param employeeEmail - The email of the employee to be paid
     *
     * @return an integer as status code 1 for success 0 for failure
     */
    @Override
    public int processPayment(final String amount, final String paymentDescription, final String employeeEmail){
        try {
            PayPalPayment payPalPayment = new PayPalPayment(new BigDecimal(amount),
                    CURRENCY,
                    paymentDescription,
                    PayPalPayment.PAYMENT_INTENT_SALE
            );
            payPalPayment.payeeEmail(employeeEmail);
            final Intent intent = new Intent(activity, PaymentActivity.class);
            intent.putExtra(PaymentActivity.EXTRA_PAYMENT, payPalPayment);
            intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, payPalConfiguration);
            activity.startActivityForResult(intent, PAYPAL_REQUEST_CODE);
            return 1;
        } catch (NumberFormatException e) {
            Messenger.createSnackBar("Invalid Payment amount", activity);
            return 0;
        }
    }

    // Handle Double Input type for safety
    @Override
    public int processPayment(final double amount, final String paymentDescription, String employeeEmail) {
        return processPayment(Double.toString(amount), paymentDescription, employeeEmail);
    }
}