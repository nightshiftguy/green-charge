package com.nightguy.green_charge.energy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EnergyInfoControllerTest {

    private final EnergyInfoService service = mock(EnergyInfoService.class);
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new EnergyInfoController(service))
            .build();

    @ParameterizedTest
    @CsvSource({"0,400", "1,200", "6,200", "7,400"})
    void validatesHours(int hours, int expected) throws Exception {
        mockMvc.perform(get("/api/v1/energy/best-charging-window")
                        .param("hours", String.valueOf(hours)))
                .andExpect(status().is(expected));
    }
}