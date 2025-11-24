package distributed_sota.payment_service.domain;

import java.time.Instant;

public record PaymentSucceededEvent(
        PaymentId paymentId,
        Instant occurredAt
) implements PaymentEvent {

    public static PaymentSucceededEvent from(Payment payment) {
        return new PaymentSucceededEvent(payment.getPaymentId(), Instant.now());
    }
}
