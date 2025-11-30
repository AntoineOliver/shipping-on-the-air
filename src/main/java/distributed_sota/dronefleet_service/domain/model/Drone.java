package distributed_sota.dronefleet_service.domain.model;

import common.ddd.Aggregate;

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
    private double kilometrage;
    private String currentDeliveryId;

    // mission targets (set when assigned)
    private Location pickupLocation;
    private Location dropoffLocation;
    public boolean enRouteToPickup; // true: going to pickup; false: going to dropoff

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
        this.pickupLocation = null;
        this.dropoffLocation = null;
        this.enRouteToPickup = false;
        this.lastMaintenanceAt = Instant.now();
    }

    public DroneId id() { return id; }
    public BaseId baseId() { return baseId; }
    public Battery battery() { return battery; }
    public Location location() { return location; }
    public DroneState state() { return state; }
    public MaintenanceStatus maintenance() { return maintenance; }
    public double kilometrage() { return kilometrage; }
    public Optional<String> currentDeliveryId() { return Optional.ofNullable(currentDeliveryId); }
    public Instant lastMaintenanceAt() { return lastMaintenanceAt; }

    public Optional<Location> pickupLocation() { return Optional.ofNullable(pickupLocation); }
    public Optional<Location> dropoffLocation() { return Optional.ofNullable(dropoffLocation); }

    public boolean isInFlight() {
        return state == DroneState.BUSY;
    }

    // assign drone to delivery and set mission coordinates
    public void assignToDelivery(String deliveryId, Location pickup, Location dropoff) {
        if (state != DroneState.AVAILABLE) throw new IllegalStateException("Drone not available");
        this.currentDeliveryId = deliveryId;
        this.pickupLocation = pickup;
        this.dropoffLocation = dropoff;
        this.enRouteToPickup = true;
        this.state = DroneState.BUSY;
    }

    public void departForPickup() {
        this.enRouteToPickup = true;
        this.state = DroneState.BUSY;
    }

    // update location and battery, accumulate km
    public void updateLocation(Location newLocation, double kmDelta, double percentConsumed) {
        this.location = newLocation;
        this.kilometrage += kmDelta;
        this.battery = battery.consumePercent((int)Math.ceil(percentConsumed));
    }

    // called when drone reaches pickup
    public void markAtPickup() {
        // after pickup we head to dropoff
        this.enRouteToPickup = false;
    }

    // called when delivery finished
    public void completeDelivery() {
        this.currentDeliveryId = null;
        this.pickupLocation = null;
        this.dropoffLocation = null;
        this.enRouteToPickup = false;
        this.state = DroneState.RETURNING;
    }

    // drone arrives back to base
    public void arriveAtBase(BaseId newBase) {
        this.baseId = newBase;
        this.state = DroneState.AVAILABLE;
        // simple recharge on arrival
        this.battery = battery.recharge();
    }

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

    // estimate km remaining to finish current mission (pickup -> dropoff -> back to base)
    public double estimatedRemainingKm(Location baseLocation) {
        if (pickupLocation == null || dropoffLocation == null) return 0.0;
        double d = 0.0;
        if (enRouteToPickup) {
            d += location.distanceTo(pickupLocation);
            d += pickupLocation.distanceTo(dropoffLocation);
            d += dropoffLocation.distanceTo(baseLocation);
        } else {
            d += location.distanceTo(dropoffLocation);
            d += dropoffLocation.distanceTo(baseLocation);
        }
        return d;
    }

    @Override
    public DroneId getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Drone{" + id + " state=" + state + " loc=" + location + " battery=" + battery.percent() + "%}";
    }
}
