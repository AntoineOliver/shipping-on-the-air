package distributed_sota.user_service.infrastructure;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
public class NotificationEventListener {

    private static final Logger logger = Logger.getLogger("[NotificationListener]");

    @KafkaListener(topics = "notification-events", groupId = "user-service")
    public void onNotificationEvent(NotificationEvent event) {
        switch (event.type()) {
            case ETA_UPDATED:
            case DELIVERY_COMPLETED:
            case DELIVERY_FAILED:
                logger.info("Received notification for user: " + event.userId() +
                        " Event type: " + event.type() +
                        " Details: " + event.details());
                break;
            default:
                logger.info("Ignored event: " + event.type());
        }
    }

    public record NotificationEvent(
            String userId,
            String deliveryId,
            NotificationEventType type,
            String details
    ) {
        public enum NotificationEventType {
            ETA_UPDATED,
            DELIVERY_COMPLETED,
            DELIVERY_FAILED
        }
    }
}
