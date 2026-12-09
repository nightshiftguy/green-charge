package com.nightguy.green_charge.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;


@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler({ChargerNotFoundException.class,
            ReservationNotFoundException.class})
    public ResponseEntity<Map<String, String>> notFound(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(SlotTakenException.class)
    public ResponseEntity<Map<String, String>> conflict(SlotTakenException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Booking date is already taken"));
    }

    @ExceptionHandler(InvalidReservationException.class)
    public ResponseEntity<Map<String, String>> badRequest(InvalidReservationException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(ReservationStartMustBeOnHourException.class)
    public ResponseEntity<Map<String, String>> badRequest(ReservationStartMustBeOnHourException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }
}
