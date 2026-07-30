package com.manthhan.booking.models;

public class Seat {
    private final String id;
    private final String eventId;
    private final int seatNumber;
    private final double price;
    private SeatStatus status;

    public Seat(String id, String eventId, int seatNumber, double price) {
        this.id = id;
        this.eventId = eventId;
        this.seatNumber = seatNumber;
        this.price = price;
        this.status = SeatStatus.AVAILABLE;
    }

    public String getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public double getPrice() {
        return price;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }
}
