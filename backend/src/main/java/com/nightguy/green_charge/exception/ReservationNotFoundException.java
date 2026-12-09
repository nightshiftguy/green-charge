package com.nightguy.green_charge.exception;

import java.util.UUID;

public class ReservationNotFoundException extends RuntimeException {
    public ReservationNotFoundException(UUID publicId) {
        super("Can't find reservation with public id: "+publicId);
    }
}
