package com.nightguy.green_charge.energy;

import java.time.LocalDate;
import java.util.List;

public record DayMixResponse(LocalDate date, List<FuelPercent> averages, double cleanEnergyPercent) {}
