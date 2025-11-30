package distributed_sota.notification_service.application;

import java.time.Instant;

public record NotificationResponseDTO(
        String userId,
        String message,
        String type,
        Instant createdAt
) {}
