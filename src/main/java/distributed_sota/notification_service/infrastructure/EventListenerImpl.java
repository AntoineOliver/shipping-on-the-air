package distributed_sota.notification_service.infrastructure;

import distributed_sota.notification_service.application.port.NotificationService;
import distributed_sota.notification_service.domain.NotificationMessage;
import distributed_sota.delivery_service.domain.event.*;
import distributed_sota.payment_service.domain.event.*;
import distributed_sota.dronefleet_service.domain.event.*;
import distributed_sota.user_service.domain.event.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;


@Component
public class EventListenerImpl {

    private final EventMapper mapper;
    private final NotificationService notificationService;

    public EventListenerImpl(EventMapper mapper, NotificationService notificationService) {
        this.mapper = mapper;
        this.notificationService = notificationService;
    }

    // ========================= DELIVERY ============================

    @KafkaListener(topics = "delivery-events", groupId = "notification-service")
    public void onDeliveryEvent(String json) {

        String type = mapper.extractType(json);

        switch (type) {

            case "DeliveryCanceledEvent" -> {
                var e = mapper.map(json, DeliveryCanceledEvent.class);
                notifyUser(e.userId(), "Delivery Cancelled",
                        "Your delivery " + e.id() + " was cancelled. Refund needed: " + e.refundNeeded());
            }

            case "DeliveryCompletedEvent" -> {
                var e = mapper.map(json, DeliveryCompletedEvent.class);
                notifyUser(e.userId(), "Delivery Completed",
                        "Your delivery " + e.id() + " is completed.");
            }

            case "DeliveryFailedEvent" -> {
                var e = mapper.map(json, DeliveryFailedEvent.class);
                notifyUser(e.userId(), "Delivery Failed",
                        "Delivery " + e.id() + " failed. Reason: " + e.reason());
            }

            case "DeliveryStartedEvent" -> {
                var e = mapper.map(json, DeliveryStartedEvent.class);
                notifyUser(e.userId(), "Delivery Started",
                        "Your delivery " + e.id() + " has started.");
            }

            case "EtaUpdatedEvent" -> {
                var e = mapper.map(json, EtaUpdatedEvent.class);
                notifyUser(e.userId(), "ETA Updated",
                        "New ETA: " + e.newEta() + " | Remaining: " + e.remainingDuration());
            }
        }
    }

    // ========================= PAYMENT ============================

    @KafkaListener(topics = "payment-events", groupId = "notification-service")
    public void onPaymentEvent(String json) {

        String type = mapper.extractType(json);

        switch (type) {

            case "PaymentSucceededEvent" -> {
                var e = mapper.map(json, PaymentSucceededEvent.class);
                notifyUser(e.userId(), "Payment Success",
                        "Payment of " + e.amount() + " " + e.currency() + " succeeded.");
            }

            case "PaymentFailedEvent" -> {
                var e = mapper.map(json, PaymentFailedEvent.class);
                notifyUser(e.userId(), "Payment Failed",
                        "Payment failed. Reason: " + e.reason());
            }

            case "RefundSucceededEvent" -> {
                var e = mapper.map(json, RefundSucceededEvent.class);
                notifyUser(e.userId(), "Refund Success",
                        "Refund of " + e.amount() + " " + e.currency() + " was processed.");
            }

            case "RefundFailedEvent" -> {
                var e = mapper.map(json, RefundFailedEvent.class);
                notifyUser(e.userId(), "Refund Failed",
                        "Refund failed. Reason: " + e.reason());
            }
        }
    }

    // ========================= DRONE ============================

    @KafkaListener(topics = "drone-events", groupId = "notification-service")
    public void onDroneEvent(String json) {

        String type = mapper.extractType(json);

        switch (type) {

            case "DroneAtPickupEvent" -> {
                var e = mapper.map(json, DroneAtPickupEvent.class);
                notifyUser("UNKNOWN", "Drone Arrived",
                        "A drone arrived at pickup for delivery " + e.deliveryId());
            }

            case "DroneDeliveredEvent" -> {
                var e = mapper.map(json, DroneDeliveredEvent.class);
                notifyUser("UNKNOWN", "Drone Delivered",
                        "A drone delivered package for delivery " + e.deliveryId());
            }

            case "DroneLocationUpdatedEvent" -> {
                var e = mapper.map(json, DroneLocationUpdatedEvent.class);
                notifyUser("UNKNOWN", "Drone Location Updated",
                        "Drone " + e.droneId() + " is now at " + e.latitude() + ", " + e.longitude());
            }
        }
    }

    // ========================= USER ============================

    @KafkaListener(topics = "user-events", groupId = "notification-service")
    public void onUserEvent(String json) {

        String type = mapper.extractType(json);

        switch (type) {

            case "UserRegisteredEvent" -> {
                var e = mapper.map(json, UserRegisteredEvent.class);
                notifyUser(e.userId(), "Welcome!",
                        "Hello " + e.username() + ", your account is created with email " + e.email());
            }

            case "UserEmailUpdatedEvent" -> {
                var e = mapper.map(json, UserEmailUpdatedEvent.class);
                notifyUser(e.userId(), "Email Changed",
                        "Your email has been updated from " + e.oldEmail() + " → " + e.newEmail());
            }
        }
    }

    // ========================= UTIL ============================

    private void notifyUser(String userId, String subject, String body) {
        notificationService.notify(
                new NotificationMessage(
                        userId,
                        subject,
                        body,
                        Instant.now()
                )
        );
    }
}
