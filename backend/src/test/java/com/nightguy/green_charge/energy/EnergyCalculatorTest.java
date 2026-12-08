package com.nightguy.green_charge.energy;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnergyCalculatorTest {
    private static final ZoneId TIME_ZONE = ZoneId.of("Europe/Warsaw");
    private static final LocalDate SAMPLE_DATE = LocalDate.of(2026, 1, 1);
    private static final ZonedDateTime FROM_TODAY = SAMPLE_DATE.atStartOfDay(TIME_ZONE);
    private static final ZonedDateTime TO_TOMORROW = SAMPLE_DATE.plusDays(1).atStartOfDay(TIME_ZONE);
    private final EnergyCalculator calculator = new EnergyCalculator();

    @Test
    void trimIntervalsToRange_KeepsOnlyIntervalsInsideTheRange() {
        Interval startsAtFrom = interval(SAMPLE_DATE, 0, fuel("wind", 10));
        Interval endsAtTo = interval(SAMPLE_DATE, 23, fuel("wind", 20));
        // Intervals starting at "from" or ending at "to" are included.
        assertEquals(List.of(startsAtFrom, endsAtTo),
                calculator.trimIntervalsToRange(List.of(startsAtFrom, endsAtTo), FROM_TODAY, TO_TOMORROW));
    }

    @Test
    void trimIntervalsDont_KeepsIntervalsOutsideTheRange() {
        Interval before = interval(SAMPLE_DATE.minusDays(1), 23, fuel("wind", 5));
        Interval after = interval(SAMPLE_DATE.plusDays(1), 0, fuel("wind", 5));

        // Intervals starting at "from" or ending at "to" are included.
        assertEquals(List.of(),
                calculator.trimIntervalsToRange(List.of(before, after), FROM_TODAY, TO_TOMORROW));
    }

    @Test
    void trimIntervalsToRange_RejectsReversedRange() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.trimIntervalsToRange(List.of(), FROM_TODAY, FROM_TODAY.minusDays(1)));
    }

    @Test
    void getCleanEnergyPercent_SumsCleanSources() {
        List<FuelPercent> mix = List.of(
                fuel("biomass", 10),
                fuel("nuclear", 20),
                fuel("hydro", 5),
                fuel("wind", 15),
                fuel("solar", 20),
                fuel("gas", 30));

        // The clean fuels total 70%; gas is excluded.
        assertEquals(70, calculator.getCleanEnergyPercent(mix), 0.001);
    }

    @Test
    void getCleanEnergyPercent_ReturnsZeroForAnEmptyMix() {
        assertEquals(0, calculator.getCleanEnergyPercent(List.of()), 0.001);
    }

    @Test
    void average_CombinesPercentages_ForEachFuel() {
        Interval firstHour = interval(SAMPLE_DATE, 0,
                fuel("biomass", 10),
                fuel("wind", 30)
        );
        Interval secondHour = interval(SAMPLE_DATE, 1,
                fuel("biomass", 20),
                fuel("wind", 10)
        );

        Interval expected = new Interval(firstHour.from(), secondHour.to(),
                List.of(
                        fuel("biomass", 15),
                        fuel("wind", 20)
                ));

        // biomass: (10 + 20) / 2 = 15; wind: (30 + 10) / 2 = 20.
        assertEquals(expected, calculator.average(List.of(firstHour, secondHour)));
    }

    private static Interval interval(LocalDate day, int hour, FuelPercent... generationMix) {
        ZonedDateTime start = day.atStartOfDay(TIME_ZONE).plusHours(hour);
        return new Interval(start, start.plusHours(1), List.of(generationMix));
    }

    private static FuelPercent fuel(String source, double percent) {
        return new FuelPercent(source, percent);
    }
}
