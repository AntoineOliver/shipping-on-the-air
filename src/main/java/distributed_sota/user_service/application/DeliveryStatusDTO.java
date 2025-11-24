package distributed_sota.user_service.application;

import java.time.Instant;

public record DeliveryStatusDTO(
        String deliveryId,
        String status
) { }