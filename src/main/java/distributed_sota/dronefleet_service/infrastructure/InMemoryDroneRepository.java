package distributed_sota.dronefleet_service.infrastructure;

import distributed_sota.dronefleet_service.domain.Drone;
import distributed_sota.dronefleet_service.domain.DroneId;
import distributed_sota.dronefleet_service.application.DroneRepository;
import distributed_sota.dronefleet_service.domain.BaseId;
import distributed_sota.dronefleet_service.domain.DroneState;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryDroneRepository implements DroneRepository {


    private final Map<DroneId, Drone> drones = new ConcurrentHashMap<>();

    @Override
    public void save(Drone drone) {
        drones.put(drone.id(), drone);
    }

    @Override
    public Optional<Drone> findById(DroneId droneId) {
        return Optional.ofNullable(drones.get(droneId));
    }

    @Override
    public List<Drone> findAll() {
        return new ArrayList<>(drones.values());
    }

    @Override
    public List<Drone> findAvailableByBase(BaseId baseId) {
        return drones.values().stream()
                .filter(d -> d.baseId().equals(baseId))
                .filter(d -> d.state() == DroneState.AVAILABLE)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(DroneId droneId) {
        drones.remove(droneId);
    }
}
