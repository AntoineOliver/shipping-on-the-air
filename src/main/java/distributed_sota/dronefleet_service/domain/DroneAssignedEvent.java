package distributed_sota.dronefleet_service.domain;

import distributed_sota.dronefleet_service.domain.DroneId;
import distributed_sota.delivery_service.domain.DeliveryId;

public record DroneAssignedEvent(DroneId droneId, DeliveryId deliveryId) implements DroneEvent { }
