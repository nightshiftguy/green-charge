package com.nightguy.green_charge.energy;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Component
public class EnergyClient {
    private final RestClient restClient;
    private static final DateTimeFormatter API_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mmXXX")
                    .withZone(ZoneOffset.UTC);

    public EnergyClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://api.carbonintensity.org.uk")
                .build();
    }

    public List<Interval> getGeneration(ZonedDateTime from, ZonedDateTime to) {
        String fromUtc = from.format(API_FORMAT);
        String toUtc = to.format(API_FORMAT);
        return Objects.requireNonNull(restClient.get()
                        .uri("/generation/" + fromUtc + "/" + toUtc)
                        .retrieve()
                        .body(EnergyApiResponse.class))
                .data();
    }
}
