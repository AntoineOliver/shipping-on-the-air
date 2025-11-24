package distributed_sota.delivery_service.infrastructure;

import distributed_sota.delivery_service.application.DeliveryService;
import distributed_sota.delivery_service.domain.DeliveryId;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventListener {

    private final DeliveryService deliveryService;

    public PaymentEventListener(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @KafkaListener(topics = "payment-events", groupId = "delivery-service")
    public void onPaymentEvent(PaymentEvent event) {
        switch (event.type()) {
            case PAYMENT_SUCCEEDED -> handlePaymentSucceeded(event);
            case PAYMENT_FAILED -> handlePaymentFailed(event);
            case REFUND_SUCCEEDED -> {
                // Rien à faire pour le moment dans DeliveryService
            }
            case REFUND_FAILED -> {
                // Optionnel : marquer la delivery comme "REFUND_ERROR"
            }
            default -> {
                // Event ignoré volontairement
            }
        }
    }

    private void handlePaymentSucceeded(PaymentEvent event) {
        DeliveryId id = new DeliveryId(event.deliveryId());
        try {
            deliveryService.onPaymentAccepted(id);
        } catch (Exception ex) {
            ex.printStackTrace(); // logging uniquement
        }
    }

    private void handlePaymentFailed(PaymentEvent event) {
        DeliveryId id = new DeliveryId(event.deliveryId());
        try {
            deliveryService.failDelivery(id, "Payment failed");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
