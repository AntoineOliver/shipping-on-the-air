package distributed_sota.notification_service.application;

import common.hexagonal.InBoundPort;
import distributed_sota.notification_service.domain.*;

@InBoundPort
public interface NotificationService {

    void notify(Notification notification);

    DeliveryStatusView getDeliveryStatus(String deliveryId);
}
