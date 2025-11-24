package distributed_sota.payment_service.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import distributed_sota.payment_service.application.EventPublisherPort;
import distributed_sota.payment_service.domain.PaymentEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventPublisher implements EventPublisherPort {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper = new ObjectMapper();

    public PaymentEventPublisher(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    @Override
    public void publishEvent(PaymentEvent event) {
        try {
            String json = mapper.writeValueAsString(event);
            kafka.send("payment.events", json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish payment event", e);
        }
    }
}
