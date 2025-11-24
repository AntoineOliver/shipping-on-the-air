package distributed_sota.delivery_service.infrastructure;

import distributed_sota.delivery_service.application.DeliveryService;
import distributed_sota.delivery_service.domain.DeliveryId;
import distributed_sota.delivery_service.domain.DroneId;
import distributed_sota.delivery_service.domain.Location;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DroneEventListener {

    private final DeliveryService deliveryService;

    public DroneEventListener(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @KafkaListener(topics = "drone-events", groupId = "delivery-service")
    public void onDroneEvent(DroneEvent event) {

        try {
            DeliveryId deliveryId = new DeliveryId(event.deliveryId());
            DroneId droneId = new DroneId(event.droneId());

            switch (event.type()) {
                case DRONE_ASSIGNED -> handleDroneAssigned(deliveryId, droneId);
                case DRONE_AT_PICKUP -> handleDroneAtPickup(deliveryId);
                case DRONE_DELIVERED -> handleDroneDelivered(deliveryId);
                case DRONE_LOCATION_UPDATED -> handleDroneLocationUpdated(deliveryId, droneId, event);
                case DRONE_LEFT_BASE, DRONE_BACKED_TO_BASE -> {
                    // Pour l'instant rien à faire
                }
                default -> {
                    // Event ignoré
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void handleDroneAssigned(DeliveryId deliveryId, DroneId droneId) {
        try {
            deliveryService.onDroneAssigned(deliveryId, droneId);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void handleDroneAtPickup(DeliveryId deliveryId) {
        try {
            deliveryService.onDroneAtPickup(deliveryId);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void handleDroneDelivered(DeliveryId deliveryId) {
        try {
            deliveryService.onDroneDelivered(deliveryId);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void handleDroneLocationUpdated(DeliveryId deliveryId, DroneId droneId, DroneEvent event) {
        try {
            if (event.latitude() == null || event.longitude() == null) {
                throw new IllegalArgumentException("Latitude/Longitude missing in DroneEvent");
            }


            deliveryService.onDroneLocationUpdated(deliveryId, droneId, event.latitude(),event.longitude());

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
