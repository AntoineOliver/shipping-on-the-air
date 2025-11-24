package distributed_sota.delivery_service.application;

import common.ddd.Repository;
import common.hexagonal.OutBoundPort;
import distributed_sota.delivery_service.domain.*;

import java.util.List;
import java.util.Optional;

@OutBoundPort
public interface DeliveryRepository extends Repository{

    void addDelivery(Delivery delivery);

    void updateDelivery(Delivery delivery);

    void saveDelivery(Delivery delivery);

    void deleteDelivery(Delivery delivery);

    Optional<Delivery> findById(DeliveryId id);

    List<Delivery> findByUserId(UserId userId);

    List<Delivery> findByDroneId(DroneId droneId);
}
