package com.nightguy.green_charge.charger;

import com.nightguy.green_charge.exception.InvalidReservationException;
import com.nightguy.green_charge.reservation.ReservationDTO;
import com.nightguy.green_charge.reservation.ReservationRequest;
import com.nightguy.green_charge.reservation.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chargers")
@RequiredArgsConstructor
public class ChargerController {

    private final ChargerService chargerService;
    private final ReservationService reservationService;

    @GetMapping
    public List<ChargerDTO> list() {
        return chargerService.getAll();
    }

    @GetMapping("/{publicId}")
    public ChargerDetailsDTO details(@PathVariable UUID publicId, Principal principal) {
        String username = principal == null ? null : principal.getName();
        return chargerService.getDetails(publicId, username);
    }

    @PostMapping("/{publicId}/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDTO reserve(@PathVariable UUID publicId,
                                  @Valid @RequestBody ReservationRequest request,
                                  Principal principal) throws InvalidReservationException {
        return reservationService.reserve(publicId, request, principal.getName());
    }
}