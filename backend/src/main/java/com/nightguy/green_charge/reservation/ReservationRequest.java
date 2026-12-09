package com.nightguy.green_charge.reservation;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record ReservationRequest(@NotNull Instant startDate, @NotNull Instant endDate) {}
