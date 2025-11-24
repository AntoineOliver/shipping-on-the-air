package distributed_sota.delivery_service.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import distributed_sota.delivery_service.application.EventPublisherPort;
import distributed_sota.delivery_service.domain.DeliveryEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class DomainEventPublisherImpl implements EventPublisherPort {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper = new ObjectMapper();

    public DomainEventPublisherImpl(KafkaTemplate<String, String> kafka) {
        this.kafka = kafka;
    }

    @Override
    public void publish(DeliveryEvent event) {
        try {
            String json = mapper.writeValueAsString(event);
            kafka.send("delivery.events", json);
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish event", e);
        }
    }
}
