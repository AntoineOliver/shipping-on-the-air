// file: src/main/java/distributed_sota/dronefleet_service/application/port/DeliveryServicePort.java
package distributed_sota.dronefleet_service.application.port;

import distributed_sota.dronefleet_service.domain.model.DroneId;
import distributed_sota.dronefleet_service.domain.model.Location;

public interface DeliveryServicePort {
    boolean deliveryExists(String deliveryId);
    Location getPickupLocation(String deliveryId);
    Location getDropoffLocation(String deliveryId);
    void assignDroneToDelivery(String deliveryId, String droneId);
}
