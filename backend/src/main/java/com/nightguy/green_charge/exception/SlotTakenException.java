package com.nightguy.green_charge.exception;

public class SlotTakenException extends RuntimeException {
    public SlotTakenException(){
        super("This time slot for reservation is already taken");
    }
}
