package distributed_sota.notification_service.domain;

import common.ddd.ValueObject;
import java.time.Instant;

public record Notification(UserId userId, NotificationType message, String type, Instant createdAt) implements ValueObject {}
