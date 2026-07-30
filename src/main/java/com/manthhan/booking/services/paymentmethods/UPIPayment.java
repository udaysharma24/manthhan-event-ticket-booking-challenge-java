package com.manthhan.booking.services.paymentmethods;

/**
 * UPI (Unified Payments Interface) payment method.
 *
 * TODO(candidate): implement this the same way CardPayment is implemented.
 *
 * Rules:
 * - {@code vpa} must look like a UPI id: "&lt;handle&gt;@&lt;bank&gt;", e.g. "alice@oksbi".
 *   Reject anything that doesn't match this shape by throwing PaymentException.
 * - {@code pay(amount)} should reject amount &lt;= 0 the same way CardPayment does.
 * - On success, return a PaymentResult with success=true and a unique transactionId
 *   (any unique string is fine).
 * - {@code refund(transactionId)} should throw PaymentException for a null/empty
 *   transactionId, and otherwise return true.
 */
public class UPIPayment implements PaymentMethod {
    private final String vpa;

    public UPIPayment(String vpa) {
        this.vpa = vpa;
    }

    @Override
    public PaymentResult pay(double amount) {
        throw new UnsupportedOperationException("implement UPIPayment.pay");
    }

    @Override
    public boolean refund(String transactionId) {
        throw new UnsupportedOperationException("implement UPIPayment.refund");
    }
}
