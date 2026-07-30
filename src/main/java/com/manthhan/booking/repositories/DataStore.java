package com.manthhan.booking.repositories;

import com.manthhan.booking.models.Booking;
import com.manthhan.booking.models.Event;
import com.manthhan.booking.models.Reservation;
import com.manthhan.booking.models.Seat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DataStore {
    public final Map<String, Event> events = new LinkedHashMap<>();
    public final Map<String, Seat> seats = new LinkedHashMap<>();
    public final Map<String, Reservation> reservations = new LinkedHashMap<>();
    public final Map<String, Booking> bookings = new LinkedHashMap<>();

    public void addEvent(Event event) {
        events.put(event.getId(), event);
    }

    public Event getEvent(String eventId) {
        return events.get(eventId);
    }

    public void addSeat(Seat seat) {
        seats.put(seat.getId(), seat);
    }

    public Seat getSeat(String seatId) {
        for (Seat s : seats.values()) {
            if (s.getId().equals(seatId)) {
                return s;
            }
        }
        return null;
    }

    public List<Seat> seatsForEvent(String eventId) {
        List<Seat> result = new ArrayList<>();
        for (Seat s : seats.values()) {
            if (s.getEventId().equals(eventId)) {
                result.add(s);
            }
        }
        return result;
    }

    public void addReservation(Reservation reservation) {
        reservations.put(reservation.getId(), reservation);
    }

    public Reservation getReservation(String reservationId) {
        return reservations.get(reservationId);
    }

    public List<Reservation> reservationsForSeat(String seatId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations.values()) {
            if (r.getSeatId().equals(seatId)) {
                result.add(r);
            }
        }
        return result;
    }

    public void addBooking(Booking booking) {
        bookings.put(booking.getId(), booking);
    }

    public Booking getBooking(String bookingId) {
        return bookings.get(bookingId);
    }
}
