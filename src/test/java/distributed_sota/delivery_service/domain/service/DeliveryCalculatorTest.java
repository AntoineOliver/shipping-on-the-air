package distributed_sota.delivery_service.domain.service;

import distributed_sota.delivery_service.domain.model.Distance;
import distributed_sota.delivery_service.domain.model.RemainingDuration;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DeliveryCalculatorTest {

    @Test
    void shouldKeepRemainingTimeAtLeastOneMinuteForPositiveDistance() {
        var eta = DeliveryCalculator.computeETA(new Distance(0.05));
        var remaining = new RemainingDuration(eta);

        assertThat(remaining.value().toMinutes()).isEqualTo(1);
    }
}
