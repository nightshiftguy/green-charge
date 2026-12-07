package com.nightguy.green_charge.energy;

import com.nightguy.green_charge.user.User;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

    @GetMapping("/mix-secure")
    String getMixSecure(Authentication authentication){
        return "hello " + authentication.getName() + " :)";
    }
}
