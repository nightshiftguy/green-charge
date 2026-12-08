package com.nightguy.green_charge.energy;

import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EnergyCalculator {
    static final Set<String> CLEAN_FUELS = Set.of("biomass", "nuclear", "hydro", "wind", "solar");
    public List<Interval> trimIntervalsToRange(List<Interval> intervals, ZonedDateTime from, ZonedDateTime to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Range start must not be after range end");
        }

        return intervals.stream()
                .filter(interval -> {
                    ZonedDateTime intervalStart = interval.from();
                    ZonedDateTime intervalEnd = interval.to();
                    return !intervalStart.isBefore(from) && !intervalEnd.isAfter(to);
                })
                .toList();
    }

    public double getCleanEnergyPercent(List<FuelPercent> fuelMix) {
        return fuelMix.stream()
                .filter(fuelPercent -> CLEAN_FUELS.contains(fuelPercent.fuel()))
                .mapToDouble(FuelPercent::perc)
                .sum();
    }

    public Interval average(List<Interval> intervals) {
        Map<String, Double> totalsByFuel = new LinkedHashMap<>();
        //sum percents for every type of fuel separately
        for (Interval interval : intervals) {
            for (FuelPercent fuelPercent : interval.generationmix()) {
                totalsByFuel.merge(fuelPercent.fuel(), fuelPercent.perc(), Double::sum);
            }
        }

        List<FuelPercent> averages = totalsByFuel.entrySet().stream()
                .map(entry -> new FuelPercent(entry.getKey(), entry.getValue() / intervals.size()))
                .toList();

        return new Interval(intervals.getFirst().from(),
                intervals.getLast().to(), averages);
    }
}
