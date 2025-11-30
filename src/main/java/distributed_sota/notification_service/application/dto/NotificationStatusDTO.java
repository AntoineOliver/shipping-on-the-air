package distributed_sota.notification_service.application;

import java.time.Instant;

public record NotificationStatusDTO(
        String deliveryId,
        String status,
        Instant updatedAt,
        String droneLocation
) {}
