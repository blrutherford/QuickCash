package com.dalcs.quickcash.util;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;

import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;
import com.paypal.android.sdk.payments.PaymentActivity;

import java.math.BigDecimal;

public class PayPalCRUD {
    //Paypal object
    private final PayPalConfiguration payPalConfiguration;
    public static final String CURRENCY = "CAD";
    private final Activity activity;
    private static final int PAYPAL_REQUEST_CODE = 123;
    private static final String TAG = "PayPalCRUD";


    public PayPalCRUD(Activity activity){
        this.activity = activity;
        //Set the paypal mode to be sandbox and pass the client key
        payPalConfiguration = new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId("AbYQMu70wB_knna3bTc-4Rtir0QzHSDpc2fsvpVtHOjXlKv8ZWZnWUIQLQ17k-LYFleXEN_pV3j5qTzO");
    }

    public void processPayment(final String amount, final String paymentDescription){
        try {
            final PayPalPayment payPalPayment = new PayPalPayment(new BigDecimal(amount),
                    CURRENCY,
                    paymentDescription,
                    PayPalPayment.PAYMENT_INTENT_SALE
            );

            final Intent intent = new Intent(activity, PaymentActivity.class);
            intent.putExtra(PaymentActivity.EXTRA_PAYMENT, payPalPayment);
            intent.putExtra(PaymentActivity.EXTRA_RESULT_CONFIRMATION, payPalConfiguration);
            activity.startActivityForResult(intent, PAYPAL_REQUEST_CODE);
        } catch (NumberFormatException e) {
            Messenger.createSnackBar("Invalid Payment amount", activity);
        }
    }

    //Handle Double Input type for safety
    public void processPayment(final double amount, final String paymentDescription) {
        processPayment(Double.toString(amount), paymentDescription);
    }
}
