package com.cinetix.exception;

public class SeatUnavailableException extends AppException {
    public SeatUnavailableException(String seatCode) {
        super("Kursi " + seatCode + " sudah dipesan.", "SEAT_UNAVAILABLE");
    }
}
