package com.nightguy.green_charge.energy;

import java.util.List;

public record Interval(String from, String to, List<FuelMix> generationmix) {
}
