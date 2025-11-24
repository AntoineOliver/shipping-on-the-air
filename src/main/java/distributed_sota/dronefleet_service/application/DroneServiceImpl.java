package distributed_sota.dronefleet_service.application;

import distributed_sota.dronefleet_service.domain.*;
import distributed_sota.delivery_service.domain.DeliveryId;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class DroneServiceImpl implements DroneService {

    private final DroneRepository droneRepository;
    private final BaseRepository baseRepository;
    private final DeliveryServicePort deliveryPort;
    private final EventPublisherPort eventPublisher;
    private final double maintenanceKmThreshold;

    public DroneServiceImpl(DroneRepository droneRepository,
                            BaseRepository baseRepository,
                            DeliveryServicePort deliveryPort,
                            EventPublisherPort eventPublisher,
                            double maintenanceKmThreshold) {
        this.droneRepository = droneRepository;
        this.baseRepository = baseRepository;
        this.deliveryPort = deliveryPort;
        this.eventPublisher = eventPublisher;
        this.maintenanceKmThreshold = maintenanceKmThreshold;
    }

    @Override
    public void onDroneRequested(DeliveryId deliveryId) throws DeliveryNotFoundException {
        if (!deliveryPort.deliveryExists(deliveryId)) throw new DeliveryNotFoundException("Delivery not found: " + deliveryId);

        Location pickup = deliveryPort.getPickupLocation(deliveryId);
        Location dropoff = deliveryPort.getDropoffLocation(deliveryId);

        Optional<Base> baseOpt = baseRepository.findClosestBase(pickup);
        if (baseOpt.isEmpty()) {
            eventPublisher.publish(new DroneCannotBeAssignedEvent(deliveryId, "No base found"));
            return;
        }
        Base base = baseOpt.get();

        List<Drone> candidates = droneRepository.findAvailableByBase(base.id());

        if (candidates.isEmpty()) {
            eventPublisher.publish(new DroneCannotBeAssignedEvent(deliveryId, "No available drones in base " + base.id()));
            return;
        }

        // choose best drone: canPerformMission and highest battery and closest to pickup
        Optional<Drone> chosen = candidates.stream()
                .filter(d -> d.battery().canFly(d.location().distanceTo(pickup) + pickup.distanceTo(dropoff)))
                .sorted(Comparator
                        .comparing((Drone d) -> d.location().distanceTo(pickup))
                        .thenComparing((Drone d) -> -d.battery().percent()))
                .findFirst();

        if (chosen.isEmpty()) {
            eventPublisher.publish(new DroneCannotBeAssignedEvent(deliveryId, "No drone with enough battery"));
            return;
        }

        Drone drone = chosen.get();

        // assign
        drone.assignToDelivery(deliveryId);
        droneRepository.save(drone);

        // inform delivery service
        deliveryPort.assignDroneToDelivery(deliveryId, drone.id());

        // publish domain events
        eventPublisher.publish(new DroneAssignedEvent(drone.id(), deliveryId));
        eventPublisher.publish(new DroneLeftBaseEvent(drone.id(), base.id()));
    }

    @Override
    public void onDeliveryCompleted(DeliveryId deliveryId) {
        // find drone assigned to this delivery
        Optional<Drone> maybe = droneRepository.findAll().stream()
                .filter(d -> d.currentDeliveryId().map(id -> id.equals(deliveryId)).orElse(false))
                .findFirst();

        if (maybe.isEmpty()) return;
        Drone drone = maybe.get();

        drone.completeDelivery();
        droneRepository.save(drone);

        // choose nearest base to return to
        Optional<Base> baseOpt = baseRepository.findClosestBase(drone.location());
        baseOpt.ifPresent(base -> {
            // for simplicity, set drone to base when arrives
            drone.arriveAtBase(base.id());
            droneRepository.save(drone);
            eventPublisher.publish(new DroneBackedToBaseEvent(drone.id(), base.id()));

            if (drone.needsMaintenance(maintenanceKmThreshold)) {
                drone.scheduleMaintenance();
                droneRepository.save(drone);
                eventPublisher.publish(new DroneMaintenanceScheduledEvent(drone.id(), "Km threshold reached"));
            }
        });
    }

    @Override
    public Optional<DroneId> getAssignedDroneId(DeliveryId deliveryId) {
        return droneRepository.findAll().stream()
                .filter(d -> d.currentDeliveryId().map(id -> id.equals(deliveryId)).orElse(false))
                .map(d -> d.id())
                .findFirst();
    }

}
