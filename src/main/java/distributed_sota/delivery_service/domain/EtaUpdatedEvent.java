package distributed_sota.delivery_service.domain;

import common.ddd.DomainEvent;

import java.time.Instant;

public record EtaUpdatedEvent(
        DeliveryId deliveryId,
        DroneId droneId,
        ETA newEta,
        RemainingDuration RD,
        Instant occurredAt
) implements DeliveryEvent {

    public static EtaUpdatedEvent from(DeliveryId deliveryId, DroneId droneId, ETA newEta, RemainingDuration RD) {
        return new EtaUpdatedEvent(deliveryId, droneId, newEta, RD, Instant.now());
    }
}
