package com.manthhan.booking.services.paymentmethods;

import java.util.Set;

/**
 * Net banking payment method.
 *
 * TODO(candidate): implement this the same way CardPayment is implemented.
 *
 * Rules:
 * - {@code bankCode} must be one of KNOWN_BANKS. Reject anything else by
 *   throwing PaymentException.
 * - {@code pay(amount)} should reject amount &lt;= 0 the same way CardPayment does.
 * - On success, return a PaymentResult with success=true and a unique transactionId
 *   (any unique string is fine).
 * - {@code refund(transactionId)} should throw PaymentException for a null/empty
 *   transactionId, and otherwise return true.
 */
public class NetBankingPayment implements PaymentMethod {
    public static final Set<String> KNOWN_BANKS = Set.of("HDFC", "SBI", "ICICI", "AXIS");

    private final String bankCode;

    public NetBankingPayment(String bankCode) {
        this.bankCode = bankCode;
    }

    @Override
    public PaymentResult pay(double amount) {
        throw new UnsupportedOperationException("implement NetBankingPayment.pay");
    }

    @Override
    public boolean refund(String transactionId) {
        throw new UnsupportedOperationException("implement NetBankingPayment.refund");
    }
}
