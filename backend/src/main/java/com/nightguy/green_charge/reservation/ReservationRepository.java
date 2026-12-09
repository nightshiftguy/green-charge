package com.nightguy.green_charge.reservation;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @EntityGraph(attributePaths = "charger")
    List<Reservation> findByUserIdOrderByStartTimeDesc(Long userId);

    Optional<Reservation> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = "charger")
    @Query("""
            select r from Reservation r
            where r.status = 'ACTIVE'
              and r.startTime < :to
              and r.endTime > :from
            order by r.startTime
            """)
    List<Reservation> findActiveOverlapping(Instant from, Instant to);

    // active user reservations
    @EntityGraph(attributePaths = "charger")
    List<Reservation> findByUserIdAndStatusAndEndTimeAfterOrderByStartTime(
            Long userId, ReservationStatus status, Instant now);

    // all active charger reservations
    List<Reservation> findByChargerIdAndStatusAndEndTimeAfterOrderByStartTime(
            Long chargerId, ReservationStatus status, Instant now);

    Optional<Reservation> findByPublicIdAndUserIdAndStatus(
            UUID publicId, Long userId, ReservationStatus status);
}
