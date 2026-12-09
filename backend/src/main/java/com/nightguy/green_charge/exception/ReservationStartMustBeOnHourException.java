package com.nightguy.green_charge.exception;

public class ReservationStartMustBeOnHourException extends RuntimeException {
    public ReservationStartMustBeOnHourException() {
        super("Reservation must start on a full hour");
    }
}
