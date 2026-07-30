package com.manthhan.booking.workers;

import com.manthhan.booking.services.ReservationService;

public class ReservationExpiryWorker {
    private final ReservationService reservationService;
    private final long intervalMillis;
    private volatile boolean stopped = false;
    private Thread thread;

    public ReservationExpiryWorker(ReservationService reservationService, long intervalMillis) {
        this.reservationService = reservationService;
        this.intervalMillis = intervalMillis;
    }

    public void start() {
        thread = new Thread(this::run);
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() throws InterruptedException {
        stopped = true;
        if (thread != null) {
            thread.join();
        }
    }

    private void run() {
        while (!stopped) {
            reservationService.expireReservations();
            try {
                Thread.sleep(intervalMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
