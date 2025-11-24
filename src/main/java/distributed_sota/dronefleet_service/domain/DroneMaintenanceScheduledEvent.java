package distributed_sota.dronefleet_service.domain;

import distributed_sota.dronefleet_service.domain.DroneId;

public record DroneMaintenanceScheduledEvent(DroneId droneId, String details) implements DroneEvent { }
