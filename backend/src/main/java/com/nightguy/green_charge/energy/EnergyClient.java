package com.nightguy.green_charge.energy;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;

@Component
public class EnergyClient {
    private final RestClient restClient;

    public EnergyClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://api.carbonintensity.org.uk")
                .build();
    }

    public List<Interval> getGeneration(String from, String to) {
        return Objects.requireNonNull(restClient.get()
                        .uri("/generation/{from}/{to}", from, to)
                        .retrieve()
                        .body(GenerationResponse.class))
                .data();
    }
}
