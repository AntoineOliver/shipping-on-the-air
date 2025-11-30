package distributed_sota.notification_service.domain;

import java.time.Instant;

public class NotificationStatus {

    private final String deliveryId;
    private final String status;
    private final Instant updatedAt;
    private final String droneLocation;

    public NotificationStatus(String deliveryId, String status, Instant updatedAt, String droneLocation) {
        this.deliveryId = deliveryId;
        this.status = status;
        this.updatedAt = updatedAt;
        this.droneLocation = droneLocation;
    }

    public String deliveryId() {
        return deliveryId;
    }

    public String status() {
        return status;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public String droneLocation() {
        return droneLocation;
    }
}
