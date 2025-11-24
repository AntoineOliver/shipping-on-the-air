package distributed_sota.dronefleet_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.dronefleet_service.domain.DroneEvent;

@OutBoundPort
public interface EventPublisherPort {
    void publish(DroneEvent event);
}
