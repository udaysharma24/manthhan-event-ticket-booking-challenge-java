package com.manthhan.booking;

import com.manthhan.booking.models.Event;
import com.manthhan.booking.repositories.DataStore;
import com.manthhan.booking.services.EventService;
import com.manthhan.booking.services.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PerformanceTest {
    private DataStore store;
    private EventService eventService;
    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        store = new DataStore();
        eventService = new EventService(store);
        reservationService = new ReservationService(store, eventService);
    }

    @Test
    @Tag("performance")
    void testSeatLookupIsNotLinear() {
        Event event = eventService.createEvent("Big Venue", 200_000, 25.0);
        List<String> seatIds = event.getSeatIds();

        long start = System.nanoTime();
        for (String seatId : seatIds.subList(seatIds.size() - 20_000, seatIds.size())) {
            store.getSeat(seatId);
        }
        long elapsedMillis = (System.nanoTime() - start) / 1_000_000;

        assertTrue(elapsedMillis < 300, "seat lookup took " + elapsedMillis + "ms, expected < 300ms");
    }

    @Test
    @Tag("performance")
    void testReserveAndCancelScales() {
        Event event = eventService.createEvent("Big Venue", 100_000, 25.0);
        eventService.publishEvent(event.getId());

        long start = System.nanoTime();
        for (String seatId : event.getSeatIds()) {
            var reservation = reservationService.reserveSeat(event.getId(), seatId, "user-1");
            reservationService.cancelReservation(reservation.getId());
        }
        long elapsedMillis = (System.nanoTime() - start) / 1_000_000;

        assertTrue(elapsedMillis < 2000, "reserve+cancel took " + elapsedMillis + "ms, expected < 2000ms");
    }
}
