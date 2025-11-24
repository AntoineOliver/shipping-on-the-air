package distributed_sota.payment_service.domain;

import common.ddd.ValueObject;
import java.util.Objects;

public record PaymentId(String id) implements ValueObject {

    public PaymentId {
        Objects.requireNonNull(id, "PaymentId cannot be null");

        if (id.isBlank()) {
            throw new IllegalArgumentException("PaymentId cannot be blank");
        }

        // Expected: username-XYZ_order-XXXX
        if (!id.matches("^[A-Za-z0-9._-]+-[0-9]{3}_order-\\d{4}$")) {
            throw new IllegalArgumentException(
                    "Invalid PaymentId format. Expected: {userId}_{deliveryId}"
            );
        }
    }

    /**
     * Factory method: builds a PaymentId from UserId and DeliveryId.
     */
    public static PaymentId from(UserId userId, DeliveryId deliveryId) {
        Objects.requireNonNull(userId, "userId cannot be null");
        Objects.requireNonNull(deliveryId, "deliveryId cannot be null");

        return new PaymentId(userId.value() + "_" + deliveryId.id());
    }

    @Override
    public String toString() {
        return id;
    }
}
