package distributed_sota.notification_service.application;

import distributed_sota.notification_service.domain.Notification;
import distributed_sota.notification_service.domain.NotificationStatus;

import java.util.List;

public interface NotificationRepository {

    void save(Notification notification);


    NotificationStatus findLastStatusByDeliveryId(String deliveryId);

    List<Notification> findAll();
}
