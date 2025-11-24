package distributed_sota.notification_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.notification_service.domain.DeliveryStatusView;
import distributed_sota.delivery_service.domain.DeliveryId;

@OutBoundPort
public interface DeliveryStatusPort {
    DeliveryStatusView getStatus(DeliveryId deliveryId);
}
