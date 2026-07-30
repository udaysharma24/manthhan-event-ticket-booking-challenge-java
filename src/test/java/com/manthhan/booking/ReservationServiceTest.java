package com.manthhan.booking;

import com.manthhan.booking.exceptions.InvalidStateException;
import com.manthhan.booking.exceptions.NotFoundException;
import com.manthhan.booking.models.Event;
import com.manthhan.booking.models.Reservation;
import com.manthhan.booking.models.ReservationStatus;
import com.manthhan.booking.models.SeatStatus;
import com.manthhan.booking.repositories.DataStore;
import com.manthhan.booking.services.BookingService;
import com.manthhan.booking.services.EventService;
import com.manthhan.booking.services.PaymentService;
import com.manthhan.booking.services.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {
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
    void testReserveSeatBasic() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");
        assertEquals(ReservationStatus.ACTIVE, reservation.getStatus());
        assertEquals(SeatStatus.RESERVED, store.getSeat(seatId).getStatus());
    }

    @Test
    @Tag("basic")
    void testReserveSeatNotFoundRaises() {
        assertThrows(NotFoundException.class,
                () -> reservationService.reserveSeat(publishedEvent.getId(), "no-such-seat", "user-1"));
    }

    @Test
    @Tag("business")
    void testReserveAlreadyReservedSeatRaises() {
        String seatId = publishedEvent.getSeatIds().get(0);
        reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");
        assertThrows(InvalidStateException.class,
                () -> reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-2"));
    }

    @Test
    @Tag("business")
    void testReserveBookedSeatRaises() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");
        bookingService.createBooking(reservation.getId(), "user-1");
        assertThrows(InvalidStateException.class,
                () -> reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-2"));
    }

    @Test
    @Tag("business")
    void testReserveSeatOnUnpublishedEventRaises() {
        Event draft = eventService.createEvent("Draft Event", 1, 20.0);
        String seatId = draft.getSeatIds().get(0);
        assertThrows(InvalidStateException.class,
                () -> reservationService.reserveSeat(draft.getId(), seatId, "user-1"));
    }

    @Test
    @Tag("state")
    void testCancelReservationReleasesSeat() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");
        reservationService.cancelReservation(reservation.getId());

        assertEquals(SeatStatus.AVAILABLE, store.getSeat(seatId).getStatus());
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }

    @Test
    @Tag("state")
    void testCancelAlreadyCancelledReservationRaises() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");
        reservationService.cancelReservation(reservation.getId());
        assertThrows(InvalidStateException.class,
                () -> reservationService.cancelReservation(reservation.getId()));
    }

    @Test
    @Tag("state")
    void testExpireReservationsReleasesSeat() throws InterruptedException {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1", 10L);
        Thread.sleep(50);
        List<Reservation> expired = reservationService.expireReservations();

        assertTrue(expired.stream().anyMatch(r -> r.getId().equals(reservation.getId())));
        assertEquals(ReservationStatus.EXPIRED, reservation.getStatus());
        assertEquals(SeatStatus.AVAILABLE, store.getSeat(seatId).getStatus());
    }

    @Test
    @Tag("basic")
    @Tag("baseline")
    void testExpireReservationsOnlyTouchesExpired() {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1", 300_000L);
        List<Reservation> expired = reservationService.expireReservations();
        assertTrue(expired.isEmpty());
        assertEquals(ReservationStatus.ACTIVE, reservation.getStatus());
    }

    @Test
    @Tag("basic")
    void testGetReservationNotFoundRaises() {
        assertThrows(NotFoundException.class, () -> reservationService.getReservation("no-such-reservation"));
    }
}
