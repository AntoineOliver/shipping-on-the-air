package distributed_sota.payment_service.application.port;

import common.hexagonal.OutBoundPort;
@OutBoundPort
public interface DeliveryServicePort {
    boolean deliveryExists(String deliveryId);
}
