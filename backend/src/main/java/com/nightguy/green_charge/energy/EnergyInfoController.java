package com.nightguy.green_charge.energy;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/energy")
@AllArgsConstructor
public class EnergyInfoController {
    private final EnergyInfoService energyInfoService;

    @GetMapping("/mix")
    List<DayMixResponse> getMix(){
        return energyInfoService.getEnergyMixInfoForThreeDaysWithAverageForEachDay();
    }

    @GetMapping("/best-charging-window")
    BestChargingWindowResponse getBestChargingWindow(@RequestParam @Min(1) @Max(6) int hours){
        return energyInfoService.getBestLoadingWindow(hours);
    }
}
