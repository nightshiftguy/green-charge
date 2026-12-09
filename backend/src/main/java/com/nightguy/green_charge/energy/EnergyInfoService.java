package com.nightguy.green_charge.energy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class EnergyInfoService {
    private static final ZoneId TIME_ZONE = ZoneId.of("Europe/Warsaw");

    private final EnergyClient client;
    private final EnergyCalculator energyCalculator;

    public List<DayMixResponse> getEnergyMixInfoForThreeDaysWithAverageForEachDay(){
        //get energy mixes in span of three days
        List<Interval> intervals = getIntervalsFoDays(3);
        //calculate average mix for each day
        List<Interval> dayIntervals = groupIntervalsIntoDaysWithAverageValues(intervals);
        //calculate clean energy percent for each day
        ArrayList<DayMixResponse> dayMixResponses = new ArrayList<>();
        for(Interval dayInterval: dayIntervals){
            LocalDate day = dayInterval.from().toLocalDate();
            dayMixResponses.add(new DayMixResponse(day, dayInterval.generationmix(), energyCalculator.getCleanEnergyPercent(dayInterval.generationmix())));
        }
        return dayMixResponses;
    }

    public BestChargingWindowResponse getBestLoadingWindow(int hours) {
        return energyCalculator.cleanestMixChargingWindow(getIntervalsFoDays(2), hours);
    }

    public List<Interval> getIntervalsFoDays(int days) {
        //days are counted from server's date set in TIME_ZONE
        ZonedDateTime today = LocalDate.now(TIME_ZONE).atStartOfDay(TIME_ZONE);
        //set rangeEnd at fourth day
        ZonedDateTime rangeEnd = LocalDate.now(TIME_ZONE)
                .plusDays(days)
                .atStartOfDay(TIME_ZONE);
        List<Interval> intervals = client.getGeneration(today, rangeEnd);
        //trim intervals from API because it returns interval starting before start of range
        return energyCalculator.trimIntervalsToRange(intervals, today, rangeEnd);
    }

    public List<Interval> groupIntervalsIntoDaysWithAverageValues(List<Interval> intervals){
        Map<LocalDate, List<Interval>> intervalsByDay = new TreeMap<>();

            for (Interval interval : intervals) {
            LocalDate day = interval.from().toLocalDate();
            intervalsByDay.computeIfAbsent(day, ignored -> new ArrayList<>()).add(interval);
        }

            return intervalsByDay.values().stream()
                    .map(energyCalculator::average)
                    .toList();
    }
}


