package distributed_sota.delivery_service.application;
import distributed_sota.delivery_service.domain.DeliveryId;

public class DeliveryAlreadyStartedException extends Exception {

    private final DeliveryId deliveryId;

    public DeliveryAlreadyStartedException(DeliveryId deliveryId) {
        super("Delivery already started: " + deliveryId);
        this.deliveryId = deliveryId;
    }

    public DeliveryId getDeliveryId() {
        return deliveryId;
    }
}
