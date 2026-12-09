package com.nightguy.green_charge.reservation;

import com.nightguy.green_charge.charger.Charger;
import com.nightguy.green_charge.charger.ChargerRepository;
import com.nightguy.green_charge.exception.ChargerNotFoundException;
import com.nightguy.green_charge.exception.InvalidReservationException;
import com.nightguy.green_charge.exception.ReservationNotFoundException;
import com.nightguy.green_charge.exception.ReservationStartMustBeOnHourException;
import com.nightguy.green_charge.exception.SlotTakenException;
import com.nightguy.green_charge.user.User;
import com.nightguy.green_charge.user.UserRepository;
import com.nightguy.green_charge.user.UserReservationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private static final int MIN_HOURS = 1;
    private static final int MAX_HOURS = 6;

    private final ReservationRepository reservationRepository;
    private final ChargerRepository chargerRepository;
    private final UserRepository userRepository;

    public ReservationDTO reserve(UUID chargerPublicId, ReservationRequest request, String username) throws InvalidReservationException {
        Instant start = request.startDate();
        Instant end = request.endDate();
        validate(start, end);

        Charger charger = chargerRepository.findByPublicId(chargerPublicId)
                .orElseThrow(ChargerNotFoundException::new);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User not found: " + username));

        Reservation reservation = new Reservation();
        reservation.setCharger(charger);
        reservation.setUser(user);
        reservation.setStartTime(start);
        reservation.setEndTime(end);

        try {
            Reservation saved = reservationRepository.saveAndFlush(reservation);
            return ReservationMapper.toDto(saved);
        } catch (DataIntegrityViolationException e) {
            throw new SlotTakenException();
        }
    }

    @Transactional(readOnly = true)
    public List<UserReservationDTO> getForUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User not found: " + username));
        return reservationRepository
                .findByUserIdAndStatusAndEndTimeAfterOrderByStartTime(
                        user.getId(), ReservationStatus.ACTIVE, Instant.now())
                .stream().map(ReservationMapper::toUserDto).toList();
    }

    @Transactional
    public void cancel(UUID publicId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User not found: " + username));
        Reservation reservation = reservationRepository
                .findByPublicIdAndUserIdAndStatus(publicId, user.getId(), ReservationStatus.ACTIVE)
                .orElseThrow(() -> new ReservationNotFoundException(publicId));
        reservation.setStatus(ReservationStatus.CANCELLED);
    }

    private void validate(Instant start, Instant end) throws InvalidReservationException {
        if (!start.isBefore(end)) {
            throw new InvalidReservationException("End must be after start");
        }
        if (start.isBefore(Instant.now())) {
            throw new InvalidReservationException("Reservation can't start in past");
        }
        if (!start.equals(start.truncatedTo(ChronoUnit.HOURS))) {
            throw new ReservationStartMustBeOnHourException();
        }
        Duration duration = Duration.between(start, end);
        boolean wholeHours = duration.toMinutes() % 60 == 0 && duration.toSeconds() % 60 == 0
                && duration.getNano() == 0;
        long hours = duration.toHours();
        if (!wholeHours || hours < MIN_HOURS || hours > MAX_HOURS) {
            throw new InvalidReservationException("Reservation must have duration of 1 to 6 full hours");
        }
    }
}
