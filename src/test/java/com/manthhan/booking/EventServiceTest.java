package com.manthhan.booking;

import com.manthhan.booking.exceptions.InvalidStateException;
import com.manthhan.booking.exceptions.NotFoundException;
import com.manthhan.booking.exceptions.ValidationException;
import com.manthhan.booking.models.Event;
import com.manthhan.booking.models.EventStatus;
import com.manthhan.booking.models.ReservationStatus;
import com.manthhan.booking.models.SeatStatus;
import com.manthhan.booking.models.Reservation;
import com.manthhan.booking.repositories.DataStore;
import com.manthhan.booking.services.EventService;
import com.manthhan.booking.services.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventServiceTest {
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
    @Tag("basic")
    @Tag("baseline")
    void testCreateEventBasic() {
        Event event = eventService.createEvent("Concert", 3, 50.0);
        assertEquals(EventStatus.DRAFT, event.getStatus());
        assertEquals(3, event.getTotalSeats());
        assertEquals(3, event.getSeatIds().size());
    }

    @Test
    @Tag("validation")
    void testCreateEventRejectsEmptyName() {
        assertThrows(ValidationException.class, () -> eventService.createEvent("", 3, 50.0));
    }

    @Test
    @Tag("validation")
    void testCreateEventRejectsNonPositiveSeats() {
        assertThrows(ValidationException.class, () -> eventService.createEvent("Concert", 0, 50.0));
    }

    @Test
    @Tag("validation")
    void testCreateEventRejectsNegativePrice() {
        assertThrows(ValidationException.class, () -> eventService.createEvent("Concert", 3, -10.0));
    }

    @Test
    @Tag("state")
    @Tag("baseline")
    void testPublishEventTransitionsDraftToPublished() {
        Event event = eventService.createEvent("Concert", 3, 50.0);
        eventService.publishEvent(event.getId());
        assertEquals(EventStatus.PUBLISHED, event.getStatus());
    }

    @Test
    @Tag("state")
    void testPublishEventRejectsNonDraft() {
        Event event = eventService.createEvent("Concert", 3, 50.0);
        eventService.publishEvent(event.getId());
        assertThrows(InvalidStateException.class, () -> eventService.publishEvent(event.getId()));
    }

    @Test
    @Tag("business")
    void testCancelEventCascadesToActiveReservations() {
        Event event = eventService.createEvent("Concert", 1, 50.0);
        eventService.publishEvent(event.getId());
        String seatId = event.getSeatIds().get(0);
        Reservation reservation = reservationService.reserveSeat(event.getId(), seatId, "user-1");

        eventService.cancelEvent(event.getId());

        assertEquals(EventStatus.CANCELLED, event.getStatus());
        Reservation stored = reservationService.getReservation(reservation.getId());
        assertNotEquals(ReservationStatus.ACTIVE, stored.getStatus());
        assertEquals(SeatStatus.AVAILABLE, store.getSeat(seatId).getStatus());
    }

    @Test
    @Tag("state")
    void testCancelEventRejectsAlreadyCancelled() {
        Event event = eventService.createEvent("Concert", 1, 50.0);
        eventService.cancelEvent(event.getId());
        assertThrows(InvalidStateException.class, () -> eventService.cancelEvent(event.getId()));
    }

    @Test
    @Tag("basic")
    void testGetEventNotFoundRaises() {
        assertThrows(NotFoundException.class, () -> eventService.getEvent("does-not-exist"));
    }

    @Test
    @Tag("basic")
    @Tag("baseline")
    void testListEventsSortedByCreatedAt() {
        Event e1 = eventService.createEvent("First", 1, 10.0);
        Event e2 = eventService.createEvent("Second", 1, 10.0);
        Event e3 = eventService.createEvent("Third", 1, 10.0);

        List<Event> events = eventService.listEvents(null);
        List<String> ids = events.stream().map(Event::getId).toList();
        assertTrue(ids.indexOf(e1.getId()) < ids.indexOf(e2.getId()));
        assertTrue(ids.indexOf(e2.getId()) < ids.indexOf(e3.getId()));
    }

    @Test
    @Tag("basic")
    @Tag("baseline")
    void testListEventsFiltersByStatus() {
        eventService.createEvent("First", 1, 10.0);
        Event e2 = eventService.createEvent("Second", 1, 10.0);
        eventService.publishEvent(e2.getId());

        List<Event> published = eventService.listEvents(EventStatus.PUBLISHED);
        assertEquals(List.of(e2.getId()), published.stream().map(Event::getId).toList());
    }
}
