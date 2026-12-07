package com.nightguy.green_charge.energy;

import java.util.List;

public record EnergyMixResponse(List<Interval> threeDaysMixes, double cleanEnergyPercent) {
}
