package distributed_sota.notification_service.application;

import common.hexagonal.InBoundPort;
import distributed_sota.notification_service.domain.*;

import java.util.List;

@InBoundPort
public interface NotificationService {

    void notify(Notification notification);

    DeliveryStatusViewDTO getDeliveryStatus(String deliveryId);

    List<NotificationResponseDTO> getAllNotifications();
}
