package com.nightguy.green_charge.energy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EnergyInfoServiceTest {
    private static final ZoneId SERVICE_TIME_ZONE = ZoneId.of("Europe/Warsaw");
    private static final ZonedDateTime TODAY = LocalDate.now(SERVICE_TIME_ZONE).atStartOfDay(SERVICE_TIME_ZONE);

    private static final List<Interval> SAMPLE_INTERVALS = List.of(
                interval(TODAY, 0,
                        new FuelPercent("biomass", 10),
                        new FuelPercent("wind", 30)
                ),
                interval(TODAY, 1,
                        new FuelPercent("biomass", 20),
                        new FuelPercent("wind", 20)
                ),
                interval(TODAY.plusDays(1), 0,
                        new FuelPercent("biomass", 30),
                        new FuelPercent("wind", 10)
                ),
                interval(TODAY.plusDays(2), 0,
                        new FuelPercent("biomass", 40),
                        new FuelPercent("wind", 20)
                )
            );

    private EnergyClient client;
    private EnergyInfoService service;

    @BeforeEach
    void setUp() {
        client = mock(EnergyClient.class);
        service = new EnergyInfoService(client, new EnergyCalculator());
    }

    @Test
    void getEnergyMixInfoForThreeDaysWithAverageForEachDay_AveragesIntervalsByDay() {

        when(client.getGeneration(TODAY, TODAY.plusDays(3)))
                .thenReturn(SAMPLE_INTERVALS);

        List<DayMixResponse> averagedDaysResult = service.getEnergyMixInfoForThreeDaysWithAverageForEachDay();

        verify(client).getGeneration(TODAY, TODAY.plusDays(3));
        assertEquals(3, averagedDaysResult.size());

        // Today's average: biomass (10 + 20) / 2 = 15%; wind (30 + 20) / 2 = 25%.
        assertEquals(List.of(fuel("biomass", 15), fuel("wind", 25)),
                averagedDaysResult.getFirst().averages());
    }

    @Test
    void getEnergyMixInfoForThreeDaysWithAverageForEachDay_CalculatesCleanPercent() {
        when(client.getGeneration(TODAY, TODAY.plusDays(3)))
                .thenReturn(List.of(interval(TODAY, 0,
                        new FuelPercent("biomass", 10),
                        new FuelPercent("wind", 30),
                        new FuelPercent("gas", 60))));

        List<DayMixResponse> result = service.getEnergyMixInfoForThreeDaysWithAverageForEachDay();

        // Clean = biomass 10% + wind 30% = 40%; gas is excluded.
        assertEquals(40, result.getFirst().cleanEnergyPercent());
    }

    @Test
    void getEnergyMixInfoForThreeDaysWithAverageForEachDay_ReturnsEmptyWhenThereAreNoIntervals() {
        when(client.getGeneration(TODAY, TODAY.plusDays(3))).thenReturn(List.of());

        assertEquals(List.of(), service.getEnergyMixInfoForThreeDaysWithAverageForEachDay());
    }

    private static Interval interval(ZonedDateTime day, int hour, FuelPercent... generationMix) {
        return new Interval(day.plusHours(hour),
                day.plusHours(hour + 1),
                List.of(generationMix));
    }

    private static FuelPercent fuel(String source, double percent) {
        return new FuelPercent(source, percent);
    }
}
