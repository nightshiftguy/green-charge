package com.nightguy.green_charge.user;

import com.nightguy.green_charge.charger.Charger;
import com.nightguy.green_charge.reservation.Reservation;
import com.nightguy.green_charge.reservation.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/user/reservations")
@RequiredArgsConstructor
public class UserReservationController {

    private final ReservationService reservationService;

    @GetMapping
    public UserReservationsDTO mine(Principal principal) {
        return new UserReservationsDTO(reservationService.getForUser(principal.getName()));
    }

    @DeleteMapping("/{publicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable UUID publicId, Principal principal) {
        reservationService.cancel(publicId, principal.getName());
    }
}
