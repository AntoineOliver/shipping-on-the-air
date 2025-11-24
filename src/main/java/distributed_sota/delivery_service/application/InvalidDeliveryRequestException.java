package distributed_sota.delivery_service.application;

public class InvalidDeliveryRequestException extends Exception {

    public InvalidDeliveryRequestException(String message) {
        super(message);
    }
}
