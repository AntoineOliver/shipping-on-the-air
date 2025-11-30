package distributed_sota.dronefleet_service.application.port;

import distributed_sota.dronefleet_service.domain.model.Location;

public interface DroneTelemetryPort {
    void simulateStep(int minutesSimulated);
}
