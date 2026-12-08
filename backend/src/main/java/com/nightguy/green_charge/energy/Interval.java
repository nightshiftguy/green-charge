package com.nightguy.green_charge.energy;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
public record Interval(ZonedDateTime from, ZonedDateTime to, List<FuelPercent> generationmix) {
    private static final ZoneId TIME_ZONE = ZoneId.of("Europe/Warsaw");

    public Interval {
        from = from.withZoneSameInstant(TIME_ZONE);
        to = to.withZoneSameInstant(TIME_ZONE);
    }
}
