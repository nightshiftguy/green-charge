package com.nightguy.green_charge.charger;

import com.nightguy.green_charge.exception.ChargerNotFoundException;
import com.nightguy.green_charge.reservation.*;
import com.nightguy.green_charge.user.User;
import com.nightguy.green_charge.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChargerService {

    private final ChargerRepository chargerRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ChargerDTO> getAll() {
        return chargerRepository.findAll().stream()
                .map(c -> new ChargerDTO(c.getPublicId(), c.getCode(), c.getName(), c.getLocation()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ChargerDetailsDTO getDetails(UUID publicId, String usernameOrNull) {
        Charger charger = chargerRepository.findByPublicId(publicId)
                .orElseThrow(ChargerNotFoundException::new);

        Long userId = usernameOrNull == null ? null
                : userRepository.findByUsername(usernameOrNull).map(User::getId).orElse(null);

        List<Reservation> active = reservationRepository
                .findByChargerIdAndStatusAndEndTimeAfterOrderByStartTime(
                        charger.getId(), ReservationStatus.ACTIVE, Instant.now());

        List<ReservationDTO> all = active.stream().map(ReservationMapper::toDto).toList();
        List<ReservationDTO> mine = userId == null ? List.of()
                : active.stream()
                .filter(r -> r.getUser().getId().equals(userId))
                .map(ReservationMapper::toDto)
                .toList();

        return new ChargerDetailsDTO(charger.getPublicId(), charger.getCode(), charger.getName(),
                charger.getLocation(), new ChargerDetailsDTO.ReservedDates(mine, all));
    }
}
