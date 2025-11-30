package distributed_sota.user_service.application.dto;

import java.time.Instant;

public record DeliveryRequestDTO(
        String pickupLocation,
        String dropoffLocation,
        double weight,
        Instant requestedTimeStart,
        Instant requestedTimeEnd
) { }

