package distributed_sota.dronefleet_service.domain;

import distributed_sota.dronefleet_service.domain.DroneId;
import distributed_sota.dronefleet_service.domain.BaseId;

public record DroneBackedToBaseEvent(DroneId droneId, BaseId baseId) implements DroneEvent { }
