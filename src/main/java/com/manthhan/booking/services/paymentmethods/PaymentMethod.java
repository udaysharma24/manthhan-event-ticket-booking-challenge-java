package com.manthhan.booking.services.paymentmethods;

public interface PaymentMethod {
    PaymentResult pay(double amount);

    boolean refund(String transactionId);
}
