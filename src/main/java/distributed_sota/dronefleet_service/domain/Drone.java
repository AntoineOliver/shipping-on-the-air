package distributed_sota.dronefleet_service.domain;

import common.ddd.Aggregate;
import distributed_sota.delivery_service.domain.DeliveryId;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public class Drone implements Aggregate<DroneId> {

    private final DroneId id;
    private BaseId baseId;
    private Battery battery;
    private Location location;
    private DroneState state;
    private MaintenanceStatus maintenance;
    private Double kilometrage; // total km
    private distributed_sota.delivery_service.domain.DeliveryId currentDeliveryId;
    private Instant lastMaintenanceAt;

    public Drone(DroneId id, BaseId baseId, Battery battery, Location location, Double kilometrage) {
        this.id = Objects.requireNonNull(id);
        this.baseId = Objects.requireNonNull(baseId);
        this.battery = Objects.requireNonNull(battery);
        this.location = Objects.requireNonNull(location);
        this.kilometrage = kilometrage == null ? 0.0 : kilometrage;
        this.state = DroneState.AVAILABLE;
        this.maintenance = MaintenanceStatus.OK;
        this.currentDeliveryId = null;
        this.lastMaintenanceAt = Instant.now();
    }

    public DroneId id() { return id; }
    public BaseId baseId() { return baseId; }
    public Battery battery() { return battery; }
    public Location location() { return location; }
    public DroneState state() { return state; }
    public MaintenanceStatus maintenance() { return maintenance; }
    public Double kilometrage() { return kilometrage; }
    public Optional<distributed_sota.delivery_service.domain.DeliveryId> currentDeliveryId() {
        return Optional.ofNullable(currentDeliveryId);
    }
    public Instant lastMaintenanceAt() { return lastMaintenanceAt; }

    // assign drone to delivery
    public void assignToDelivery(distributed_sota.delivery_service.domain.DeliveryId deliveryId) {
        if (state != DroneState.AVAILABLE) throw new IllegalStateException("Drone not available");
        this.currentDeliveryId = deliveryId;
        this.state = DroneState.BUSY;
    }

    // mark departed from base to pickup
    public void departFor(Location pickup) {
        this.location = this.location; // keep current; location will be updated by telemetry
        this.state = DroneState.BUSY;
    }

    // update location (telemetry)
    public void updateLocation(Location newLocation, int batteryConsumedPercent, double kmDelta) {
        this.location = newLocation;
        this.battery = battery.consumePercent(batteryConsumedPercent);
        this.kilometrage += kmDelta;
    }

    // called when delivery finished
    public void completeDelivery() {
        this.currentDeliveryId = null;
        this.state = DroneState.RETURNING;
    }

    // drone arrives back to base
    public void arriveAtBase(BaseId newBase) {
        this.baseId = newBase;
        this.state = DroneState.AVAILABLE;
        if (battery.needsRecharge()) this.battery = battery.recharge();
    }

    // check maintenance threshold (example every n km)
    public boolean needsMaintenance(double kmThreshold) {
        return this.kilometrage >= kmThreshold;
    }

    public void scheduleMaintenance() {
        this.maintenance = MaintenanceStatus.SCHEDULED;
        this.state = DroneState.MAINTENANCE;
    }

    public void startMaintenance() {
        this.maintenance = MaintenanceStatus.IN_PROGRESS;
        this.state = DroneState.MAINTENANCE;
    }

    public void finishMaintenance() {
        this.maintenance = MaintenanceStatus.OK;
        this.lastMaintenanceAt = Instant.now();
        this.state = DroneState.AVAILABLE;
    }

    // utility: estimate if drone can do mission: base -> pickup -> dropoff -> return? (we do simple check)
    public boolean canPerformMission(Location pickup, Location dropoff) {
        double d1 = this.location.distanceTo(pickup);
        double d2 = pickup.distanceTo(dropoff);
        double d3 = dropoff.distanceTo(this.baseLocationOr(location)); // naive return
        double totalKm = d1 + d2 + d3;
        return battery.canFly(totalKm);
    }

    private Location baseLocationOr(Location fallback) {
        // in domain we don't hold base location; adapter/service should compute precise battery needs
        return fallback;
    }

    @Override
    public DroneId getId() {
        return null;
    }
}
