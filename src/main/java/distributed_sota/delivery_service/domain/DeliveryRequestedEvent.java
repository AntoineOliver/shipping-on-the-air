package distributed_sota.delivery_service.domain;

import java.time.Instant;

/**
 * delivery requested -> Payment needed
 */
public class DeliveryRequestedEvent implements DeliveryEvent {

    private final DeliveryId deliveryId;
    private final Instant occurredAt;

    public DeliveryRequestedEvent(DeliveryId deliveryId) {
        if (deliveryId == null) throw new IllegalArgumentException("DeliveryId cannot be null");
        this.deliveryId = deliveryId;
        this.occurredAt = Instant.now();
    }

    public DeliveryId getDeliveryId() {
        return deliveryId;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
