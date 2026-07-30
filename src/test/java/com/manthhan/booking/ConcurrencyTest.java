package com.manthhan.booking;

import com.manthhan.booking.exceptions.InvalidStateException;
import com.manthhan.booking.models.Event;
import com.manthhan.booking.models.Reservation;
import com.manthhan.booking.models.ReservationStatus;
import com.manthhan.booking.repositories.DataStore;
import com.manthhan.booking.services.BookingService;
import com.manthhan.booking.services.EventService;
import com.manthhan.booking.services.PaymentService;
import com.manthhan.booking.services.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConcurrencyTest {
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
    @Tag("concurrency")
    void testConcurrentReservationOnlyOneWins() throws Exception {
        String seatId = publishedEvent.getSeatIds().get(0);

        List<Callable<Reservation>> tasks = IntStream.range(0, 20)
                .mapToObj(i -> (Callable<Reservation>) () -> {
                    try {
                        return reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-" + i);
                    } catch (InvalidStateException e) {
                        return null;
                    }
                })
                .collect(Collectors.toList());

        ExecutorService pool = Executors.newFixedThreadPool(20);
        List<Future<Reservation>> futures = pool.invokeAll(tasks);
        pool.shutdown();

        long successes = 0;
        for (Future<Reservation> f : futures) {
            if (f.get() != null) {
                successes++;
            }
        }
        assertEquals(1, successes);

        long activeCount = store.reservations.values().stream()
                .filter(r -> r.getSeatId().equals(seatId) && r.getStatus() == ReservationStatus.ACTIVE)
                .count();
        assertEquals(1, activeCount);
    }

    @Test
    @Tag("concurrency")
    void testConcurrentBookingSameReservationOnlyOneWins() throws Exception {
        String seatId = publishedEvent.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(publishedEvent.getId(), seatId, "user-1");

        List<Callable<Object>> tasks = IntStream.range(0, 20)
                .<Callable<Object>>mapToObj(i -> () -> {
                    try {
                        return bookingService.createBooking(reservation.getId(), "user-1");
                    } catch (InvalidStateException e) {
                        return null;
                    }
                })
                .collect(Collectors.toList());

        ExecutorService pool = Executors.newFixedThreadPool(20);
        List<Future<Object>> futures = pool.invokeAll(tasks);
        pool.shutdown();

        long successes = 0;
        for (Future<Object> f : futures) {
            if (f.get() != null) {
                successes++;
            }
        }
        assertEquals(1, successes);
    }
}
