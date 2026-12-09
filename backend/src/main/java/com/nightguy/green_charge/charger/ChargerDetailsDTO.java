package com.nightguy.green_charge.charger;

import com.nightguy.green_charge.reservation.ReservationDTO;

import java.util.List;
import java.util.UUID;

public record  ChargerDetailsDTO(UUID publicId, String code, String name, String location,
                                 ReservedDates reservedDates) {
    public record ReservedDates(List<ReservationDTO> myReservations,
                                List<ReservationDTO> allReservations) {}
}
