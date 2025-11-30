package distributed_sota.dronefleet_service.application.port;

import distributed_sota.dronefleet_service.domain.model.DroneId;
import distributed_sota.dronefleet_service.domain.model.Location;

import java.util.Optional;

public interface DroneService {
    void onDroneRequested(String deliveryId,
                          Location pickup,
                          Location dropoff) throws Exception;

    void onDeliveryCompleted(String deliveryId, DroneId droneId) throws Exception;

    Optional<DroneId> getAssignedDroneId(String deliveryId);
}
