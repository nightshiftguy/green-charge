package com.nightguy.green_charge.energy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class EnergyInfoService {
    private final EnergyClient client;

    public EnergyMixResponse getEnergyMixInfo(){
        List<Interval> intervals = getMixForNextThreeDays();
        return new EnergyMixResponse(intervals, getCleanEnergyPercent(intervals));
    }

    public List<Interval> getMixForNextThreeDays() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        List<Interval> intervals = client.getGeneration(today.toString(), today.plusDays(3).toString());
        Map<LocalDate, List<Interval>> intervalsByDay = new TreeMap<>();

        for (Interval interval : intervals) {
            LocalDate day = OffsetDateTime.parse(interval.from()).toLocalDate();
            intervalsByDay.computeIfAbsent(day, ignored -> new ArrayList<>()).add(interval);
        }

        return intervalsByDay.values().stream()
                .map(this::averageForDay)
                .toList();
    }

    public double getCleanEnergyPercent(List<Interval> intervals) {
        if (intervals.isEmpty()) {
            return 0;
        }

        return intervals.stream()
                .mapToDouble(interval -> interval.generationmix().stream()
                        .filter(fuelMix -> List.of("biomass", "nuclear", "hydro", "wind", "solar")
                                .contains(fuelMix.fuel()))
                        .mapToDouble(FuelMix::perc)
                        .sum())
                .average()
                .orElse(0);
    }

    private Interval averageForDay(List<Interval> intervals) {
        Map<String, Double> totalsByFuel = new LinkedHashMap<>();
        for (Interval interval : intervals) {
            for (FuelMix fuelMix : interval.generationmix()) {
                totalsByFuel.merge(fuelMix.fuel(), fuelMix.perc(), Double::sum);
            }
        }

        List<FuelMix> averages = totalsByFuel.entrySet().stream()
                .map(entry -> new FuelMix(entry.getKey(), entry.getValue() / intervals.size()))
                .toList();

        return new Interval(intervals.getFirst().from(),
                intervals.getLast().to(), averages);
    }
}


