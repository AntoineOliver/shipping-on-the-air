package distributed_sota.payment_service.domain;

import java.time.Instant;

public record RefundSucceededEvent(
        PaymentId paymentId,
        Instant occurredAt
) implements PaymentEvent {

    public static RefundSucceededEvent from(Payment payment) {
        return new RefundSucceededEvent(payment.getPaymentId(), Instant.now());
    }
}
