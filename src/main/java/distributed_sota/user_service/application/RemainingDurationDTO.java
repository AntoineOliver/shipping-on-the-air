package distributed_sota.user_service.application;

import java.time.Instant;

public record RemainingDurationDTO(
        String deliveryId,
        long remainingMinutes
) { }