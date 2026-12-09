package com.nightguy.green_charge.user;

import java.time.Instant;
import java.util.UUID;

public record UserReservationDTO(UUID publicId, UUID chargerPublicId,
                                 String chargerCode, String chargerName,
                                 Instant startDate, Instant endDate) {}