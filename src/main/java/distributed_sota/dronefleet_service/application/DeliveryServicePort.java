package distributed_sota.dronefleet_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.delivery_service.domain.DeliveryId;
import distributed_sota.dronefleet_service.domain.Location;

@OutBoundPort
public interface DeliveryServicePort {
    boolean deliveryExists(DeliveryId deliveryId);
    Location getPickupLocation(DeliveryId deliveryId);
    Location getDropoffLocation(DeliveryId deliveryId);
    void assignDroneToDelivery(DeliveryId deliveryId, distributed_sota.dronefleet_service.domain.DroneId droneId);
}
