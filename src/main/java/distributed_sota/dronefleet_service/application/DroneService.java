package distributed_sota.dronefleet_service.application;

import common.hexagonal.InBoundPort;
import distributed_sota.delivery_service.domain.DeliveryId;
import distributed_sota.dronefleet_service.domain.DroneId;

import java.util.Optional;

@InBoundPort
public interface DroneService {
    void onDroneRequested(DeliveryId deliveryId) throws DeliveryNotFoundException;
    void onDeliveryCompleted(DeliveryId deliveryId);
    Optional<DroneId> getAssignedDroneId(DeliveryId deliveryId);
}
