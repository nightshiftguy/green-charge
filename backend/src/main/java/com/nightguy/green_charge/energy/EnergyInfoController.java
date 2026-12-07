package com.nightguy.green_charge.energy;

import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/energy")
@AllArgsConstructor
public class EnergyInfoController {
    private final EnergyInfoService energyInfoService;

    @GetMapping("/mix")
    EnergyMixResponse getMix(){
        return energyInfoService.getEnergyMixInfo();
    }

    @GetMapping("/mix-secure")
    String getMixSecure(Authentication authentication){
        return "hello " + authentication.getName() + " :)";
    }
}
