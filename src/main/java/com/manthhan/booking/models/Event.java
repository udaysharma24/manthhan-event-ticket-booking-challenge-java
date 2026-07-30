package com.manthhan.booking.models;

import java.util.ArrayList;
import java.util.List;

public class Event {
    private final String id;
    private final String name;
    private final int totalSeats;
    private final double price;
    private EventStatus status;
    private final List<String> seatIds = new ArrayList<>();
    private final long createdAt;

    public Event(String name, int totalSeats, double price) {
        this.id = Ids.next("evt");
        this.name = name;
        this.totalSeats = totalSeats;
        this.price = price;
        this.status = EventStatus.DRAFT;
        this.createdAt = System.nanoTime();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public double getPrice() {
        return price;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }

    public List<String> getSeatIds() {
        return seatIds;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
