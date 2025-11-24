package distributed_sota.notification_service.application;

import common.hexagonal.OutBoundPort;
import distributed_sota.notification_service.domain.Notification;

@OutBoundPort
public interface NotificationSenderPort {
    void send(Notification notification, String email);
}
