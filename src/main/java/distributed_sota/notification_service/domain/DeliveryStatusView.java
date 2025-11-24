package distributed_sota.notification_service.domain;

import java.time.Instant;

public record DeliveryStatusView(
        String deliveryId,
        String status,
        Instant updatedAt,
        String droneLocation
) {}
