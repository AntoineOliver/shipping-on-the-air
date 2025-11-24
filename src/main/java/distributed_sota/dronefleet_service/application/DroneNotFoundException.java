package distributed_sota.dronefleet_service.application;

public class DroneNotFoundException extends RuntimeException {
    public DroneNotFoundException(String message) { super(message); }
}
