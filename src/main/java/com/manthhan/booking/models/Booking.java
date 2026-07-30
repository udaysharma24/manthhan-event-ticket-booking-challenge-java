package com.manthhan.booking.models;

public class Booking {
    private final String id;
    private final String reservationId;
    private final String seatId;
    private final String eventId;
    private final String userId;
    private final double amount;
    private BookingStatus status;
    private boolean refunded;
    private final long createdAt;

    public Booking(String reservationId, String seatId, String eventId, String userId, double amount) {
        this.id = Ids.next("bkg");
        this.reservationId = reservationId;
        this.seatId = seatId;
        this.eventId = eventId;
        this.userId = userId;
        this.amount = amount;
        this.status = BookingStatus.PENDING;
        this.refunded = false;
        this.createdAt = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public String getReservationId() {
        return reservationId;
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

    public double getAmount() {
        return amount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public boolean isRefunded() {
        return refunded;
    }

    public void setRefunded(boolean refunded) {
        this.refunded = refunded;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
