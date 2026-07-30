package com.manthhan.booking.services;

import com.manthhan.booking.models.Booking;
import com.manthhan.booking.models.BookingStatus;
import com.manthhan.booking.models.Reservation;
import com.manthhan.booking.models.Seat;
import com.manthhan.booking.models.SeatStatus;
import com.manthhan.booking.repositories.DataStore;

public class BookingService {
    private final DataStore store;
    private final PaymentService paymentService;

    public BookingService(DataStore store, PaymentService paymentService) {
        this.store = store;
        this.paymentService = paymentService;
    }

    public Booking createBooking(String reservationId, String userId) {
        Reservation reservation = store.getReservation(reservationId);
        Seat seat = store.getSeat(reservation.getSeatId());
        Booking booking = new Booking(reservation.getId(), seat.getId(), reservation.getEventId(), userId, seat.getPrice());
        store.addBooking(booking);
        seat.setStatus(SeatStatus.BOOKED);
        paymentService.processPayment(booking.getId(), booking.getAmount());
        return booking;
    }

    public Booking cancelBooking(String bookingId) {
        Booking booking = store.getBooking(bookingId);
        booking.setStatus(BookingStatus.CANCELLED);
        return booking;
    }

    public Booking getBooking(String bookingId) {
        return store.getBooking(bookingId);
    }
}
