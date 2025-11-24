package distributed_sota.payment_service.domain;

import common.ddd.DomainEvent;

import java.time.Instant;

public record PaymentInitiatedEvent(PaymentId paymentId, Instant occurredAt) implements PaymentEvent {

    public static PaymentInitiatedEvent from(Payment payment) {
        return new PaymentInitiatedEvent(payment.getPaymentId(), Instant.now());
    }
}
