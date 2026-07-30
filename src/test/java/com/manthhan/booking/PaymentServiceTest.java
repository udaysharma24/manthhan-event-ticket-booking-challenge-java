package com.manthhan.booking;

import com.manthhan.booking.exceptions.InvalidStateException;
import com.manthhan.booking.exceptions.NotFoundException;
import com.manthhan.booking.exceptions.PaymentException;
import com.manthhan.booking.models.Booking;
import com.manthhan.booking.models.BookingStatus;
import com.manthhan.booking.repositories.DataStore;
import com.manthhan.booking.services.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {
    private DataStore store;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        store = new DataStore();
        paymentService = new PaymentService(store);
    }

    @Test
    @Tag("basic")
    @Tag("baseline")
    void testProcessPaymentConfirmsBooking() {
        Booking booking = new Booking("res-1", "seat-1", "evt-1", "user-1", 100.0);
        store.addBooking(booking);

        paymentService.processPayment(booking.getId(), 100.0);

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }

    @Test
    @Tag("validation")
    void testProcessPaymentAmountMismatchRaises() {
        Booking booking = new Booking("res-1", "seat-1", "evt-1", "user-1", 100.0);
        store.addBooking(booking);

        assertThrows(PaymentException.class, () -> paymentService.processPayment(booking.getId(), 50.0));
        assertEquals(BookingStatus.PENDING, booking.getStatus());
    }

    @Test
    @Tag("basic")
    void testProcessPaymentNotFoundRaises() {
        assertThrows(NotFoundException.class, () -> paymentService.processPayment("no-such-booking", 100.0));
    }

    @Test
    @Tag("business")
    void testRefundConfirmedBooking() {
        Booking booking = new Booking("res-1", "seat-1", "evt-1", "user-1", 100.0);
        booking.setStatus(BookingStatus.CONFIRMED);
        store.addBooking(booking);

        paymentService.refund(booking.getId());

        assertTrue(booking.isRefunded());
    }

    @Test
    @Tag("business")
    void testRefundNonConfirmedBookingRaises() {
        Booking booking = new Booking("res-1", "seat-1", "evt-1", "user-1", 100.0);
        store.addBooking(booking);

        assertThrows(InvalidStateException.class, () -> paymentService.refund(booking.getId()));
    }

    @Test
    @Tag("state")
    void testDoubleRefundRaises() {
        Booking booking = new Booking("res-1", "seat-1", "evt-1", "user-1", 100.0);
        booking.setStatus(BookingStatus.CONFIRMED);
        store.addBooking(booking);

        paymentService.refund(booking.getId());
        assertThrows(InvalidStateException.class, () -> paymentService.refund(booking.getId()));
    }
}
