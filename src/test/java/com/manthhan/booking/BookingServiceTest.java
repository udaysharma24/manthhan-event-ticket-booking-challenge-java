package com.manthhan.booking;

import com.manthhan.booking.exceptions.InvalidStateException;
import com.manthhan.booking.exceptions.NotFoundException;
import com.manthhan.booking.exceptions.PaymentException;
import com.manthhan.booking.exceptions.ValidationException;
import com.manthhan.booking.models.Booking;
import com.manthhan.booking.models.BookingStatus;
import com.manthhan.booking.models.Event;
import com.manthhan.booking.models.Reservation;
import com.manthhan.booking.models.SeatStatus;
import com.manthhan.booking.repositories.DataStore;
import com.manthhan.booking.services.BookingService;
import com.manthhan.booking.services.EventService;
import com.manthhan.booking.services.PaymentService;
import com.manthhan.booking.services.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {
    private DataStore store;
    private EventService eventService;
    private ReservationService reservationService;
    private PaymentService paymentService;
    private BookingService bookingService;
    private Event publishedEvent;

    @BeforeEach
    void setUp() {
        store = new DataStore();
        eventService = new EventService(store);
        reservationService = new ReservationService(store, eventService);
        paymentService = new PaymentService(store);
        bookingService = new BookingService(store, paymentService);
        publishedEvent = eventService.createEvent("Concert", 5, 100.0);
        eventService.publishEvent(publishedEvent.getId());
    }

    @Test
    @Tag("basic")
    @Tag("baseline")
    void testCreateBookingBasic() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");
        Booking booking = bookingService.createBooking(reservation.getId(), "user-1");
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(publishedEvent.getPrice(), booking.getAmount());
    }

    @Test
    @Tag("state")
    @Tag("baseline")
    void testCreateBookingMovesSeatToBooked() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");
        bookingService.createBooking(reservation.getId(), "user-1");
        assertEquals(SeatStatus.BOOKED, store.getSeat(seatId).getStatus());
    }

    @Test
    @Tag("business")
    void testCreateBookingFromExpiredReservationRaises() throws InterruptedException {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1", 10L);
        Thread.sleep(50);
        reservationService.expireReservations();

        assertThrows(InvalidStateException.class,
                () -> bookingService.createBooking(reservation.getId(), "user-1"));
    }

    @Test
    @Tag("business")
    void testCreateBookingFromCancelledReservationRaises() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");
        reservationService.cancelReservation(reservation.getId());

        assertThrows(InvalidStateException.class,
                () -> bookingService.createBooking(reservation.getId(), "user-1"));
    }

    @Test
    @Tag("business")
    void testCreateBookingWrongUserRaises() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");

        assertThrows(ValidationException.class,
                () -> bookingService.createBooking(reservation.getId(), "someone-else"));
    }

    @Test
    @Tag("business")
    void testCreateBookingRollsBackOnPaymentFailure() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");

        PaymentService failingPaymentService = new PaymentService(store) {
            @Override
            public boolean processPayment(String bookingId, double amount) {
                throw new PaymentException("card declined");
            }
        };
        BookingService bookingServiceWithFailingPayment = new BookingService(store, failingPaymentService);

        assertThrows(PaymentException.class,
                () -> bookingServiceWithFailingPayment.createBooking(reservation.getId(), "user-1"));

        assertEquals(SeatStatus.RESERVED, store.getSeat(seatId).getStatus());
        boolean anyConfirmed = store.bookings.values().stream()
                .filter(b -> b.getReservationId().equals(reservation.getId()))
                .anyMatch(b -> b.getStatus() == BookingStatus.CONFIRMED);
        assertFalse(anyConfirmed);
    }

    @Test
    @Tag("state")
    void testCancelBookingReleasesSeat() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");
        Booking booking = bookingService.createBooking(reservation.getId(), "user-1");

        bookingService.cancelBooking(booking.getId());

        assertEquals(SeatStatus.AVAILABLE, store.getSeat(seatId).getStatus());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }

    @Test
    @Tag("state")
    void testCancelBookingTwiceRaises() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");
        Booking booking = bookingService.createBooking(reservation.getId(), "user-1");
        bookingService.cancelBooking(booking.getId());

        assertThrows(InvalidStateException.class, () -> bookingService.cancelBooking(booking.getId()));
    }

    @Test
    @Tag("basic")
    void testGetBookingNotFoundRaises() {
        assertThrows(NotFoundException.class, () -> bookingService.getBooking("no-such-booking"));
    }
}
