package com.nightguy.green_charge.energy;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/energy")
@AllArgsConstructor
public class EnergyInfoController {
    @GetMapping("/mix")
    String getMix(){
        return "hello world :)";
    }
}
