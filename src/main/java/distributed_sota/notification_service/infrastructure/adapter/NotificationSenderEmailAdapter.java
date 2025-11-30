package distributed_sota.notification_service.infrastructure;

import distributed_sota.notification_service.application.NotificationSenderPort;
import distributed_sota.notification_service.domain.Notification;

public class NotificationSenderEmailAdapter implements NotificationSenderPort {

    @Override
    public void send(Notification notification, String mail) {
        // Ici tu peux appeler SMTP ou API externe
        System.out.printf("Sending email to %s: [%s] %s%n",
                notification.userId().value(),
                notification.type(),
                notification.message());
    }
}
