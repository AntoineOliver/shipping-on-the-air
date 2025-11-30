package distributed_sota.notification_service.application.port;

import common.hexagonal.OutBoundPort;
import distributed_sota.delivery_service.domain.model.DeliveryId;

@OutBoundPort
public interface DeliveryStatusPort {
    DeliveryStatusView getStatus(DeliveryId deliveryId);
}
