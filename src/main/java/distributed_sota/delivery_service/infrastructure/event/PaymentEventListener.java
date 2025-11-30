package distributed_sota.delivery_service.infrastructure.event;

import distributed_sota.delivery_service.application.port.DeliveryService;
import distributed_sota.delivery_service.domain.model.DeliveryId;
import distributed_sota.delivery_service.infrastructure.mapper.DomainEventMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventListener {

    private final DeliveryService deliveryService;
    private final DomainEventMapper mapper;

    public PaymentEventListener(DeliveryService deliveryService, DomainEventMapper mapper) {
        this.deliveryService = deliveryService;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "payment-events", groupId = "delivery-service")
    public void onPaymentEvent(String json) {
        try {
            Object eventObj = mapper.fromJson(json);

            if (eventObj instanceof PaymentEvent event) {
                DeliveryId id = new DeliveryId(event.deliveryId());
                switch (event.type()) {
                    case PAYMENT_SUCCEEDED -> deliveryService.onPaymentAccepted(id);
                    case PAYMENT_FAILED -> deliveryService.failDelivery(id, "Payment failed");
                    case REFUND_SUCCEEDED, REFUND_FAILED -> { /* optional */ }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
