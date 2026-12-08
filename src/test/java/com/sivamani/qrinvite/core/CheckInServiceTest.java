package com.sivamani.qrinvite.core;

import com.sivamani.qrinvite.domain.Guest;
import com.sivamani.qrinvite.repo.GuestRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({CheckInService.class, AuditService.class, TokenService.class})
class CheckInServiceTest {

    @Autowired CheckInService checkIn;
    @Autowired GuestRepository guests;
    @Autowired TokenService tokens;

    private Guest guest(long eventId) {
        Guest g = new Guest();
        g.eventId = eventId;
        g.name = "Ravi Kumar";
        g.token = tokens.newToken();
        g.plusOnesConfirmed = 1;
        return guests.save(g);
    }

    @Test
    void firstScanIsValidSecondIsAlreadyUsed() {
        Guest g = guest(1L);
        var first = checkIn.checkIn(1L, "https://x.example/i/" + g.token, "Gate 1");
        var second = checkIn.checkIn(1L, g.token, "Gate 2");

        assertThat(first.outcome()).isEqualTo(CheckInService.Outcome.VALID);
        assertThat(first.plusOnes()).isEqualTo(1);
        assertThat(second.outcome()).isEqualTo(CheckInService.Outcome.ALREADY_USED);
        assertThat(second.checkedInBy()).isEqualTo("Gate 1");
    }

    @Test
    void unknownTokenIsInvalid() {
        assertThat(checkIn.checkIn(1L, "not-a-real-token", "Gate 1").outcome())
                .isEqualTo(CheckInService.Outcome.INVALID);
    }

    @Test
    void wrongEventAndRevokedAreRejected() {
        Guest g = guest(2L);
        assertThat(checkIn.checkIn(1L, g.token, "Gate 1").outcome()).isEqualTo(CheckInService.Outcome.WRONG_EVENT);

        g.revoked = true;
        guests.save(g);
        assertThat(checkIn.checkIn(2L, g.token, "Gate 1").outcome()).isEqualTo(CheckInService.Outcome.REVOKED);
    }
}
