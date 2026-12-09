package com.nightguy.green_charge.exception;

public class ChargerNotFoundException extends RuntimeException {
    public ChargerNotFoundException() {
        super("Cannot find charger");
    }
}
