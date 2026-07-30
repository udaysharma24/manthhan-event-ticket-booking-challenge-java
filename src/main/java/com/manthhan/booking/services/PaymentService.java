package com.manthhan.booking.services;

import com.manthhan.booking.models.Booking;
import com.manthhan.booking.models.BookingStatus;
import com.manthhan.booking.repositories.DataStore;
import com.manthhan.booking.services.paymentmethods.PaymentMethod;
import com.manthhan.booking.services.paymentmethods.PaymentResult;

public class PaymentService {
    private final DataStore store;

    public PaymentService(DataStore store) {
        this.store = store;
    }

    public boolean processPayment(String bookingId, double amount) {
        return processPayment(bookingId, amount, null);
    }

    public boolean processPayment(String bookingId, double amount, PaymentMethod method) {
        Booking booking = store.getBooking(bookingId);
        if (method != null) {
            PaymentResult result = method.pay(amount);
            if (!result.success()) {
                throw new com.manthhan.booking.exceptions.PaymentException(result.message());
            }
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        return true;
    }

    public boolean refund(String bookingId) {
        Booking booking = store.getBooking(bookingId);
        booking.setStatus(BookingStatus.CANCELLED);
        return true;
    }
}
