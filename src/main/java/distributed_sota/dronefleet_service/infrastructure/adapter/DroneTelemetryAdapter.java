package distributed_sota.dronefleet_service.infrastructure.adapter;

import common.hexagonal.Adapter;
import distributed_sota.dronefleet_service.application.port.DroneRepository;
import distributed_sota.dronefleet_service.application.port.EventPublisherPort;
import distributed_sota.dronefleet_service.application.port.DroneTelemetryPort;
import distributed_sota.dronefleet_service.domain.event.*;
import distributed_sota.dronefleet_service.domain.model.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Simulation of telemetry: moves drones along straight lines toward their targets.
 * This component is responsible for:
 *  - advancing drones position every simulation step
 *  - consuming battery depending on km moved (uses percentPerKm)
 *  - publishing events: location updates, at-pickup, delivered
 */
@Adapter
@Component
public class DroneTelemetryAdapter implements DroneTelemetryPort {

    private final DroneRepository droneRepository;
    private final EventPublisherPort eventPublisher;
    private final double percentPerKm;
    private final double droneSpeedKmph;

    public DroneTelemetryAdapter(DroneRepository droneRepository,
                                 EventPublisherPort eventPublisher) {
        this.droneRepository = droneRepository;
        this.eventPublisher = eventPublisher;
        this.percentPerKm = 2.0;
        this.droneSpeedKmph = 60.0;
    }

    /**
     * Simulate a time step of `minutesSimulated` (e.g. 10 minutes).
     * Moves all drones that are BUSY and publishes events when reaching points.
     */
    @Override
    public void simulateStep(int minutesSimulated) {
        List<Drone> all = droneRepository.findAll();
        double hours = minutesSimulated / 60.0;
        double stepKm = droneSpeedKmph * hours;

        for (Drone drone : all) {
            if (!drone.isInFlight()) continue;
            Optional<String> optDelivery = drone.currentDeliveryId();
            if (optDelivery.isEmpty()) continue;

            // Determine current target: pickup if enRouteToPickup, else dropoff
            Location target = drone.enRouteToPickup ? drone.pickupLocation().orElse(null) : drone.dropoffLocation().orElse(null);
            if (target == null) continue;

            double remaining = drone.location().distanceTo(target);

            double travelKm = Math.min(stepKm, remaining);
            Location newLoc = drone.location().moveTowards(target, travelKm);

            // battery percent consumed for travelKm
            double percentConsumed = travelKm * percentPerKm;

            // Update drone
            drone.updateLocation(newLoc, travelKm, percentConsumed);
            droneRepository.save(drone);

            // publish location update event
            eventPublisher.publish(DroneLocationUpdatedEvent.of(optDelivery.get(), drone.id().toString(), newLoc.lat(), newLoc.lon()));

            // Check arrival (threshold 0.03 km ~ 30 m)
            if (newLoc.distanceTo(target) <= 0.03) {
                if (drone.enRouteToPickup) {
                    // we reached pickup
                    drone.markAtPickup();
                    droneRepository.save(drone);
                    eventPublisher.publish(DroneAtPickupEvent.of(optDelivery.get(), drone.id().toString()));
                } else {
                    // reached dropoff
                    eventPublisher.publish(DroneDeliveredEvent.of(optDelivery.get(), drone.id().toString()));
                    // mark delivery complete and set drone to RETURNING; actual handling in DroneService (onDeliveryCompleted) will assign base etc.
                    drone.completeDelivery();
                    droneRepository.save(drone);
                }
            }
        }
    }
}
