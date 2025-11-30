package distributed_sota.notification_service.application;

import java.time.Instant;
import java.util.List;

public record DeliveryStatusViewDTO(
        String deliveryId,
        String status,
        Instant updatedAt,
        String droneLocation
) {}
