package distributed_sota.payment_service.application;

public class DeliveryNotFoundException extends Exception {

    public DeliveryNotFoundException(String deliveryId) {
        super("Delivery not found: " + deliveryId);
    }

    public DeliveryNotFoundException(String deliveryId, Throwable cause) {
        super("Delivery not found: " + deliveryId, cause);
    }
}
