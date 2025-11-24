package distributed_sota.delivery_service.application;
import distributed_sota.delivery_service.domain.DeliveryId;

public class DroneAssignmentFailedException extends Exception {

    private final DeliveryId deliveryId;

    public DroneAssignmentFailedException(DeliveryId deliveryId) {
        super("No drone assigned to delivery: " + deliveryId);
        this.deliveryId = deliveryId;
    }

    public DeliveryId getDeliveryId() {
        return deliveryId;
    }
}
