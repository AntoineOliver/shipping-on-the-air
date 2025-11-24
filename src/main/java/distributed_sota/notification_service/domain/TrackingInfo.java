package distributed_sota.notification_service.domain;

import common.ddd.ValueObject;
import distributed_sota.delivery_service.domain.DeliveryId;

import java.time.Instant;

public record TrackingInfo(
        DeliveryId deliveryId,
        String status,
        Instant timestamp
) implements ValueObject {}
