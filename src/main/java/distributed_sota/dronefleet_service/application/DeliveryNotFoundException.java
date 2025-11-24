package distributed_sota.dronefleet_service.application;

public class DeliveryNotFoundException extends RuntimeException {
    public DeliveryNotFoundException(String message) { super(message); }
}
