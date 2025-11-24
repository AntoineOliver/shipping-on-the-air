package distributed_sota.dronefleet_service.domain;

public record DroneLocationUpdatedEvent(DroneId droneId, Location location) implements DroneEvent { }
