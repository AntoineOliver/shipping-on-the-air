package distributed_sota.dronefleet_service.application;

import common.ddd.Repository;
import common.hexagonal.OutBoundPort;
import distributed_sota.dronefleet_service.domain.*;

import java.util.List;
import java.util.Optional;

@OutBoundPort
public interface DroneRepository extends Repository {
    Optional<Drone> findById(DroneId id);
    void save(Drone drone);
    List<Drone> findAvailableByBase(BaseId baseId);
    List<Drone> findAll();

    void delete(DroneId droneId);
}
