package com.nightguy.green_charge.charger;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ChargerRepository extends JpaRepository<Charger, Long> {
    Optional<Charger> findByPublicId(UUID publicId);
}
