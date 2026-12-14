package com.manthhan.booking.services;
import com.manthhan.booking.models.Event;
import com.manthhan.booking.models.EventStatus;
import com.manthhan.booking.models.Ids;
import com.manthhan.booking.models.Seat;
import com.manthhan.booking.repositories.DataStore;
import com.manthhan.booking.exceptions.ValidationException; 
import com.manthhan.booking.exceptions.NotFoundException;
import com.manthhan.booking.exceptions.InvalidStateException;

import java.util.List;

public class EventService {
    private final DataStore store;

    public EventService(DataStore store) {
        this.store = store;
    }

    public Event createEvent(String name, int totalSeats, double price) {
        Event event = new Event(name, totalSeats, price);
        store.addEvent(event);
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name cannot be null or blank");
        }
        if(price<0){
            throw new ValidationException("Price cannot be Negative..");
        }
        if(totalSeats<=0){
            throw new ValidationException("Non-positive Seats are not allowed..");
        }
        for (int i = 0; i < totalSeats; i++) {
            Seat seat = new Seat(Ids.next("seat"), event.getId(), i + 1, price);
            store.addSeat(seat);
            event.getSeatIds().add(seat.getId());
        }
        return event;
    }

    public Event publishEvent(String eventId) {
        Event event = getEvent(eventId);
        if(event.getStatus()==EventStatus.PUBLISHED)
            throw new InvalidStateException("Event Status is aready published");
        event.setStatus(EventStatus.PUBLISHED);
        return event;
    }

    public Event cancelEvent(String eventId) {
        Event event = getEvent(eventId);
        if(event.getStatus()==EventStatus.CANCELLED)
            throw new InvalidStateException("Event Status is already set to cancelled..");
        event.setStatus(EventStatus.CANCELLED);
        return event;
    }

    public Event getEvent(String eventId) {
        if(eventId==null || eventId.isBlank()){
            throw new NotFoundException("Event not found");
        }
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
