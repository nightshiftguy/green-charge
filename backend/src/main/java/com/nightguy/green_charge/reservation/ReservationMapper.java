package com.nightguy.green_charge.reservation;

import com.nightguy.green_charge.charger.Charger;
import com.nightguy.green_charge.user.UserReservationDTO;

public final class ReservationMapper {
    private ReservationMapper() {}

    public static ReservationDTO toDto(Reservation r) {
        return new ReservationDTO(r.getPublicId(), r.getStartTime(), r.getEndTime());
    }

    static UserReservationDTO toUserDto(Reservation r) {
        Charger c = r.getCharger();
        return new UserReservationDTO(r.getPublicId(), c.getPublicId(), c.getCode(),
                c.getName(), r.getStartTime(), r.getEndTime());
    }
}
