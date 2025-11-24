package distributed_sota.delivery_service.domain;

import common.ddd.ValueObject;

import java.time.LocalDateTime;
import java.util.Optional;

public record DeliveryRequest(
        UserId userId,
        Location pickup,
        Location dropoff,
        Weight weight,
        Optional<LocalDateTime> timeStart,
        Optional<LocalDateTime> timeEnd
) implements ValueObject {

    public DeliveryRequest {
        if (userId == null) throw new IllegalArgumentException("UserId cannot be null");
        if (pickup == null) throw new IllegalArgumentException("Pickup location cannot be null");
        if (dropoff == null) throw new IllegalArgumentException("Dropoff location cannot be null");
        if (weight == null) throw new IllegalArgumentException("Weight cannot be null");

        if (timeStart == null) throw new IllegalArgumentException("timeStart Optional cannot be null");
        if (timeEnd == null) throw new IllegalArgumentException("timeEnd Optional cannot be null");

        if (timeStart.isPresent() && timeEnd.isPresent()) {
            if (!timeEnd.get().isAfter(timeStart.get())) {
                throw new IllegalArgumentException("timeEnd must be after timeStart");
            }
        }
    }

    public boolean isImmediate() {
        return timeStart.isEmpty() && timeEnd.isEmpty();
    }

    public boolean isScheduled() {
        return timeStart.isPresent() || timeEnd.isPresent();
    }
}
