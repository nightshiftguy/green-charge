package com.nightguy.green_charge.exception;

public class InvalidReservationException extends Throwable {
    public InvalidReservationException(String s) {
        super("Invalid reservation: "+s);
    }
}
