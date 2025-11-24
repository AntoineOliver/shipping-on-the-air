package distributed_sota.notification_service.domain;

import common.ddd.ValueObject;

public record DeliveryId(String id) implements ValueObject {

    public DeliveryId {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("DeliveryId cannot be null or blank");
        }
        if (!id.matches("^order-\\d{4}$")) {
            throw new IllegalArgumentException("Invalid DeliveryId format (expected order-XXXX)");
        }
    }

    @Override
    public String toString() {
        return id;
    }
}
