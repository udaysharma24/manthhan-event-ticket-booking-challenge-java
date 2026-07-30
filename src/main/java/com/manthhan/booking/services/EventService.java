package com.manthhan.booking.services;

import com.manthhan.booking.models.Event;
import com.manthhan.booking.models.EventStatus;
import com.manthhan.booking.models.Ids;
import com.manthhan.booking.models.Seat;
import com.manthhan.booking.repositories.DataStore;

import java.util.List;

public class EventService {
    private final DataStore store;

    public EventService(DataStore store) {
        this.store = store;
    }

    public Event createEvent(String name, int totalSeats, double price) {
        Event event = new Event(name, totalSeats, price);
        store.addEvent(event);
        for (int i = 0; i < totalSeats; i++) {
            Seat seat = new Seat(Ids.next("seat"), event.getId(), i + 1, price);
            store.addSeat(seat);
            event.getSeatIds().add(seat.getId());
        }
        return event;
    }

    public Event publishEvent(String eventId) {
        Event event = getEvent(eventId);
        event.setStatus(EventStatus.PUBLISHED);
        return event;
    }

    public Event cancelEvent(String eventId) {
        Event event = getEvent(eventId);
        event.setStatus(EventStatus.CANCELLED);
        return event;
    }

    public Event getEvent(String eventId) {
        return store.getEvent(eventId);
    }

    public List<Event> listEvents(EventStatus status) {
        List<Event> events = new java.util.ArrayList<>(store.events.values());
        if (status != null) {
            events.removeIf(e -> e.getStatus() != status);
        }
        return events;
    }
}
