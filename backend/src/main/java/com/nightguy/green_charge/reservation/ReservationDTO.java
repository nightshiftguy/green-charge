package com.nightguy.green_charge.reservation;

import java.time.Instant;
import java.util.UUID;

public record ReservationDTO(UUID publicId, Instant startDate, Instant endDate) {}
