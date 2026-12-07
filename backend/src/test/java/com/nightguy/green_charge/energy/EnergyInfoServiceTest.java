package com.nightguy.green_charge.energy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EnergyInfoServiceTest {
    private EnergyClient client;
    private EnergyInfoService service;

    @BeforeEach
    void setUp() {
        client = mock(EnergyClient.class);
        service = new EnergyInfoService(client);
    }

    @Test
    void getMixForNextThreeDaysRequestsThreeDaysAndAveragesIntervalsPerDay() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        when(client.getGeneration(today.toString(), today.plusDays(3).toString()))
                .thenReturn(List.of(
                        interval(today, 0, new FuelMix("biomass", 10), new FuelMix("wind", 30)),
                        interval(today, 1, new FuelMix("biomass", 20), new FuelMix("wind", 20)),
                        interval(today.plusDays(1), 0, new FuelMix("biomass", 30), new FuelMix("wind", 10)),
                        interval(today.plusDays(2), 0, new FuelMix("biomass", 40), new FuelMix("wind", 20))
                ));

        List<Interval> result = service.getMixForNextThreeDays();

        verify(client).getGeneration(today.toString(), today.plusDays(3).toString());
        assertEquals(3, result.size());
        assertEquals(15, percentageFor(result.get(0), "biomass"));
        assertEquals(25, percentageFor(result.get(0), "wind"));
        assertEquals(30, percentageFor(result.get(1), "biomass"));
        assertEquals(40, percentageFor(result.get(2), "biomass"));
    }

    @Test
    void getCleanEnergyPercentAveragesTheSpecifiedCleanSourcesAndExcludesOtherSources() {
        List<Interval> intervals = List.of(
                new Interval("2026-12-07T00:00Z", "2026-12-07T01:00Z", List.of(
                        new FuelMix("biomass", 10),
                        new FuelMix("nuclear", 20),
                        new FuelMix("hydro", 5),
                        new FuelMix("wind", 15),
                        new FuelMix("solar", 20),
                        new FuelMix("gas", 15),
                        new FuelMix("coal", 10),
                        new FuelMix("imports", 5)
                )),
                new Interval("2026-12-07T01:00Z", "2026-12-07T02:00Z", List.of(
                        new FuelMix("biomass", 5),
                        new FuelMix("nuclear", 15),
                        new FuelMix("hydro", 10),
                        new FuelMix("wind", 10),
                        new FuelMix("solar", 20),
                        new FuelMix("gas", 20),
                        new FuelMix("coal", 15),
                        new FuelMix("imports", 5)
                ))
        );

        assertEquals(65, service.getCleanEnergyPercent(intervals));
    }

    @Test
    void getCleanEnergyPercentReturnsZeroForNoIntervals() {
        assertEquals(0, service.getCleanEnergyPercent(List.of()));
    }

    private static Interval interval(LocalDate day, int hour, FuelMix... generationMix) {
        return new Interval(day.atStartOfDay().plusHours(hour).atOffset(ZoneOffset.UTC).toString(),
                day.atStartOfDay().plusHours(hour + 1).atOffset(ZoneOffset.UTC).toString(),
                List.of(generationMix));
    }

    private static double percentageFor(Interval interval, String fuel) {
        return interval.generationmix().stream()
                .filter(fuelMix -> fuelMix.fuel().equals(fuel))
                .mapToDouble(FuelMix::perc)
                .findFirst()
                .orElseThrow();
    }
}
