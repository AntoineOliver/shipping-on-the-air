package distributed_sota.notification_service.domain;

import common.ddd.DomainEvent;
import java.time.Instant;

public record NotificationEvent(
        UserId userId,
        String message,
        Instant occurredOn
) implements DomainEvent {

    @Override
    public Instant occurredOn() {
        return occurredOn;
    }
}
