package distributed_sota.delivery_service.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class RemainingDurationTest {

    @Test
    void shouldReturnAtLeastOneMinuteWhenEtaIsStillInTheFuture() {
        RemainingDuration remainingDuration = new RemainingDuration(
                new ETA(Instant.now().plusSeconds(10))
        );

        assertThat(remainingDuration.value().toMinutes()).isEqualTo(1);
    }

    @Test
    void shouldReturnZeroWhenEtaIsInThePast() {
        RemainingDuration remainingDuration = new RemainingDuration(
                new ETA(Instant.now().minusSeconds(10))
        );

        assertThat(remainingDuration.value().toMinutes()).isZero();
    }
}
