package distributed_sota.payment_service.domain;

import java.time.Instant;

public record PaymentFailedEvent(
        PaymentId paymentId,
        Instant occurredAt
) implements PaymentEvent {

    public static PaymentFailedEvent from(Payment payment) {
        return new PaymentFailedEvent(payment.getPaymentId(), Instant.now());
    }
}
