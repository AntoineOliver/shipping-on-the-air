package distributed_sota.dronefleet_service.application.service;

import distributed_sota.dronefleet_service.application.port.*;
import distributed_sota.dronefleet_service.domain.event.*;
import distributed_sota.dronefleet_service.domain.model.*;
import distributed_sota.dronefleet_service.domain.service.DroneCalculator;

import java.util.List;
import java.util.Optional;

public class DroneServiceImpl implements DroneService {

    private final DroneRepository droneRepository;
    private final BaseRepository baseRepository;
    private final DeliveryServicePort deliveryPort;
    private final EventPublisherPort eventPublisher;
    private final DroneCalculator calculator;
    private final double maintenanceKmThreshold;

    public DroneServiceImpl(DroneRepository droneRepository,
                            BaseRepository baseRepository,
                            DeliveryServicePort deliveryPort,
                            EventPublisherPort eventPublisher,
                            DroneCalculator calculator,
                            double maintenanceKmThreshold) {
        this.droneRepository = droneRepository;
        this.baseRepository = baseRepository;
        this.deliveryPort = deliveryPort;
        this.eventPublisher = eventPublisher;
        this.calculator = calculator;
        this.maintenanceKmThreshold = maintenanceKmThreshold;
    }

    @Override
    public void onDroneRequested(String deliveryId, Location pickup, Location dropoff) throws Exception {

        if (!deliveryPort.deliveryExists(deliveryId)) {
            eventPublisher.publish(DroneCannotBeAssignedEvent.of(deliveryId, "Delivery not found"));
            throw new Exception("Delivery not found");
        }

        Optional<Base> baseOpt = baseRepository.findClosestBase(pickup);
        if (baseOpt.isEmpty()) {
            eventPublisher.publish(DroneCannotBeAssignedEvent.of(deliveryId, "No base found"));
            return;
        }
        Base base = baseOpt.get();

        List<Drone> candidates = droneRepository.findAvailableByBase(base.id());

        if (candidates.isEmpty()) {
            eventPublisher.publish(DroneCannotBeAssignedEvent.of(deliveryId, "No available drones in base " + base.id()));
            return;
        }

        Optional<Drone> chosen = candidates.stream()
                .filter(d -> calculator.canPerformMission(d, pickup, dropoff, base.location()))
                .sorted(calculator.bestDroneComparator(pickup))
                .findFirst();

        if (chosen.isEmpty()) {
            eventPublisher.publish(DroneCannotBeAssignedEvent.of(deliveryId, "No drone with enough battery"));
            return;
        }

        Drone drone = chosen.get();

        // assign drone with mission coordinates
        drone.assignToDelivery(deliveryId, pickup, dropoff);

        // domain update: drone leaves base
        base.unregisterDrone(drone.id());

        droneRepository.save(drone);
        baseRepository.save(base);

        // inform delivery synchronously (droneId as String)
        deliveryPort.assignDroneToDelivery(deliveryId, drone.id().id());

        // publish events async
        eventPublisher.publish(DroneAssignedEvent.of(drone.id().toString(), deliveryId));
        eventPublisher.publish(DroneLeftBaseEvent.of(drone.id().toString(), base.id().toString()));
    }

    @Override
    public void onDeliveryCompleted(String deliveryId, DroneId droneId) throws Exception {
        Optional<Drone> maybe = droneRepository.findById(droneId);
        if (maybe.isEmpty()) return;
        Drone drone = maybe.get();

        drone.completeDelivery();
        droneRepository.save(drone);

        Optional<Base> baseOpt = baseRepository.findClosestBase(drone.location());
        baseOpt.ifPresent(base -> {
            drone.arriveAtBase(base.id());
            base.registerDrone(drone.id());
            droneRepository.save(drone);
            baseRepository.save(base);

            eventPublisher.publish(DroneBackedToBaseEvent.of(drone.id().toString(), base.id().toString()));

            if (drone.needsMaintenance(maintenanceKmThreshold)) {
                drone.scheduleMaintenance();
                droneRepository.save(drone);
                eventPublisher.publish(DroneMaintenanceScheduledEvent.of(drone.id().toString(), "Km threshold reached"));
            }
        });
    }

    @Override
    public Optional<DroneId> getAssignedDroneId(String deliveryId) {
        return droneRepository.findAll().stream()
                .filter(d -> d.currentDeliveryId().map(deliveryId::equals).orElse(false))
                .map(Drone::id)
                .findFirst();
    }
}
