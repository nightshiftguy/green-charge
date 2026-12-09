package com.nightguy.green_charge.energy;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class EnergyCalculator {
    static final Set<String> CLEAN_FUELS = Set.of("biomass", "nuclear", "hydro", "wind", "solar");
    private static final ZoneId TIME_ZONE = ZoneId.of("Europe/Warsaw");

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

    public BestChargingWindowResponse cleanestMixChargingWindow(List<Interval> intervals, int hours) {
        if (hours <= 0) {
            throw new IllegalArgumentException("Charging window duration must be positive");
        }

        long requiredIntervals = hours * 2L;
        ZonedDateTime today = LocalDate.now(TIME_ZONE).atStartOfDay(TIME_ZONE);
        ZonedDateTime rangeEnd = today.plusDays(2);
        List<Interval> eligibleIntervals = intervals.stream()
                .filter(interval -> !interval.from().isBefore(today) && !interval.to().isAfter(rangeEnd))
                .sorted(Comparator.comparing(Interval::from))
                .toList();

        if (requiredIntervals > eligibleIntervals.size()) {
            throw new IllegalArgumentException("Not enough forecast data for the requested window");
        }

        int intervalCount = (int) requiredIntervals;
        BestChargingWindowResponse bestWindow = null;
        for (int start = 0; start + intervalCount <= eligibleIntervals.size(); start++) {
            List<Interval> candidate = eligibleIntervals.subList(start, start + intervalCount);
            ZonedDateTime windowStart = candidate.getFirst().from();
            if (!windowStart.equals(windowStart.truncatedTo(ChronoUnit.HOURS))
                    || !isContinuousHalfHourWindow(candidate)) {
                continue;
            }

            Interval averageWindow = average(candidate);
            double cleanEnergyPercent = getCleanEnergyPercent(averageWindow.generationmix());
            if (bestWindow == null || cleanEnergyPercent > bestWindow.cleanEnergyPercent()) {
                bestWindow = new BestChargingWindowResponse(averageWindow, cleanEnergyPercent);
            }
        }

        if (bestWindow == null) {
            throw new IllegalArgumentException("Not enough continuous forecast data for the requested window");
        }
        return bestWindow;
    }

    private boolean isContinuousHalfHourWindow(List<Interval> intervals) {
        for (int i = 0; i < intervals.size(); i++) {
            Interval interval = intervals.get(i);
            if (!interval.from().plusMinutes(30).equals(interval.to())) {
                return false;
            }
            if (i > 0 && !intervals.get(i - 1).to().equals(interval.from())) {
                return false;
            }
        }
        return true;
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
