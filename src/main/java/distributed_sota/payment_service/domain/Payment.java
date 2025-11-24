package distributed_sota.payment_service.domain;

import common.ddd.Aggregate;

import java.time.Instant;
import java.util.Objects;


public class Payment implements Aggregate<PaymentId> {

    private final PaymentId paymentId;
    private final UserId userId;
    private final DeliveryId deliveryId;
    private final Amount amount;
    private final Instant whenCreated;

    private PaymentState state;


    public Payment(PaymentId paymentId, UserId userId, DeliveryId deliveryId, Amount amount) {
        this.paymentId = Objects.requireNonNull(paymentId, "paymentId cannot be null");
        this.userId = Objects.requireNonNull(userId, "userId cannot be null");
        this.deliveryId = Objects.requireNonNull(deliveryId, "deliveryId cannot be null");
        this.amount = Objects.requireNonNull(amount, "amount cannot be null");
        this.whenCreated = Instant.now();
        this.state = PaymentState.PAYMENT_PENDING;
    }


    public PaymentId getPaymentId() { return paymentId; }
    public UserId getUserId() { return userId; }
    public DeliveryId getDeliveryId() { return deliveryId; }
    public Amount getAmount() { return amount; }
    public Instant getWhenCreated() { return whenCreated; }
    public PaymentState getState() { return state; }

    public static Payment create(PaymentId id, UserId userId, DeliveryId deliveryId, Amount amount) {
        Objects.requireNonNull(id, "PaymentId cannot be null");
        Objects.requireNonNull(userId, "UserId cannot be null");
        Objects.requireNonNull(deliveryId, "DeliveryId cannot be null");
        Objects.requireNonNull(amount, "Amount cannot be null");

        return new Payment(id, userId, deliveryId, amount);
    }


    public PaymentInitiatedEvent markPaymentInitiated() {
        if (state != PaymentState.PAYMENT_PENDING) {
            throw new IllegalStateException("Payment cannot be initiated in state: " + state);
        }
        state = PaymentState.PAYMENT_PENDING; // reste pending
        return PaymentInitiatedEvent.from(this);
    }

    public PaymentSucceededEvent markPaymentConfirmed() {
        if (state != PaymentState.PAYMENT_PENDING) {
            throw new IllegalStateException("Payment cannot be confirmed in state: " + state);
        }
        state = PaymentState.PAYMENT_CONFIRMED;
        return PaymentSucceededEvent.from(this);
    }

    public PaymentFailedEvent markPaymentFailed() {
        if (state != PaymentState.PAYMENT_PENDING) {
            throw new IllegalStateException("Payment cannot fail in state: " + state);
        }
        state = PaymentState.PAYMENT_FAILED;
        return PaymentFailedEvent.from(this);
    }

    public RefundIssuedEvent markRefundIssued() {
        if (state != PaymentState.PAYMENT_CONFIRMED) {
            throw new IllegalStateException("Refund can only be issued for confirmed payments");
        }
        state = PaymentState.REFUND_REQUESTED;
        return RefundIssuedEvent.from(this);
    }

    public RefundSucceededEvent markRefundSucceeded() {
        state = PaymentState.REFUND_CONFIRMED;
        return RefundSucceededEvent.from(this);
    }

    public RefundFailedEvent markRefundFailed() {
        state = PaymentState.REFUND_FAILED;
        return RefundFailedEvent.from(this);
    }

    @Override
    public PaymentId getId() {
        return null;
    }


    public enum PaymentState {
        PAYMENT_PENDING,
        PAYMENT_CONFIRMED,
        PAYMENT_FAILED,
        REFUND_REQUESTED,
        REFUND_CONFIRMED,
        REFUND_FAILED,
    }
}
