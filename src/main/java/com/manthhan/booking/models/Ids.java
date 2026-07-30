package com.manthhan.booking.models;

import java.util.concurrent.atomic.AtomicLong;

public final class Ids {
    private static final AtomicLong COUNTER = new AtomicLong(1);

    private Ids() {
    }

    public static String next(String prefix) {
        return prefix + "_" + COUNTER.getAndIncrement();
    }
}
