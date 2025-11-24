package distributed_sota.delivery_service.domain;

import common.ddd.Aggregate;
import distributed_sota.delivery_service.application.DeliveryAlreadyCompletedException;
import distributed_sota.delivery_service.application.DeliveryAlreadyStartedException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class Delivery implements Aggregate<DeliveryId> {

    private static final Logger logger = Logger.getLogger("[Delivery]");

    private final DeliveryId id;
    private final DeliveryRequest request;

    private DeliveryStatus status;
    private Optional<DroneId> droneId;

    private final Price price;
    private ETA eta;
    private RemainingDuration remainingDuration;
    private Location droneLocation;



    public Delivery(DeliveryId id, DeliveryRequest request, ETA eta, Price price) {
        this.id = id;
        this.request = request;
        this.price = price;
        this.eta = eta;
        this.remainingDuration = new RemainingDuration(eta);
        this.droneId = Optional.empty();
        this.status = DeliveryStatus.CREATED;

    }


    public void markPaymentPending() {
        if (status != DeliveryStatus.CREATED)
            throw new IllegalStateException("Payment can only be pending from CREATED state");

        this.status = DeliveryStatus.PAYMENT_PENDING;
    }

    public void markPaymentConfirmed() {
        if (status != DeliveryStatus.PAYMENT_PENDING)
            throw new IllegalStateException("Payment cannot be confirmed from current state");

        this.status = DeliveryStatus.PAYMENT_CONFIRMED;
    }


    public DroneRequestedEvent requestDrone() {
        if (status != DeliveryStatus.PAYMENT_CONFIRMED)
            throw new IllegalStateException("Cannot request drone before payment confirmation");

        this.status = DeliveryStatus.DRONE_ASSIGNMENT_REQUESTED;

        return new DroneRequestedEvent(this.id);
    }

    public void assignDrone(DroneId droneId) {
        if (status != DeliveryStatus.DRONE_ASSIGNMENT_REQUESTED)
            throw new IllegalStateException("Cannot assign a drone now");

        this.droneId = Optional.of(droneId);
        this.status = DeliveryStatus.DRONE_ASSIGNED;
    }


    public DeliveryStarted markPickedUp() {
        if (status != DeliveryStatus.DRONE_ASSIGNED)
            throw new IllegalStateException("Cannot pick up before drone is assigned");

        this.status = DeliveryStatus.IN_PROGRESS;

        return new DeliveryStarted(id);
    }


    public DeliveryCompletedEvent markDelivered() {
        if (status != DeliveryStatus.IN_PROGRESS)
            throw new IllegalStateException("Delivery cannot be completed now");

        this.status = DeliveryStatus.COMPLETED;

        return new DeliveryCompletedEvent(id);
    }

    public DeliveryCompletedEvent complete() {

        if (status == DeliveryStatus.COMPLETED)
            return new DeliveryCompletedEvent(id);

        this.status = DeliveryStatus.COMPLETED;

        return new DeliveryCompletedEvent(id);
    }


    public DeliveryCanceledEvent cancel() throws DeliveryAlreadyCompletedException, DeliveryAlreadyStartedException {

        if (this.status == DeliveryStatus.COMPLETED)
            throw new DeliveryAlreadyCompletedException(id);

        if (this.status == DeliveryStatus.IN_PROGRESS)
            throw new DeliveryAlreadyStartedException(id);

        boolean refundNeeded =
                (status == DeliveryStatus.PAYMENT_CONFIRMED ||
                        status == DeliveryStatus.DRONE_ASSIGNMENT_REQUESTED ||
                        status == DeliveryStatus.DRONE_ASSIGNED);

        this.status = DeliveryStatus.CANCELED;

        return new DeliveryCanceledEvent(id, refundNeeded);
    }

    public DeliveryFailedEvent markFailed(String reason) {
        if (status == DeliveryStatus.COMPLETED || status == DeliveryStatus.CANCELED)
            throw new IllegalStateException("Cannot fail a completed or canceled delivery");

        this.status = DeliveryStatus.FAILED;
        return new DeliveryFailedEvent(id, reason);
    }

    public void updateDroneLocation(Location location) {
        if (droneId.isEmpty()) {
            throw new IllegalStateException("Cannot update location: no drone assigned");
        }
        this.droneLocation = location;
    }

    public void updateETA(ETA eta) {
        this.eta = eta;
    }

    public void updateRemainingDuration(RemainingDuration remainingDuration) {
        this.remainingDuration = remainingDuration;
    }

    public RemainingDuration getRemainingDuration() {
        return this.remainingDuration;
    }

    public boolean isCompleted() { return status == DeliveryStatus.COMPLETED; }

    public boolean isStarted() { return status == DeliveryStatus.IN_PROGRESS; }

    public boolean isCanceled() { return status == DeliveryStatus.CANCELED; }

    public boolean isReadyToStart() { return droneId.isPresent(); }

    public Optional<Location> getDroneLocation() { return Optional.ofNullable(droneLocation); }

    @Override
    public DeliveryId getId() {
        return id;
    }

    public DeliveryRequest getRequest() { return request; }

    public DeliveryStatus getStatus() { return status; }

    public Optional<DroneId> getDroneId() { return droneId; }

    public Price getPrice() { return price; }

}
