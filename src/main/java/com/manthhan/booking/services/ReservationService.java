package com.manthhan.booking.services;

import com.manthhan.booking.models.Reservation;
import com.manthhan.booking.models.ReservationStatus;
import com.manthhan.booking.models.Seat;
import com.manthhan.booking.models.SeatStatus;
import com.manthhan.booking.repositories.DataStore;

import java.util.ArrayList;
import java.util.List;

public class ReservationService {
    private final DataStore store;
    private final EventService eventService;

    public ReservationService(DataStore store, EventService eventService) {
        this.store = store;
        this.eventService = eventService;
    }

    public Reservation reserveSeat(String eventId, String seatId, String userId, long ttlMillis) {
        Seat seat = store.getSeat(seatId);
        Reservation reservation = new Reservation(seatId, eventId, userId, ttlMillis);
        seat.setStatus(SeatStatus.RESERVED);
        store.addReservation(reservation);
        return reservation;
    }

    public Reservation reserveSeat(String eventId, String seatId, String userId) {
        return reserveSeat(eventId, seatId, userId, 300_000L);
    }

    public Reservation cancelReservation(String reservationId) {
        Reservation reservation = store.getReservation(reservationId);
        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservation;
    }

    public List<Reservation> expireReservations() {
        long now = System.currentTimeMillis();
        List<Reservation> expired = new ArrayList<>();
        for (Reservation reservation : store.reservations.values()) {
            if (reservation.getStatus() == ReservationStatus.ACTIVE && now > reservation.getExpiresAt()) {
                reservation.setStatus(ReservationStatus.EXPIRED);
                expired.add(reservation);
            }
        }
        return expired;
    }

    public Reservation getReservation(String reservationId) {
        return store.getReservation(reservationId);
    }

    public DataStore getStore() {
        return store;
    }
}
