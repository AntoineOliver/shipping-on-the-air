package distributed_sota.delivery_service.infrastructure.event;

import distributed_sota.delivery_service.application.port.DeliveryService;
import distributed_sota.delivery_service.domain.model.DeliveryId;
import distributed_sota.delivery_service.infrastructure.mapper.DomainEventMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class DroneEventListener {

    private final DeliveryService deliveryService;
    private final DomainEventMapper mapper;

    public DroneEventListener(DeliveryService deliveryService, DomainEventMapper mapper) {
        this.deliveryService = deliveryService;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "drone-events", groupId = "delivery-service")
    public void onDroneEvent(String json) {
        try {
            Object eventObj = mapper.fromJson(json);

            if (eventObj instanceof DroneEvent event) {
                var deliveryId = DeliveryId.of(event.deliveryId());
                switch (event.type()) {
                    case DRONE_ASSIGNED -> deliveryService.onDroneAssigned(deliveryId, event.droneId());
                    case DRONE_AT_PICKUP -> deliveryService.onDroneAtPickup(deliveryId);
                    case DRONE_DELIVERED -> deliveryService.onDroneDelivered(deliveryId);
                    case DRONE_LOCATION_UPDATED -> deliveryService.onDroneLocationUpdated(
                            deliveryId, event.droneId(), event.latitude(), event.longitude());
                    default -> {}
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
