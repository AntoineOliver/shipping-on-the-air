package distributed_sota.payment_service.infrastructure.adapter;

import distributed_sota.payment_service.application.port.PaymentProcessPort;
import distributed_sota.payment_service.application.port.EventPublisherPort;
import distributed_sota.payment_service.domain.model.*;
import distributed_sota.payment_service.domain.event.PaymentSucceededEvent;
import distributed_sota.payment_service.domain.event.PaymentFailedEvent;

import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Simulate external payment processor.
 * - successRate: 0.0..1.0 (ex: 0.8 for 80%)
 * - runtime: simulate network/process delay before publishing success/failure event
 *
 * This adapter **publishes** PaymentSucceededEvent or PaymentFailedEvent via EventPublisherPort.
 */
public class PaymentProcessorAdapter implements PaymentProcessPort {

    private final EventPublisherPort eventPublisher;
    private final double successRate;
    private final Random rnd = new Random();

    public PaymentProcessorAdapter(EventPublisherPort eventPublisher, double successRate) {
        this.eventPublisher = eventPublisher;
        this.successRate = successRate;
    }

    @Override
    public void processPayment(PaymentId paymentId, Amount amount, String userId, String deliveryId) {
        // run async simulation
        CompletableFuture.runAsync(() -> {
            try {
                // simulate external latency
                TimeUnit.SECONDS.sleep(1 + rnd.nextInt(3));

                boolean success = rnd.nextDouble() <= successRate;

                if (success) {
                    // publish PaymentSucceededEvent — the event should include ids and amount
                    PaymentSucceededEvent ev = new PaymentSucceededEvent(paymentId.toString(), userId, deliveryId, amount.amount().doubleValue(), amount.currency().toString(), java.time.Instant.now());
                    eventPublisher.publishEvent(ev);
                } else {
                    PaymentFailedEvent ev = new PaymentFailedEvent(paymentId.toString(), userId, deliveryId, amount.amount().doubleValue(), amount.currency().toString(), "simulated-failure", java.time.Instant.now());
                    eventPublisher.publishEvent(ev);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
}
