package distributed_sota.payment_service.infrastructure.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import distributed_sota.payment_service.application.port.EventPublisherPort;
import distributed_sota.payment_service.domain.event.PaymentEvent;
import org.springframework.kafka.core.KafkaTemplate;

public class PaymentEventPublisher implements EventPublisherPort {

    private final KafkaTemplate<String,String> kafka;
    private final ObjectMapper mapper = new ObjectMapper();
    private final String topic;

    public PaymentEventPublisher(KafkaTemplate<String,String> kafka, String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    @Override
    public void publishEvent(PaymentEvent event) {
        try {
            String json = mapper.writeValueAsString(event);
            kafka.send(topic, json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish payment event", e);
        }
    }
}
