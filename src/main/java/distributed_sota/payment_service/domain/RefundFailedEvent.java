package distributed_sota.payment_service.domain;

import java.time.Instant;

public record RefundFailedEvent(
        PaymentId paymentId,
        Instant occurredAt
) implements PaymentEvent {

    public static RefundFailedEvent from(Payment payment) {
        return new RefundFailedEvent(payment.getPaymentId(), Instant.now());
    }
}
