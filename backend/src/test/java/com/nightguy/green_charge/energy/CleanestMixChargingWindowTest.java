package com.nightguy.green_charge.energy;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CleanestMixChargingWindowTest {
    private static final ZoneId TIME_ZONE = ZoneId.of("Europe/Warsaw");
    private static final ZonedDateTime TODAY = LocalDate.now(TIME_ZONE).atStartOfDay(TIME_ZONE);

    private static final List<Interval> HAPPY_PATH_INTERVALS = List.of(
            interval(TODAY, 20),
            interval(TODAY.plusMinutes(30), 90),
            interval(TODAY.plusHours(1), 30),
            interval(TODAY.plusMinutes(90), 40),
            interval(TODAY.plusHours(2), 50),
            interval(TODAY.plusMinutes(150), 60),
            interval(TODAY.plusHours(3), 70),
            interval(TODAY.plusMinutes(210), 80),
            interval(TODAY.plusHours(4), 95),
            interval(TODAY.plusMinutes(270), 15)
    );

    private final EnergyCalculator calculator = new EnergyCalculator();

    private static Interval interval(ZonedDateTime from, double cleanPercent) {
        return new Interval(from, from.plusMinutes(30), List.of(
                new FuelPercent("wind", cleanPercent),
                new FuelPercent("gas", 100 - cleanPercent)));
    }

    @Test
    void cleanestMixChargingWindow_SelectsTheCleanestMix() {
        BestChargingWindowResponse result =
                calculator.cleanestMixChargingWindow(HAPPY_PATH_INTERVALS, 2);

        // The aligned two-hour windows starting at 02:00 and 03:00 both average 65%.
        assertEquals(TODAY.plusHours(2), result.window().from());
        assertEquals(TODAY.plusHours(4), result.window().to());
        assertEquals(65, result.cleanEnergyPercent(), 0.001);
    }

    @Test
    void cleanestMixChargingWindow_StartsOnTheHour() {
        List<Interval> intervals = List.of(
                interval(TODAY, 10),
                interval(TODAY.plusMinutes(30), 100),
                interval(TODAY.plusHours(1), 100),
                interval(TODAY.plusMinutes(90), 100),
                interval(TODAY.plusHours(2), 10));

        BestChargingWindowResponse result = calculator.cleanestMixChargingWindow(intervals, 1);

        assertEquals(TODAY.plusHours(1), result.window().from());
        assertEquals(TODAY.plusHours(2), result.window().to());
    }

    @Test
    void cleanestMixChargingWindow_DoesNotStartBeforeToday() {
        List<Interval> intervals = List.of(
                interval(TODAY.minusMinutes(30), 100),
                interval(TODAY, 10),
                interval(TODAY.plusMinutes(30), 20),
                interval(TODAY.plusHours(1), 30),
                interval(TODAY.plusMinutes(90), 40));

        BestChargingWindowResponse result = calculator.cleanestMixChargingWindow(intervals, 2);

        assertEquals(TODAY, result.window().from());
        assertEquals(TODAY.plusHours(2), result.window().to());
        assertEquals(25, result.cleanEnergyPercent(), 0.001);
    }

    @Test
    void cleanestMixChargingWindow_DoesNotExtendIntoTheThirdDay() {
        ZonedDateTime tomorrowAt2300 = TODAY.plusDays(1).plusHours(23);
        ZonedDateTime thirdDay = TODAY.plusDays(2);
        List<Interval> intervals = List.of(
                interval(tomorrowAt2300, 20),
                interval(tomorrowAt2300.plusMinutes(30), 100),
                interval(thirdDay, 100));

        BestChargingWindowResponse result = calculator.cleanestMixChargingWindow(intervals, 1);

        assertEquals(tomorrowAt2300, result.window().from());
        assertEquals(thirdDay, result.window().to());
        assertEquals(60, result.cleanEnergyPercent(), 0.001);
    }

    @Test
    void cleanestMixChargingWindow_ReturnsTheRequestedDuration() {
        BestChargingWindowResponse result =
                calculator.cleanestMixChargingWindow(HAPPY_PATH_INTERVALS, 2);

        assertEquals(2, java.time.Duration.between(
                result.window().from(), result.window().to()).toHours());
    }

    @Test
    void cleanestMixChargingWindow_SupportsWindowsAcrossTwoDays() {
        ZonedDateTime tomorrowAt0000 = TODAY.plusDays(1);
        List<Interval> intervals = List.of(
                interval(tomorrowAt0000.minusHours(1), 80),
                interval(tomorrowAt0000.minusMinutes(30), 100));

        BestChargingWindowResponse result = calculator.cleanestMixChargingWindow(intervals, 1);

        assertEquals(tomorrowAt0000.minusHours(1), result.window().from());
        assertEquals(tomorrowAt0000, result.window().to());
        assertEquals(90, result.cleanEnergyPercent(), 0.001);
    }

    @Test
    void cleanestMixChargingWindow_RejectsWindowsWithMissingIntervals() {
        List<Interval> intervals = List.of(
                interval(TODAY, 30),
                interval(TODAY.plusMinutes(30), 40),
                interval(TODAY.plusHours(2), 100),
                interval(TODAY.plusHours(3), 100));

        BestChargingWindowResponse result = calculator.cleanestMixChargingWindow(intervals, 1);

        assertEquals(TODAY, result.window().from());
        assertEquals(TODAY.plusHours(1), result.window().to());
        assertEquals(35, result.cleanEnergyPercent(), 0.001);
    }

    @Test
    void cleanestMixChargingWindow_ThrowsWhenThereIsNotEnoughForecastData() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.cleanestMixChargingWindow(
                        HAPPY_PATH_INTERVALS.subList(1, 4), 2));
    }
}
