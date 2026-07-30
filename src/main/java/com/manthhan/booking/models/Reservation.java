package com.manthhan.booking.models;

public class Reservation {
    private final String id;
    private final String seatId;
    private final String eventId;
    private final String userId;
    private ReservationStatus status;
    private final long createdAt;
    private final long expiresAt;

    public Reservation(String seatId, String eventId, String userId, long ttlMillis) {
        this.id = Ids.next("res");
        this.seatId = seatId;
        this.eventId = eventId;
        this.userId = userId;
        this.status = ReservationStatus.ACTIVE;
        this.createdAt = System.currentTimeMillis();
        this.expiresAt = this.createdAt + ttlMillis;
    }

    public String getId() {
        return id;
    }

    public String getSeatId() {
        return seatId;
    }

    public String getEventId() {
        return eventId;
    }

    public String getUserId() {
        return userId;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getExpiresAt() {
        return expiresAt;
    }
}
