package com.nightguy.green_charge.reservation;

import com.nightguy.green_charge.charger.ChargerRepository;
import com.nightguy.green_charge.exception.ReservationStartMustBeOnHourException;
import com.nightguy.green_charge.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ChargerRepository chargerRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void reserve_RejectsStartTimeThatIsNotOnTheHour() {
        Instant start = Instant.now().truncatedTo(ChronoUnit.HOURS)
                .plus(2, ChronoUnit.HOURS)
                .plus(30, ChronoUnit.MINUTES);
        ReservationRequest request = new ReservationRequest(start, start.plus(1, ChronoUnit.HOURS));

        assertThrows(ReservationStartMustBeOnHourException.class,
                () -> reservationService.reserve(UUID.randomUUID(), request, "user"));
        verifyNoInteractions(reservationRepository, chargerRepository, userRepository);
    }
}
