package distributed_sota.notification_service.infrastructure;

import distributed_sota.notification_service.application.NotificationService;
import distributed_sota.notification_service.domain.*;
import distributed_sota.notification_service.infrastructure.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EventListenerImpl {

    private final NotificationService notificationService;

    public EventListenerImpl(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "delivery-events", groupId = "notification-service")
    public void onDeliveryEvent(DeliveryEventDTO event) {
        Notification notification = mapEvent(event.userId, event.deliveryId, event.type);
        if (notification != null) {
            notificationService.notify(notification);
        }
    }

    @KafkaListener(topics = "payment-events", groupId = "notification-service")
    public void onPaymentEvent(PaymentEventDTO event) {
        Notification notification = mapEvent(event.userId, event.deliveryId, event.type);
        if (notification != null) {
            notificationService.notify(notification);
        }
    }

    @KafkaListener(topics = "drone-events", groupId = "notification-service")
    public void onDroneEvent(DroneEventDTO event) {
        Notification notification = mapEvent(event.userId, event.deliveryId, event.type);
        if (notification != null) {
            notificationService.notify(notification);
        }
    }

    // Map event type to NotificationType et message
    private Notification mapEvent(String userIdStr, String deliveryIdStr, String typeStr) {
        Instant now = Instant.now();
        UserId userId = new UserId(userIdStr);

        NotificationType type;
        String message;

        switch (typeStr) {
            case "DELIVERY_STARTED":
                type = NotificationType.DELIVERY_STARTED;
                message = "Votre livraison " + deliveryIdStr + " a commencé.";
                break;
            case "DELIVERY_COMPLETED":
                type = NotificationType.DELIVERY_COMPLETED;
                message = "Votre livraison " + deliveryIdStr + " est terminée.";
                break;
            case "DELIVERY_FAILED":
                type = NotificationType.DELIVERY_FAILED;
                message = "Votre livraison " + deliveryIdStr + " a échoué.";
                break;
            case "PAYMENT_SUCCEEDED":
                type = NotificationType.PAYMENT_SUCCEEDED;
                message = "Votre paiement pour la livraison " + deliveryIdStr + " a été effectué avec succès.";
                break;
            case "PAYMENT_FAILED":
                type = NotificationType.PAYMENT_FAILED;
                message = "Le paiement pour votre livraison " + deliveryIdStr + " a échoué.";
                break;
            case "REFUND_SUCCEEDED":
                type = NotificationType.REFUND_SUCCEEDED;
                message = "Le remboursement pour votre livraison " + deliveryIdStr + " a été effectué.";
                break;
            case "REFUND_FAILED":
                type = NotificationType.REFUND_FAILED;
                message = "Le remboursement pour votre livraison " + deliveryIdStr + " a échoué.";
                break;
            case "DRONE_LOCATION_UPDATED":
                type = NotificationType.DRONE_LOCATION_UPDATED;
                message = "La localisation du drone pour votre livraison " + deliveryIdStr + " a été mise à jour.";
                break;
            default:
                return null; // Ignorer les autres types
        }

        return new Notification(userId, type, message, now);
    }

    public record DeliveryEventDTO(String deliveryId, String userId, String type) {}
    public record PaymentEventDTO(String deliveryId, String userId, String type) {}
    public record DroneEventDTO(String deliveryId, String userId, String type) {}
}
