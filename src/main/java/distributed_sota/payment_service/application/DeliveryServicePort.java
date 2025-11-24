package distributed_sota.payment_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.payment_service.domain.DeliveryId;
@OutBoundPort
public interface DeliveryServicePort {
    boolean deliveryExists(DeliveryId deliveryId);
}
