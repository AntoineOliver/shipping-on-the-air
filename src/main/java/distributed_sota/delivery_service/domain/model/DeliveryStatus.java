package distributed_sota.delivery_service.domain.model;

public enum DeliveryStatus {
    CREATED,
    PAYMENT_PENDING,
    PAYMENT_CONFIRMED,
    DRONE_ASSIGNMENT_REQUESTED,
    DRONE_ASSIGNED,
    IN_PROGRESS,
    COMPLETED,
    CANCELED,
    FAILED
}
