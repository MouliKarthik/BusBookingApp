package com.busgo.api.common.exception;

import java.util.List;

public class SeatAlreadyBookedException extends RuntimeException {
    private final List<Integer> seats;

    public SeatAlreadyBookedException(String message, List<Integer> seats) {
        super(message);
        this.seats = seats;
    }

    public List<Integer> getSeats() {
        return seats;
    }
}
