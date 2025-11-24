package distributed_sota.dronefleet_service.domain;

import distributed_sota.delivery_service.domain.DeliveryId;

public record DroneCannotBeAssignedEvent(DeliveryId deliveryId, String reason) implements DroneEvent { }
