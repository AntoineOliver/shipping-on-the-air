package distributed_sota.dronefleet_service.application;

import common.ddd.Repository;
import common.hexagonal.OutBoundPort;
import distributed_sota.dronefleet_service.domain.*;

import java.util.Optional;

@OutBoundPort
public interface BaseRepository extends Repository {
    Optional<Base> findById(BaseId id);
    void save(Base base);
    Optional<Base> findClosestBase(Location location);
}
