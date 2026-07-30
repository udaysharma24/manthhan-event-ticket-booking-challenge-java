package com.manthhan.booking.services.paymentmethods;

public record PaymentResult(boolean success, String transactionId, String message) {
    public PaymentResult(boolean success, String transactionId) {
        this(success, transactionId, "");
    }
}
