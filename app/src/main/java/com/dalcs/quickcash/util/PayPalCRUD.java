package com.dalcs.quickcash.util;

import com.paypal.android.sdk.payments.PayPalConfiguration;
import com.paypal.android.sdk.payments.PayPalPayment;

import java.math.BigDecimal;

public class PayPalCRUD {
    //Paypal object
    private PayPalConfiguration payPalConfiguration;
    public final String CURRENCY = "CAD";


    public PayPalCRUD(){
        //Set the paypal mode to be sandbox and pass the client key
        payPalConfiguration = new PayPalConfiguration()
                .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
                .clientId("AbYQMu70wB_knna3bTc-4Rtir0QzHSDpc2fsvpVtHOjXlKv8ZWZnWUIQLQ17k-LYFleXEN_pV3j5qTzO");
    }

    public void processPayment(final String amount, final String paymentDescription){
        final PayPalPayment payPalPayment = new PayPalPayment(new BigDecimal(amount), CURRENCY, "", PayPalPayment.PAYMENT_INTENT_SALE);

    }

    //Handle Double Input type for safety
    public void processPayment(final double amount, final String paymentDescription) {
        processPayment(Double.toString(amount), paymentDescription);
    }

}
