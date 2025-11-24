package distributed_sota.payment_service.domain;

import java.time.Instant;

public record RefundIssuedEvent(
        PaymentId paymentId,
        Instant occurredAt
) implements PaymentEvent {

    public static RefundIssuedEvent from(Payment payment) {
        return new RefundIssuedEvent(payment.getPaymentId(), Instant.now());
    }
}
