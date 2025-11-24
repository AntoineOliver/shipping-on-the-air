package distributed_sota.delivery_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.delivery_service.domain.DeliveryId;
import distributed_sota.delivery_service.domain.DroneId;

@OutBoundPort
public interface DroneFleetPort {

    DroneId requestDrone(DeliveryId deliveryId) throws DroneAssignmentFailedException;
}
