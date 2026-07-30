package com.manthhan.booking.services.paymentmethods;

import com.manthhan.booking.exceptions.PaymentException;

import java.time.YearMonth;

public class CardPayment implements PaymentMethod {
    private final String cardNumber;
    private final int expiryMonth;
    private final int expiryYear;
    private final String cvv;

    public CardPayment(String cardNumber, int expiryMonth, int expiryYear, String cvv) {
        this.cardNumber = cardNumber;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
        this.cvv = cvv;
    }

    @Override
    public PaymentResult pay(double amount) {
        if (amount <= 0) {
            throw new PaymentException("amount must be positive");
        }
        if (!cardNumber.matches("\\d{16}")) {
            throw new PaymentException("invalid card number");
        }
        if (!cvv.matches("\\d{3}")) {
            throw new PaymentException("invalid cvv");
        }
        YearMonth expiry = YearMonth.of(expiryYear, expiryMonth);
        if (expiry.isBefore(YearMonth.now())) {
            throw new PaymentException("card is expired");
        }
        return new PaymentResult(true, "card_" + System.nanoTime());
    }

    @Override
    public boolean refund(String transactionId) {
        if (transactionId == null || transactionId.isEmpty()) {
            throw new PaymentException("invalid transaction id");
        }
        return true;
    }
}
